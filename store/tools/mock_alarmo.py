"""Minimal Home Assistant WebSocket API with Alarmo panels, for development and screenshots.

Usage: python mock_alarmo.py [port]          (default port 8123, token "test", code "1234")
The emulator reaches it at http://10.0.2.2:8123.

Serves:
  auth, get_states, config/entity_registry/list, subscribe_events, subscribe_entities, call_service
Panels:
  alarm_control_panel.alarmo        Alarmo master, code for disarming, all modes
  alarm_control_panel.alarmo_garage Alarmo area, code also for arming, home/away only
  alarm_control_panel.other         not Alarmo (must not be offered by the app)
  binary_sensor.front_door          open door that blocks arming the master "away"
Arming takes ARMING_SECONDS and passes through "arming". Arming "away" on the master with the
front door open fails with alarmo_failed_to_arm. Typing "t" + Enter in the console triggers the
master alarm, "d" disarms it.
"""
import base64
import hashlib
import json
import socket
import struct
import sys
import threading
import time

WS_GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11"
TOKEN = "test"
CODE = "1234"
ARMING_SECONDS = 5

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
}
PLATFORMS = {"alarm_control_panel.alarmo": "alarmo", "alarm_control_panel.alarmo_garage": "alarmo",
             "alarm_control_panel.other": "manual", "binary_sensor.front_door": "mqtt"}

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
    return {"s": s["state"], "a": s["attributes"]}


def broadcast_change(entity_id):
    """Sends the new state to every subscribe_entities subscription that covers the entity."""
    with lock:
        for conn, subs in clients:
            for sub_id, (kind, data) in subs.items():
                if kind == "entities" and entity_id in data:
                    s = STATES[entity_id]
                    event = {"c": {entity_id: {"+": {"s": s["state"], "a": s["attributes"]}}}}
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
    if entity_id == "alarm_control_panel.alarmo" and mode == "armed_away" and attrs.get("open_sensors") and not force:
        broadcast_event("alarmo_failed_to_arm", {"entity_id": entity_id, "reason": "open_sensors",
                                                 "sensors": attrs["open_sensors"], "command": "arm"})
        return None, None
    set_state(entity_id, "arming", arm_mode=mode, next_state=mode, changed_by="Alarmstrong")

    def finish():
        time.sleep(ARMING_SECONDS)
        if STATES[entity_id]["state"] == "arming":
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
                result([{"entity_id": e, "platform": p} for e, p in PLATFORMS.items()])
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
    for line in sys.stdin:
        command = line.strip()
        if command == "t":
            set_state("alarm_control_panel.alarmo", "triggered")
        elif command == "d":
            set_state("alarm_control_panel.alarmo", "disarmed", arm_mode=None)
        elif command == "c":
            STATES["alarm_control_panel.alarmo"]["attributes"]["open_sensors"] = None
            set_state("alarm_control_panel.alarmo", STATES["alarm_control_panel.alarmo"]["state"])


def main():
    port = int(sys.argv[1]) if len(sys.argv) > 1 else 8123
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
