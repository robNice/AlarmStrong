"""Minimal Home Assistant WebSocket API with Alarmo panels, for development and screenshots.

Usage: python mock_alarmo.py [port] [names]  (default port 8123, token "test", code "1234")
names: file from help_demo/ with panel, sensor and person names for the help screenshots
The emulator reaches it at http://10.0.2.2:8123.

Serves:
  auth, get_states, config/entity_registry/list, subscribe_events, subscribe_entities, call_service,
  alarmo/sensors, alarmo/entities, alarmo/countdown, history/history_during_period
Panels:
  alarm_control_panel.alarmo        Alarmo master, code for disarming, all modes
  alarm_control_panel.alarmo_garage Alarmo area, code also for arming, home/away only
  alarm_control_panel.other         not Alarmo (must not be offered by the app)
Sensors (Alarmo areas "house" and "garage"; the master watches both):
  binary_sensor.front_door          open door that blocks arming the master "away"
  binary_sensor.hall_motion, binary_sensor.smoke, binary_sensor.garage_door
  binary_sensor.busy_motion         about 4000 changes in 7 days, to test the history windows
  The front door has the label "Alarmstrong History", so only this sensor appears in the history.
Arming takes ARMING_SECONDS and passes through "arming". Arming "away" on the master with the
front door open fails with alarmo_failed_to_arm. Console commands (+ Enter): "t" triggers the
master alarm, "d" disarms it, "c" clears the open sensors, "o" toggles the front door,
"m" toggles the hall motion, "l" switches between failing at once and after the delay,
"h" arms the master as Home Assistant does, "n" adds or removes a third panel,
"b" gives the busy corridor the history label or takes it away,
"p" starts the entry delay of the master (ENTRY_SECONDS, then
triggered unless disarmed).
"""
import base64
import hashlib
import json
import socket
import struct
import sys
import threading
import time
from datetime import datetime

NOW = time.time()

WS_GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11"
TOKEN = "test"
CODE = "1234"
ARMING_SECONDS = 5
fail_late = False
ENTRY_SECONDS = 30

STATES = {
    "alarm_control_panel.alarmo": {
        "state": "disarmed",
        "attributes": {"friendly_name": "Alarmo", "code_format": "number", "code_arm_required": False,
                       "supported_features": 63, "arm_mode": None, "next_state": None, "changed_by": None,
                       "open_sensors": {"binary_sensor.front_door": "on"}},
    },
    "alarm_control_panel.alarmo_garage": {
        "state": "armed_away",
        "attributes": {"friendly_name": "Garage", "code_format": "number", "code_arm_required": True,
                       "supported_features": 3, "arm_mode": "armed_away", "next_state": None,
                       "changed_by": "Robert", "open_sensors": None},
    },
    "alarm_control_panel.other": {
        "state": "disarmed",
        "attributes": {"friendly_name": "Other alarm", "code_format": None, "supported_features": 3},
    },
    "binary_sensor.front_door": {
        "state": "on",
        "attributes": {"friendly_name": "Front door", "device_class": "door"},
    },
    "binary_sensor.hall_motion": {
        "state": "off",
        "attributes": {"friendly_name": "Hall motion", "device_class": "motion"},
    },
    "binary_sensor.smoke": {
        "state": "off",
        "attributes": {"friendly_name": "Smoke detector", "device_class": "smoke"},
    },
    "binary_sensor.garage_door": {
        "state": "off",
        "attributes": {"friendly_name": "Garage door", "device_class": "garage_door"},
    },
    "binary_sensor.busy_motion": {
        "state": "off",
        "attributes": {"friendly_name": "Busy corridor", "device_class": "motion"},
    },
}
for _entity in STATES.values():
    _entity["lc"] = NOW - 3600

AREAS = {"alarm_control_panel.alarmo": 0, "alarm_control_panel.alarmo_garage": "garage"}
SENSORS = {
    "binary_sensor.front_door": {"type": "door", "area": "house", "modes": ["armed_away", "armed_home"]},
    "binary_sensor.hall_motion": {"type": "motion", "area": "house", "modes": ["armed_away"]},
    "binary_sensor.smoke": {"type": "environmental", "area": "house", "modes": [], "always_on": True},
    "binary_sensor.garage_door": {"type": "door", "area": "garage", "modes": ["armed_away", "armed_home"]},
    "binary_sensor.busy_motion": {"type": "motion", "area": "house", "modes": ["armed_away"]},
}
# Recorded state changes: (time, entity_id, state, changed_by)
HISTORY = [
    (NOW - 86400 * 2, "alarm_control_panel.alarmo", "armed_away", "Robert"),
    (NOW - 86400 * 2 + 30, "binary_sensor.hall_motion", "on", None),
    (NOW - 86400 * 2 + 60, "binary_sensor.hall_motion", "off", None),
    (NOW - 86400 * 1.5, "alarm_control_panel.alarmo", "disarmed", "Robert"),
    (NOW - 7200, "alarm_control_panel.alarmo_garage", "armed_away", "Robert"),
    (NOW - 3600, "binary_sensor.front_door", "on", None),
]
# The busy corridor switches every 2.5 minutes, around the clock
HISTORY += [(NOW - 86400 * 7 + i * 150, "binary_sensor.busy_motion", "on" if i % 2 == 0 else "off", None)
            for i in range(int(86400 * 7 / 150) - 1)]
arming_started = {}
PLATFORMS = {"alarm_control_panel.alarmo": "alarmo", "alarm_control_panel.alarmo_garage": "alarmo",
             "alarm_control_panel.other": "manual", "binary_sensor.front_door": "mqtt",
             "binary_sensor.hall_motion": "mqtt", "binary_sensor.smoke": "mqtt", "binary_sensor.garage_door": "mqtt",
             "binary_sensor.busy_motion": "mqtt"}
LABELS = {"binary_sensor.front_door": ["alarmstrong_history"]}

lock = threading.Lock()
clients = []  # (connection, {subscription id: (kind, data)})


def send_frame(conn, text):
    data = text.encode("utf-8")
    header = bytes([0x81])
    if len(data) < 126:
        header += bytes([len(data)])
    elif len(data) < 65536:
        header += bytes([126]) + struct.pack(">H", len(data))
    else:
        header += bytes([127]) + struct.pack(">Q", len(data))
    conn.sendall(header + data)


def read_frame(conn):
    head = conn.recv(2)
    if len(head) < 2:
        return None, None
    opcode, length = head[0] & 0x0F, head[1] & 0x7F
    if length == 126:
        length = struct.unpack(">H", conn.recv(2))[0]
    elif length == 127:
        length = struct.unpack(">Q", conn.recv(8))[0]
    mask = conn.recv(4) if head[1] & 0x80 else b"\0\0\0\0"
    payload = b""
    while len(payload) < length:
        chunk = conn.recv(length - len(payload))
        if not chunk:
            return None, None
        payload += chunk
    return opcode, bytes(b ^ mask[i % 4] for i, b in enumerate(payload))


def state_object(entity_id):
    s = STATES[entity_id]
    return {"entity_id": entity_id, "state": s["state"], "attributes": s["attributes"]}


def compressed(entity_id):
    s = STATES[entity_id]
    return {"s": s["state"], "a": s["attributes"], "lu": s["lc"]}


def broadcast_change(entity_id):
    """Sends the new state to every subscribe_entities subscription that covers the entity."""
    with lock:
        for conn, subs in clients:
            for sub_id, (kind, data) in subs.items():
                if kind == "entities" and entity_id in data:
                    s = STATES[entity_id]
                    event = {"c": {entity_id: {"+": {"s": s["state"], "a": s["attributes"], "lu": s["lc"]}}}}
                    try:
                        send_frame(conn, json.dumps({"id": sub_id, "type": "event", "event": event}))
                    except OSError:
                        pass


def broadcast_event(event_type, data):
    with lock:
        for conn, subs in clients:
            for sub_id, (kind, wanted) in subs.items():
                if kind == "events" and wanted in (event_type, None):
                    message = {"id": sub_id, "type": "event", "event": {"event_type": event_type, "data": data}}
                    try:
                        send_frame(conn, json.dumps(message))
                    except OSError:
                        pass


def set_state(entity_id, state, **attributes):
    if STATES[entity_id]["state"] != state:
        STATES[entity_id]["lc"] = time.time()
        HISTORY.append((time.time(), entity_id, state, attributes.get("changed_by")))
    STATES[entity_id]["state"] = state
    STATES[entity_id]["attributes"].update(attributes)
    print(f"{entity_id} -> {state}")
    broadcast_change(entity_id)


def call_service(service, entity_id, code, force=False):
    panel = STATES.get(entity_id)
    if panel is None:
        return "not_found", "Entity not found"
    attrs = panel["attributes"]
    needs_code = attrs.get("code_format") and (service == "alarm_disarm" or attrs.get("code_arm_required"))
    if needs_code and code != CODE:
        broadcast_event("alarmo_failed_to_arm", {"entity_id": entity_id, "reason": "invalid_code"})
        return "invalid_code", "Wrong code"
    if service == "alarm_disarm":
        set_state(entity_id, "disarmed", arm_mode=None, next_state=None, changed_by="Alarmstrong")
        return None, None
    mode = "armed_" + service.removeprefix("alarm_arm_")
    blocked = attrs.get("open_sensors")
    if entity_id == "alarm_control_panel.alarmo" and mode == "armed_away" and blocked and not force and not fail_late:
        broadcast_event("alarmo_failed_to_arm", {"entity_id": entity_id, "reason": "open_sensors",
                                                 "sensors": list(blocked), "command": "arm_away",
                                                 "area_id": None})
        return None, None
    set_state(entity_id, "arming", arm_mode=mode, next_state=mode, changed_by="Alarmstrong")
    arming_started[entity_id] = time.time()

    def finish():
        time.sleep(ARMING_SECONDS)
        if STATES[entity_id]["state"] == "arming":
            if blocked and mode == "armed_away" and not force:
                broadcast_event("alarmo_failed_to_arm", {"entity_id": entity_id, "reason": "open_sensors",
                                                         "sensors": list(blocked), "command": "arm_away", "area_id": None})
                set_state(entity_id, "disarmed", arm_mode=None, next_state=None)
            else:
                set_state(entity_id, mode, next_state=None)

    threading.Thread(target=finish, daemon=True).start()
    return None, None


def handle(conn):
    request = b""
    while b"\r\n\r\n" not in request:
        chunk = conn.recv(1024)
        if not chunk:
            return
        request += chunk
    headers = {line.split(":", 1)[0].strip().lower(): line.split(":", 1)[1].strip()
               for line in request.decode("latin-1").split("\r\n")[1:] if ":" in line}
    if "/api/websocket" not in request.split(b"\r\n")[0].decode():
        conn.sendall(b"HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\n\r\n")
        return
    accept = base64.b64encode(hashlib.sha1((headers["sec-websocket-key"] + WS_GUID).encode()).digest()).decode()
    conn.sendall(("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n"
                  f"Sec-WebSocket-Accept: {accept}\r\n\r\n").encode())

    subs = {}
    send_frame(conn, json.dumps({"type": "auth_required", "ha_version": "2026.12.0"}))
    authed = False
    try:
        while True:
            opcode, payload = read_frame(conn)
            if opcode is None or opcode == 0x8:
                break
            if opcode == 0x9:  # ping -> pong
                conn.sendall(bytes([0x8A, len(payload)]) + payload)
                continue
            if opcode != 0x1:
                continue
            msg = json.loads(payload)
            kind, mid = msg.get("type"), msg.get("id")
            if not authed:
                if kind == "auth" and msg.get("access_token") == TOKEN:
                    authed = True
                    send_frame(conn, json.dumps({"type": "auth_ok", "ha_version": "2026.12.0"}))
                    with lock:
                        clients.append((conn, subs))
                else:
                    send_frame(conn, json.dumps({"type": "auth_invalid", "message": "Invalid access token"}))
                    break
                continue

            def result(value=None, error=None):
                body = {"id": mid, "type": "result", "success": error is None}
                if error:
                    body["error"] = {"code": error[0], "message": error[1]}
                else:
                    body["result"] = value
                send_frame(conn, json.dumps(body))

            if kind == "get_states":
                result([state_object(e) for e in STATES])
            elif kind == "config/entity_registry/list":
                result([{"entity_id": e, "platform": p, "labels": LABELS.get(e, [])} for e, p in PLATFORMS.items()])
            elif kind == "subscribe_events":
                subs[mid] = ("events", msg.get("event_type"))
                result()
            elif kind == "subscribe_entities":
                ids = [e for e in msg.get("entity_ids", list(STATES)) if e in STATES]
                subs[mid] = ("entities", set(ids))
                result()
                send_frame(conn, json.dumps({"id": mid, "type": "event",
                                             "event": {"a": {e: compressed(e) for e in ids}}}))
            elif kind == "call_service":
                data = msg.get("service_data") or {}
                code = data.get("code")
                if msg.get("domain") == "alarmo" and msg.get("service") == "arm":
                    # Alarmo's own service: mode "away" etc., force arms despite open sensors
                    err = call_service("alarm_arm_" + data.get("mode", "away"), data.get("entity_id"), code,
                                       force=bool(data.get("force")))
                else:
                    err = call_service(msg.get("service"), (msg.get("target") or {}).get("entity_id"), code)
                result(None if err[0] is None else None, None if err[0] is None else err)
            elif kind == "alarmo/sensors":
                result({e: dict(c, entity_id=e, enabled=True, always_on=c.get("always_on", False))
                        for e, c in SENSORS.items()})
            elif kind == "alarmo/entities":
                result([{"entity_id": e, "area_id": a} for e, a in AREAS.items()])
            elif kind == "alarmo/countdown":
                entity = msg.get("entity_id")
                started = arming_started.get(entity)
                remaining = 0
                state = STATES.get(entity, {}).get("state")
                total = ARMING_SECONDS if state == "arming" else ENTRY_SECONDS
                if started and state in ("arming", "pending"):
                    remaining = max(0.0, total - (time.time() - started))
                result({"delay": total if remaining else None, "remaining": remaining})
            elif kind == "history/history_during_period":
                out = {}
                start_time = datetime.fromisoformat(msg["start_time"].replace("Z", "+00:00")).timestamp()
                for e in msg.get("entity_ids", []):
                    changes = sorted(h for h in HISTORY if h[1] == e and h[0] >= start_time)
                    start = {"s": "off" if e.startswith("binary") else "disarmed", "a": {}, "lu": NOW - 86400 * 7}
                    out[e] = [start] + [{"s": st, "a": {"changed_by": by} if by else {}, "lu": t}
                                        for t, _, st, by in changes]
                print(f"history since {(time.time() - start_time) / 3600:.0f} h for {len(out)} entities: "
                      f"{sum(len(v) for v in out.values())} entries")
                result(out)
            elif kind == "ping":
                send_frame(conn, json.dumps({"id": mid, "type": "pong"}))
            else:
                result(error=("unknown_command", f"Unknown command {kind}"))
    except (OSError, ValueError) as e:
        print("connection closed:", e)
    finally:
        with lock:
            clients[:] = [c for c in clients if c[0] is not conn]
        conn.close()


def console():
    global fail_late
    for line in sys.stdin:
        command = line.strip()
        if command == "t":
            set_state("alarm_control_panel.alarmo", "triggered")
        elif command == "d":
            set_state("alarm_control_panel.alarmo", "disarmed", arm_mode=None)
        elif command == "p":
            entity = "alarm_control_panel.alarmo"
            set_state(entity, "pending", next_state="triggered")
            arming_started[entity] = time.time()

            def trigger():
                time.sleep(ENTRY_SECONDS)
                if STATES[entity]["state"] == "pending":
                    set_state(entity, "triggered", next_state=None)

            threading.Thread(target=trigger, daemon=True).start()
        elif command == "l":
            fail_late = not fail_late
            print("fails after the delay" if fail_late else "fails at once")
        elif command == "h":
            call_service("alarm_arm_away", "alarm_control_panel.alarmo", CODE)
        elif command == "n":
            extra = "alarm_control_panel.alarmo_attic"
            if extra in STATES:
                for table in (STATES, AREAS, PLATFORMS):
                    table.pop(extra)
            else:
                STATES[extra] = json.loads(json.dumps(STATES["alarm_control_panel.alarmo_garage"]))
                STATES[extra]["attributes"]["friendly_name"] = "Attic"
                AREAS[extra], PLATFORMS[extra] = "attic", "alarmo"
            broadcast_event("entity_registry_updated", {"entity_id": extra})
        elif command == "b":
            busy = "binary_sensor.busy_motion"
            before = LABELS.get(busy, [])
            LABELS[busy] = [] if before else ["alarmstrong_history"]
            broadcast_event("entity_registry_updated",
                            {"action": "update", "entity_id": busy, "changes": {"labels": before}})
        elif command == "o":
            door = "off" if STATES["binary_sensor.front_door"]["state"] == "on" else "on"
            STATES["alarm_control_panel.alarmo"]["attributes"]["open_sensors"] = (
                {"binary_sensor.front_door": "on"} if door == "on" else None)
            set_state("binary_sensor.front_door", door)
        elif command == "m":
            set_state("binary_sensor.hall_motion",
                      "off" if STATES["binary_sensor.hall_motion"]["state"] == "on" else "on")
        elif command == "c":
            STATES["alarm_control_panel.alarmo"]["attributes"]["open_sensors"] = None
            set_state("alarm_control_panel.alarmo", STATES["alarm_control_panel.alarmo"]["state"])


def use_demo_names(path):
    """Translated names and a closed window instead of the busy corridor, for the help screenshots."""
    with open(path, encoding="utf-8") as f:
        names = json.load(f)
    for table in (STATES, SENSORS, PLATFORMS):
        table["binary_sensor.living_room_window"] = table.pop("binary_sensor.busy_motion")
    STATES["binary_sensor.living_room_window"]["attributes"]["device_class"] = "window"
    SENSORS["binary_sensor.living_room_window"].update(type="window", modes=["armed_away", "armed_home"])
    for entity, key in (("alarm_control_panel.alarmo", "house"), ("alarm_control_panel.alarmo_garage", "garage"),
                        ("binary_sensor.front_door", "front_door"), ("binary_sensor.hall_motion", "hall_motion"),
                        ("binary_sensor.smoke", "smoke"), ("binary_sensor.garage_door", "garage_door"),
                        ("binary_sensor.living_room_window", "living_room_window")):
        STATES[entity]["attributes"]["friendly_name"] = names[key]
    STATES["alarm_control_panel.alarmo_garage"]["attributes"]["changed_by"] = names["person"]
    HISTORY[:] = [(t, e, st, by and names["person"]) for t, e, st, by in HISTORY if e != "binary_sensor.busy_motion"]


def main():
    port = int(sys.argv[1]) if len(sys.argv) > 1 else 8123
    if len(sys.argv) > 2:
        use_demo_names(sys.argv[2])
    server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    server.bind(("0.0.0.0", port))
    server.listen()
    print(f"Mock Home Assistant with Alarmo on port {port}, token '{TOKEN}', code '{CODE}'", flush=True)
    threading.Thread(target=console, daemon=True).start()
    while True:
        conn, _ = server.accept()
        threading.Thread(target=handle, args=(conn,), daemon=True).start()


if __name__ == "__main__":
    main()
