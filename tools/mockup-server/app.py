"""Imitates a Home Assistant with Alarmo, so that people can try out the Alarmstrong app without an alarm system.

Needs Python 3.9+ and no packages. Settings come from config.env next to this file or from the environment.
Every tester has an own alarm system: it belongs to the token "<ACCESS_KEY>-<name>" and is created when the token is
used for the first time. On the web page at the same address, testers switch the sensors of their system. Sensor-Web
(tools/sensor-web) can be connected as well.
Everything is kept in memory only.
"""
import asyncio
import base64
import hashlib
import hmac
import json
import os
import re
import signal
import struct
import sys
import time
from collections import deque
from datetime import datetime
from pathlib import Path

HERE = Path(__file__).resolve().parent
SETTINGS = ("ACCESS_KEY", "ALARM_CODE", "HOST", "PORT")
HA_VERSION = "2026.12.0"

EXIT_SECONDS = {"armed_away": 15}  # the other modes are armed at once
ENTRY_SECONDS = 20
TRIGGER_SECONDS = 600              # then the panel returns to the state before the alarm

MAX_CONNECTIONS = 500
MAX_SYSTEMS = 200
MAX_CLIENTS = 20                   # connections of one system
MAX_SUBSCRIPTIONS = 50             # of one connection
MAX_HISTORY = 500                  # entries of one system
MAX_MESSAGE = 65536
MAX_BODY = 4096
MAX_UNSENT = 1 << 20               # bytes; whoever does not read is disconnected
IDLE_SECONDS = 14 * 86400          # unused systems are removed
REQUEST_SECONDS = 10
PING_SECONDS = 60

NAME = re.compile(r"[a-z0-9_-]{3,40}")
MASTER = "alarm_control_panel.master"
AREAS = {  # area id: (entity, name, supported_features: 1 home, 2 away, 4 night, 8 trigger)
    "house": ("alarm_control_panel.house", "House", 15),
    "garage": ("alarm_control_panel.garage", "Garage", 11),
}
MASTER_FEATURES = 11
MODE_BITS = {"armed_home": 1, "armed_away": 2, "armed_night": 4}
SENSORS = {
    # "delay": may be active while leaving and starts the entry delay. Without it, the sensor blocks arming and
    # triggers the alarm at once.
    "binary_sensor.front_door": {"name": "Front door", "class": "door", "type": "door", "area": "house",
                                 "modes": ["armed_away", "armed_home", "armed_night"], "delay": True},
    "binary_sensor.living_room_window": {"name": "Living room window", "class": "window", "type": "window",
                                         "area": "house", "modes": ["armed_away", "armed_home", "armed_night"]},
    "binary_sensor.hall_motion": {"name": "Hall motion", "class": "motion", "type": "motion", "area": "house",
                                  "modes": ["armed_away"], "delay": True},
    "binary_sensor.smoke_detector": {"name": "Smoke detector", "class": "smoke", "type": "environmental",
                                     "area": "house", "modes": [], "always": True},
    "binary_sensor.garage_door": {"name": "Garage door", "class": "garage_door", "type": "door", "area": "garage",
                                  "modes": ["armed_away", "armed_home"], "delay": True},
    "binary_sensor.garage_motion": {"name": "Garage motion", "class": "motion", "type": "motion", "area": "garage",
                                    "modes": ["armed_away"], "delay": True},
}
HISTORY_LABEL = "alarmstrong_history"  # Home Assistant's id of the label "Alarmstrong History"
LABELLED = {"binary_sensor.front_door"}  # sensors that have it at the start
HELPERS = {"input_boolean." + s.split(".", 1)[1]: s for s in SENSORS}  # Sensor-Web switches the sensors with these
PANELS = {MASTER: 0, **{entity: area for area, (entity, _, _) in AREAS.items()}}


def load_config():
    # systemd and Docker pass the settings in the environment; the file may be unreadable for the service then.
    if "ACCESS_KEY" in os.environ:
        values = {k: os.environ[k] for k in SETTINGS if k in os.environ}
    else:
        path, values = HERE / "config.env", {}
        if not path.exists():
            raise SystemExit("config.env is missing: copy config.env.example to config.env and fill it in")
        for line in path.read_text(encoding="utf-8-sig").splitlines():
            line = line.strip()
            if line and not line.startswith("#") and "=" in line:
                key, value = (part.strip() for part in line.split("=", 1))
                if len(value) > 1 and value[0] == value[-1] and value[0] in "'\"":
                    value = value[1:-1]
                values[key] = value
    missing = [k for k in ("ACCESS_KEY", "ALARM_CODE") if not values.get(k)]
    if missing:
        raise SystemExit("Missing settings in config.env: " + ", ".join(missing))
    if not re.fullmatch(r"[0-9]+", values["ALARM_CODE"]):
        raise SystemExit("ALARM_CODE in config.env may only have digits")
    return values


class CommandError(Exception):
    def __init__(self, code, message):
        super().__init__(message)
        self.code = code


class Area:
    def __init__(self):
        self.timer = None
        self.set("disarmed")

    def set(self, state, mode=None, seconds=0, then=None, job=None, open_sensors=(), bypassed=()):
        """Changes the state; [then] runs after [seconds] unless the state changes before."""
        if self.timer:
            self.timer.cancel()
        self.state, self.mode, self.job = state, mode, job
        self.open, self.bypassed = list(open_sensors), list(bypassed)
        self.total, self.until = seconds, time.monotonic() + seconds
        self.timer = asyncio.get_running_loop().call_later(seconds, then) if then else None


class System:
    """The alarm system of one tester: two areas and the master panel, whose state follows from them."""

    def __init__(self, code):
        self.code, self.clients, self.used = code, set(), time.monotonic()
        self.areas, self.published = {}, {}
        self.changed = {}  # entity: time of the last state change
        self.history = deque(maxlen=MAX_HISTORY)  # (time, entity, state, attributes)
        self.labelled = set(LABELLED)
        self.reset()

    def reset(self):
        self.stop()
        self.areas = {area: Area() for area in AREAS}
        self.active = dict.fromkeys(SENSORS, False)
        self.changed_by = None
        now = time.time()
        self.history.clear()
        # A little past, so that the history in the app is not empty
        for ago, entity, state, by in (
                (93600, MASTER, "armed_away", "Alex"), (93600, "alarm_control_panel.house", "armed_away", "Alex"),
                (93600, "alarm_control_panel.garage", "armed_away", "Alex"),
                (64800, "binary_sensor.front_door", "on", None), (64790, "binary_sensor.front_door", "off", None),
                (64785, MASTER, "disarmed", "Alex"), (64785, "alarm_control_panel.house", "disarmed", "Alex"),
                (64785, "alarm_control_panel.garage", "disarmed", "Alex"),
                (7200, "binary_sensor.garage_door", "on", None), (7100, "binary_sensor.garage_door", "off", None)):
            self.history.append((now - ago, entity, state, {"changed_by": by} if by else {}))
        for sensor in SENSORS:
            self.label(sensor, sensor in LABELLED)
        if not self.published:
            self.published = {entity: self.view(entity) for entity in (*PANELS, *SENSORS)}
            self.changed = {entity: next((t for t, e, _, _ in reversed(self.history) if e == entity), now - 93600)
                            for entity in self.published}
        self.publish()

    def stop(self):
        for area in self.areas.values():
            if area.timer:
                area.timer.cancel()

    # ---- What Home Assistant shows ----

    def panel_areas(self, entity):
        area = PANELS[entity]
        return list(self.areas) if area == 0 else [area]

    def panel_state(self, entity):
        states = [self.areas[a].state for a in self.panel_areas(entity)]
        for state in ("triggered", "pending", "arming"):
            if state in states:
                return state
        return states[0] if len(set(states)) == 1 else "disarmed"

    def view(self, entity):
        """State and attributes of an entity."""
        if entity in SENSORS:
            sensor = SENSORS[entity]
            return ("on" if self.active[entity] else "off",
                    {"friendly_name": sensor["name"], "device_class": sensor["class"]})
        ids = self.panel_areas(entity)
        areas, state = [self.areas[a] for a in ids], self.panel_state(entity)
        mode = next((a.mode for a in areas if a.state == state), None)
        name, features = ("Master", MASTER_FEATURES) if entity == MASTER else AREAS[ids[0]][1:]
        open_sensors = {s: "on" for a in areas for s in a.open}
        return state, {
            "friendly_name": name, "code_format": "number", "code_arm_required": False,
            "supported_features": features, "arm_mode": mode, "changed_by": self.changed_by,
            "next_state": mode if state == "arming" else "triggered" if state == "pending" else None,
            "open_sensors": open_sensors or None, "bypassed_sensors": [s for a in areas for s in a.bypassed] or None,
        }

    def compressed(self, entity):
        state, attributes = self.published[entity]
        return {"s": state, "a": attributes, "lu": self.changed[entity]}

    def states(self):
        """All entities as in "get_states" and /api/states."""
        states = [{"entity_id": e, "state": state, "attributes": attributes}
                  for e, (state, attributes) in self.published.items()]
        return states + [{"entity_id": h, "state": self.published[s][0],
                          "attributes": {"friendly_name": SENSORS[s]["name"]}} for h, s in HELPERS.items()]

    def publish(self):
        """Tells the connected apps what is different since the last time."""
        now = time.time()
        for entity, (old_state, old_attributes) in list(self.published.items()):
            state, attributes = self.published[entity] = self.view(entity)
            diff = {}
            if attributes != old_attributes:
                diff["a"] = attributes
            if state != old_state:
                self.changed[entity] = now
                self.history.append((now, entity, state, {
                    k: attributes[k] for k in ("changed_by", "open_sensors") if attributes.get(k)}))
                diff.update(s=state, lu=now)
            if diff:
                for client in list(self.clients):
                    client.entity_changed(entity, {"c": {entity: {"+": diff}}})

    def fire(self, event_type, data):
        for client in list(self.clients):
            client.event_fired(event_type, data)

    def labels(self, entity):
        return [HISTORY_LABEL] if entity in self.labelled else []

    def label(self, sensor, on):
        """Adds or removes the label and tells it like Home Assistant, with the old value in "changes"."""
        before = self.labels(sensor)
        (self.labelled.add if on else self.labelled.discard)(sensor)
        if self.labels(sensor) != before:
            self.fire("entity_registry_updated", {"action": "update", "entity_id": sensor, "changes": {"labels": before}})

    # ---- What Alarmo does ----

    def open_sensors(self, area_ids, mode, leaving=False):
        """Active sensors that keep the areas from being armed; while [leaving], some may still be active."""
        return [s for s, c in SENSORS.items() if self.active[s] and c["area"] in area_ids and mode in c["modes"]
                and not (leaving and c.get("delay"))]

    def failed_to_arm(self, entity, reason, mode=None, sensors=()):
        self.fire("alarmo_failed_to_arm", {
            "entity_id": entity, "area_id": PANELS[entity] or None, "reason": reason, "sensors": list(sensors),
            "command": mode.replace("armed", "arm") if mode else "disarm"})

    def arm(self, entity, mode, force=False):
        ids = self.panel_areas(entity)
        features = MASTER_FEATURES if entity == MASTER else AREAS[ids[0]][2]
        if not MODE_BITS.get(mode, 0) & features:
            raise CommandError("not_supported", "The panel does not support this mode")
        if any(self.areas[a].state in ("pending", "triggered") for a in ids):
            raise CommandError("home_assistant_error", "Disarm the panel first")
        seconds = EXIT_SECONDS.get(mode, 0)
        blocking = self.open_sensors(ids, mode, leaving=seconds > 0)
        self.changed_by = "Tester"
        if blocking and not force:
            for a in ids:
                self.areas[a].open = [s for s in blocking if SENSORS[s]["area"] == a]
            self.failed_to_arm(entity, "open_sensors", mode, blocking)
        elif seconds:
            job = (entity, mode, force)
            for a in ids:
                self.areas[a].set("arming", mode, seconds, lambda a=a: self.finish_arming(a), job)
        else:
            for a in ids:
                self.areas[a].set(mode, mode, bypassed=self.open_sensors([a], mode))
        self.publish()

    def finish_arming(self, area_id):
        job = self.areas[area_id].job
        entity, mode, force = job
        ids = [a for a, area in self.areas.items() if area.job is job]
        blocking = self.open_sensors(ids, mode)
        if blocking and not force:
            self.failed_to_arm(entity, "open_sensors", mode, blocking)
            for a in ids:
                self.areas[a].set("disarmed", open_sensors=[s for s in blocking if SENSORS[s]["area"] == a])
        else:
            for a in ids:
                self.areas[a].set(mode, mode, bypassed=self.open_sensors([a], mode))
        self.publish()

    def disarm(self, entity):
        self.changed_by = "Tester"
        for a in self.panel_areas(entity):
            self.areas[a].set("disarmed")
        self.publish()

    def trigger(self, area_id, sensor=None):
        area = self.areas[area_id]
        back = area.mode if area.state != "arming" else None  # an alarm while arming cancels arming
        bypassed = area.bypassed

        def end():
            area.set(back or "disarmed", back, bypassed=bypassed)
            self.publish()
        area.set("triggered", back, TRIGGER_SECONDS, end, bypassed=bypassed,
                 open_sensors=dict.fromkeys(area.open + [sensor] if sensor else area.open))

    def switch(self, sensor, on):
        if self.active[sensor] == on:
            return
        self.active[sensor] = on
        config = SENSORS[sensor]
        area_id = config["area"]
        area = self.areas[area_id]
        watched = area.state == "pending" or area.state.startswith("armed_")
        if on and config.get("always"):
            if area.state != "triggered":
                self.trigger(area_id, sensor)
        elif on and watched and area.mode in config["modes"] and sensor not in area.bypassed:
            if not config.get("delay"):
                self.trigger(area_id, sensor)
            elif area.state != "pending":
                def end():
                    self.trigger(area_id)
                    self.publish()
                area.set("pending", area.mode, ENTRY_SECONDS, end, open_sensors=[sensor], bypassed=area.bypassed)
        self.publish()

    # ---- Commands of the app ----

    def call_service(self, message):
        domain, service = message.get("domain"), message.get("service")
        data, target = message.get("service_data") or {}, message.get("target") or {}
        entities = target.get("entity_id") or data.get("entity_id")
        entities = [entities] if isinstance(entities, str) else entities
        known = HELPERS if domain == "input_boolean" else PANELS
        if not isinstance(entities, list) or not entities or not all(e in known for e in entities):
            raise CommandError("not_found", "Entity not found")
        if domain == "input_boolean":
            if service not in ("turn_on", "turn_off"):
                raise CommandError("not_found", "Service not found")
            for entity in entities:
                self.switch(HELPERS[entity], service == "turn_on")
            return
        force = False
        if (domain, service) == ("alarmo", "arm"):
            action, mode, force = "arm", "armed_" + str(data.get("mode", "away")), bool(data.get("force"))
        elif (domain, service) == ("alarmo", "disarm"):
            action, mode = "disarm", None
        elif domain == "alarm_control_panel" and service in ("alarm_disarm", "alarm_trigger"):
            action, mode = service[len("alarm_"):], None
        elif domain == "alarm_control_panel" and str(service).startswith("alarm_arm_"):
            action, mode = "arm", "armed_" + service[len("alarm_arm_"):]
        else:
            raise CommandError("not_found", "Service not found")
        for entity in dict.fromkeys(entities):
            if action == "arm":
                self.arm(entity, mode, force)
            elif action == "trigger":
                for a in self.panel_areas(entity):
                    if self.areas[a].state != "triggered":
                        self.trigger(a)
                self.publish()
            elif str(data.get("code") or "") == self.code:
                self.disarm(entity)
            else:
                self.failed_to_arm(entity, "invalid_code")
                raise CommandError("invalid_code", "Wrong code")

    def countdown(self, entity):
        state = self.panel_state(entity) if entity in PANELS else None
        if state not in ("arming", "pending"):
            return {"delay": None, "remaining": 0}
        area = min((self.areas[a] for a in self.panel_areas(entity) if self.areas[a].state == state),
                   key=lambda a: a.until)
        return {"delay": area.total, "remaining": max(0.0, area.until - time.monotonic())}

    def past(self, entities, start):
        result = {}
        for entity in entities:
            if entity not in self.published:
                continue
            changes = [h for h in self.history if h[1] == entity]
            before = [h[2] for h in changes if h[0] < start]
            first = before[-1] if before else "off" if entity in SENSORS else "disarmed"
            result[entity] = [{"s": first, "a": {}, "lu": start}] + [
                {"s": state, "a": attributes, "lu": t} for t, _, state, attributes in changes if t >= start]
        return result

    def page(self):
        """What the web page shows."""
        return {"code": self.code,
                "panels": [{"name": self.published[p][1]["friendly_name"], "state": self.published[p][0],
                            "master": area == 0,
                            "sensors": [s for s, c in SENSORS.items() if c["area"] == area]}
                           for p, area in PANELS.items()],
                "sensors": {s: {"name": c["name"], "type": c["class"], "always": bool(c.get("always")),
                                "on": self.active[s], "history": s in self.labelled} for s, c in SENSORS.items()}}


class Systems:
    def __init__(self, access_key, code):
        self.prefix, self.code, self.systems = (access_key + "-").encode(), code, {}

    def get(self, token):
        """The system of a token, a new one if needed; None if the token is wrong or there is no room."""
        token = token.strip().encode()
        prefix, name = token[:len(self.prefix)], token[len(self.prefix):].decode("utf-8", "replace").lower()
        if not hmac.compare_digest(prefix, self.prefix) or not NAME.fullmatch(name):
            return None
        if name not in self.systems and not self.make_room():
            return None
        system = self.systems.get(name) or self.systems.setdefault(name, System(self.code))
        system.used = time.monotonic()
        return system

    def make_room(self):
        unused = sorted((s.used, name) for name, s in self.systems.items() if not s.clients)
        for used, name in unused:
            if len(self.systems) >= MAX_SYSTEMS or time.monotonic() - used > IDLE_SECONDS:
                self.systems.pop(name).stop()
        return len(self.systems) < MAX_SYSTEMS


class Client:
    """A WebSocket connection of an app, with the commands of Home Assistant that the app needs."""

    def __init__(self, reader, writer, systems):
        self.reader, self.writer, self.systems = reader, writer, systems
        self.system, self.subscriptions = None, {}  # id: ("events", type) or ("entities", ids)

    def frame(self, opcode, data):
        if self.writer.transport.get_write_buffer_size() > MAX_UNSENT:
            self.writer.transport.abort()
        if self.writer.is_closing():
            return
        size = len(data)
        if size < 126:
            header = struct.pack(">BB", 0x80 | opcode, size)
        elif size < 65536:
            header = struct.pack(">BBH", 0x80 | opcode, 126, size)
        else:
            header = struct.pack(">BBQ", 0x80 | opcode, 127, size)
        self.writer.write(header + data)

    def send(self, message):
        self.frame(0x1, json.dumps(message).encode())

    async def read_frame(self):
        first, size = await self.reader.readexactly(2)
        if not size & 0x80:
            raise ValueError("frame without mask")
        size &= 0x7F
        if size == 126:
            size, = struct.unpack(">H", await self.reader.readexactly(2))
        elif size == 127:
            size, = struct.unpack(">Q", await self.reader.readexactly(8))
        if size > MAX_MESSAGE:
            raise ValueError("message too long")
        mask = await self.reader.readexactly(4)
        data = await self.reader.readexactly(size)
        return first, bytes(b ^ mask[i % 4] for i, b in enumerate(data))

    async def receive(self):
        """The next message; None when the connection is closed or dead."""
        text, waiting = b"", False
        while True:
            try:
                first, data = await asyncio.wait_for(self.read_frame(), PING_SECONDS)
            except asyncio.TimeoutError:
                if waiting:
                    return None
                waiting = True
                self.frame(0x9, b"")
                continue
            waiting, opcode = False, first & 0x0F
            if opcode == 0x8:
                self.frame(0x8, data[:2])
                return None
            if opcode == 0x9:
                self.frame(0xA, data)
            elif opcode in (0x0, 0x1):
                text += data
                if len(text) > MAX_MESSAGE:
                    raise ValueError("message too long")
                if first & 0x80:
                    message = json.loads(text)
                    if not isinstance(message, dict):
                        raise ValueError("not an object")
                    return message

    async def run(self):
        self.send({"type": "auth_required", "ha_version": HA_VERSION})
        message = await asyncio.wait_for(self.receive(), REQUEST_SECONDS)
        if message is None:
            return
        system = self.systems.get(str(message.get("access_token", ""))) if message.get("type") == "auth" else None
        if system is None or len(system.clients) >= MAX_CLIENTS:
            await asyncio.sleep(1)  # slows down guessing
            self.send({"type": "auth_invalid", "message": "Invalid access token"})
            return
        self.system = system
        system.clients.add(self)
        try:
            self.send({"type": "auth_ok", "ha_version": HA_VERSION})
            while (message := await self.receive()) is not None:
                system.used = time.monotonic()
                self.answer(message)
                await self.writer.drain()
        finally:
            system.clients.discard(self)
            system.used = time.monotonic()

    def answer(self, message):
        number, kind = message.get("id"), message.get("type")
        if not isinstance(number, int):
            raise ValueError("message without id")
        if kind == "ping":
            return self.send({"id": number, "type": "pong"})
        try:
            result = self.command(number, kind, message)
        except CommandError as error:
            code, text = error.code, str(error)
        except (AttributeError, KeyError, OverflowError, TypeError, ValueError):
            code, text = "invalid_format", "Invalid message"
        else:
            self.send({"id": number, "type": "result", "success": True, "result": result})
            if kind == "subscribe_entities":
                entities = {e: self.system.compressed(e) for e in self.subscriptions[number][1]}
                self.send({"id": number, "type": "event", "event": {"a": entities}})
            return None
        return self.send({"id": number, "type": "result", "success": False, "error": {"code": code, "message": text}})

    def command(self, number, kind, message):
        system = self.system
        if kind == "get_states":
            return system.states()
        if kind == "config/entity_registry/list":
            return [{"entity_id": e, "platform": "alarmo" if e in PANELS else "template", "labels": system.labels(e)}
                    for e in system.published]
        if kind in ("subscribe_events", "subscribe_entities"):
            if len(self.subscriptions) >= MAX_SUBSCRIPTIONS:
                raise CommandError("home_assistant_error", "Too many subscriptions")
            if kind == "subscribe_events":
                self.subscriptions[number] = ("events", message.get("event_type"))
            else:
                wanted = set(message.get("entity_ids") or system.published)
                self.subscriptions[number] = ("entities", wanted & set(system.published))
            return None
        if kind == "unsubscribe_events":
            if self.subscriptions.pop(message["subscription"], None) is None:
                raise CommandError("not_found", "Subscription not found")
            return None
        if kind == "call_service":
            system.call_service(message)
            return {"context": {}, "response": None}
        if kind == "alarmo/sensors":
            return {e: {"entity_id": e, "name": c["name"], "type": c["type"], "area": c["area"], "modes": c["modes"],
                        "enabled": True, "always_on": bool(c.get("always")),
                        "use_exit_delay": bool(c.get("delay")), "use_entry_delay": bool(c.get("delay"))}
                    for e, c in SENSORS.items()}
        if kind == "alarmo/entities":
            return [{"entity_id": e, "area_id": area} for e, area in PANELS.items()]
        if kind == "alarmo/countdown":
            return system.countdown(message.get("entity_id"))
        if kind == "history/history_during_period":
            start = datetime.fromisoformat(re.sub(r"\.\d+", "", message["start_time"]).replace("Z", "+00:00"))
            return system.past(dict.fromkeys(message["entity_ids"]), start.timestamp())
        raise CommandError("unknown_command", "Unknown command")

    def entity_changed(self, entity, event):
        for number, (kind, wanted) in self.subscriptions.items():
            if kind == "entities" and entity in wanted:
                self.send({"id": number, "type": "event", "event": event})

    def event_fired(self, event_type, data):
        for number, (kind, wanted) in self.subscriptions.items():
            if kind == "events" and wanted in (None, event_type):
                self.send({"id": number, "type": "event", "event": {"event_type": event_type, "data": data}})


class Server:
    def __init__(self, systems):
        self.systems, self.connections = systems, 0
        self.page = (HERE / "index.html").read_bytes()

    async def connected(self, reader, writer):
        if self.connections >= MAX_CONNECTIONS:
            writer.transport.abort()
            return
        self.connections += 1
        try:
            await self.handle(reader, writer)
        except (OSError, EOFError, ValueError, RecursionError, asyncio.TimeoutError, asyncio.LimitOverrunError):
            pass  # connection lost or not a sensible request
        finally:
            self.connections -= 1
            writer.close()

    async def handle(self, reader, writer):
        head = await asyncio.wait_for(reader.readuntil(b"\r\n\r\n"), REQUEST_SECONDS)
        lines = head.decode("latin-1").split("\r\n")
        method, path, _ = lines[0].split(" ", 2)
        path = path.split("?", 1)[0]
        headers = {k.strip().lower(): v.strip() for k, _, v in (line.partition(":") for line in lines[1:] if line)}
        if path == "/api/websocket" and "sec-websocket-key" in headers:
            key = headers["sec-websocket-key"] + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11"
            accept = base64.b64encode(hashlib.sha1(key.encode()).digest()).decode()
            writer.write(("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n"
                          f"Sec-WebSocket-Accept: {accept}\r\n\r\n").encode())
            return await Client(reader, writer, self.systems).run()
        status, body = await self.answer(method, path, headers, reader)
        html = isinstance(body, bytes)
        data = body if html else json.dumps(body).encode()
        writer.write((f"HTTP/1.1 {status}\r\nContent-Type: {'text/html' if html else 'application/json'}; charset=utf-8\r\n"
                      f"Content-Length: {len(data)}\r\nConnection: close\r\nCache-Control: no-store\r\n"
                      "X-Content-Type-Options: nosniff\r\nX-Frame-Options: DENY\r\nReferrer-Policy: no-referrer\r\n"
                      "Content-Security-Policy: default-src 'none'; style-src 'unsafe-inline'; "
                      "script-src 'unsafe-inline'; connect-src 'self'\r\n\r\n").encode() + data)
        await asyncio.wait_for(writer.drain(), REQUEST_SECONDS)

    async def answer(self, method, path, headers, reader):
        if (method, path) == ("GET", "/"):
            return "200 OK", self.page
        service = re.fullmatch(r"/api/services/(\w+)/(\w+)", path) if method == "POST" else None
        if not service and (method, path) not in (("GET", "/page/state"), ("POST", "/page/switch"),
                                                  ("POST", "/page/label"), ("POST", "/page/reset"), ("GET", "/api/states")):
            return "404 Not Found", {"error": "Not found"}
        length = int(headers.get("content-length") or 0)
        if not 0 <= length <= MAX_BODY:
            return "400 Bad Request", {"error": "Bad request"}
        data = await asyncio.wait_for(reader.readexactly(length), REQUEST_SECONDS)
        scheme, _, token = headers.get("authorization", "").partition(" ")
        system = self.systems.get(token) if scheme == "Bearer" else None
        if system is None:
            await asyncio.sleep(1)
            return "401 Unauthorized", {"error": "This token is not valid. Please check the first part. The name after "
                                                 "it needs 3 to 40 letters, digits, - or _."}
        if path == "/api/states":
            return "200 OK", system.states()
        if service:  # as in Home Assistant, the body is the service data
            try:
                system.call_service({"domain": service[1], "service": service[2], "service_data": json.loads(data)})
            except (AttributeError, CommandError, TypeError, ValueError) as error:
                return "400 Bad Request", {"message": str(error)}
            return "200 OK", []
        if path in ("/page/switch", "/page/label"):
            try:
                body = json.loads(data)
                sensor, on = body["id"], body["on"]
                if sensor not in SENSORS or not isinstance(on, bool):
                    raise ValueError
            except (KeyError, TypeError, ValueError):
                return "400 Bad Request", {"error": "Bad request"}
            (system.switch if path == "/page/switch" else system.label)(sensor, on)
        elif path == "/page/reset":
            system.reset()
        return "200 OK", system.page()


async def serve(config):
    host, port = config.get("HOST") or "0.0.0.0", int(config.get("PORT") or 8124)
    server = Server(Systems(config["ACCESS_KEY"], config["ALARM_CODE"]))
    listener = await asyncio.start_server(server.connected, host, port, limit=16384)
    print(f"Listening on {host}:{port}, stop with Ctrl+C", flush=True)
    async with listener:
        await listener.serve_forever()


def main():
    config = load_config()
    signal.signal(signal.SIGTERM, lambda *_: sys.exit(0))  # docker stop, systemctl stop
    try:
        asyncio.run(serve(config))
    except KeyboardInterrupt:
        print("Stopped")


if __name__ == "__main__":
    main()
