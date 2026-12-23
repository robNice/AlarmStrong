"""Password-protected web page to switch the test sensors of a Home Assistant with Alarmo.

Needs Python 3.9+ and no packages. Settings come from config.env next to this file or from the environment.
The Home Assistant token stays on the server. The page shows the sensors set up in Alarmo, grouped by panel, and
switches only those with an input_boolean of the same name behind them.
"""
import base64
import hashlib
import hmac
import json
import os
import secrets
import signal
import socket
import ssl
import struct
import sys
import threading
import time
import urllib.error
import urllib.parse
import urllib.request
from http.cookies import CookieError, SimpleCookie
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

HERE = Path(__file__).resolve().parent
SESSION_SECONDS = 12 * 3600
MAX_FAILURES = 10          # wrong passwords per address ...
FAILURE_SECONDS = 600      # ... within this time
MAX_BODY = 4096
CACHE_SECONDS = 1.0        # states
LAYOUT_SECONDS = 30        # panels and sensors set up in Alarmo
TIMEOUT = 10
SETTINGS = ("HA_URL", "HA_TOKEN", "PASSWORD", "HOST", "PORT")


def load_config():
    # systemd and Docker pass the settings in the environment; the file may be unreadable for the service then.
    if os.environ.get("HA_TOKEN"):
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
    missing = [k for k in ("HA_URL", "HA_TOKEN", "PASSWORD") if not values.get(k)]
    if missing:
        raise SystemExit("Missing settings in config.env: " + ", ".join(missing))
    if not values["HA_URL"].startswith(("http://", "https://")):
        raise SystemExit("HA_URL in config.env has to start with http:// or https://")
    return values


class HomeAssistantError(Exception):
    """An answer of Home Assistant that the tester should read."""


class UnknownSensor(Exception):
    pass


class WebSocket:
    """Just enough of a WebSocket client for a few Home Assistant commands: Alarmo tells its setup only there."""

    def __init__(self, url, token):
        parts = urllib.parse.urlsplit(url)
        secure = parts.scheme == "https"
        self.socket = socket.create_connection((parts.hostname, parts.port or (443 if secure else 80)), TIMEOUT)
        try:
            if secure:
                self.socket = ssl.create_default_context().wrap_socket(self.socket, server_hostname=parts.hostname)
            self.reader, self.last_id = self.socket.makefile("rb"), 0
            self.handshake(parts)
            self.receive()  # auth_required
            self.send({"type": "auth", "access_token": token})
            if self.receive().get("type") != "auth_ok":
                raise HomeAssistantError("Home Assistant rejects the token")
        except BaseException:
            self.socket.close()
            raise

    def __enter__(self):
        return self

    def __exit__(self, *_):
        self.reader.close()
        self.socket.close()

    def handshake(self, parts):
        key = base64.b64encode(os.urandom(16)).decode()
        self.socket.sendall((f"GET {parts.path}/api/websocket HTTP/1.1\r\nHost: {parts.netloc.rpartition('@')[2]}\r\n"
                             "Upgrade: websocket\r\nConnection: Upgrade\r\n"
                             f"Sec-WebSocket-Key: {key}\r\nSec-WebSocket-Version: 13\r\n\r\n").encode())
        status = self.reader.readline().split()
        headers = {}
        while (line := self.reader.readline().strip()):
            name, _, value = line.decode("latin-1").partition(":")
            headers[name.lower()] = value.strip()
        accept = base64.b64encode(hashlib.sha1((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").encode()).digest())
        if status[1:2] != [b"101"] or headers.get("sec-websocket-accept") != accept.decode():
            raise ConnectionError("no WebSocket at HA_URL")

    def read(self, count):
        data = self.reader.read(count)
        if len(data) < count:
            raise ConnectionError("connection closed")
        return data

    def send_frame(self, opcode, data):
        length, mask = len(data), os.urandom(4)
        if length < 126:
            header = struct.pack(">BB", 0x80 | opcode, 0x80 | length)
        elif length < 65536:
            header = struct.pack(">BBH", 0x80 | opcode, 0xFE, length)
        else:
            header = struct.pack(">BBQ", 0x80 | opcode, 0xFF, length)
        self.socket.sendall(header + mask + bytes(b ^ mask[i % 4] for i, b in enumerate(data)))

    def send(self, message):
        self.send_frame(0x1, json.dumps(message).encode())

    def receive(self):
        text = b""
        while True:
            first, length = self.read(2)
            if length == 126:
                length, = struct.unpack(">H", self.read(2))
            elif length == 127:
                length, = struct.unpack(">Q", self.read(8))
            data, opcode = self.read(length), first & 0x0F
            if opcode == 0x8:
                raise ConnectionError("connection closed")
            if opcode == 0x9:
                self.send_frame(0xA, data)
            elif opcode in (0x0, 0x1):
                text += data
                if first & 0x80:
                    return json.loads(text)

    def command(self, kind):
        self.last_id += 1
        self.send({"id": self.last_id, "type": kind})
        while (answer := self.receive()).get("id") != self.last_id:
            pass
        if not answer.get("success"):
            raise HomeAssistantError("Alarmo does not answer. Is it set up in Home Assistant?")
        return answer["result"]


class HomeAssistant:
    def __init__(self, url, token):
        self.url, self.token = url.rstrip("/"), token
        self.lock, self.cached, self.cached_at = threading.Lock(), None, 0.0
        self.layout, self.layout_at = None, 0.0

    def request(self, path, body=None):
        request = urllib.request.Request(
            self.url + path,
            None if body is None else json.dumps(body).encode(),
            {"Authorization": "Bearer " + self.token, "Content-Type": "application/json"},
        )
        with urllib.request.urlopen(request, timeout=TIMEOUT) as response:
            return json.load(response)

    def alarmo(self):
        """Panels and sensors as set up in Alarmo: ([{entity_id, area_id}], {entity_id: {area, always_on, ...}})."""
        if self.layout is None or time.monotonic() - self.layout_at > LAYOUT_SECONDS:
            with WebSocket(self.url, self.token) as connection:
                self.layout = connection.command("alarmo/entities"), connection.command("alarmo/sensors")
            self.layout_at = time.monotonic()
        return self.layout

    def overview(self, fresh=False):
        """All sensors once, and the panels with the ids of their sensors. The master panel watches every sensor."""
        with self.lock:
            if fresh or self.cached is None or time.monotonic() - self.cached_at > CACHE_SECONDS:
                entities, configs = self.alarmo()
                states = {s["entity_id"]: s for s in self.request("/api/states")}

                def label(entity_id):
                    attributes = states.get(entity_id, {}).get("attributes", {})
                    return attributes.get("friendly_name") or entity_id.split(".", 1)[1]

                sensors, areas = {}, {}
                for entity_id in sorted(configs, key=lambda e: label(e).lower()):
                    config = configs[entity_id]
                    if not config.get("enabled", True):
                        continue
                    state = states.get(entity_id, {"state": "unavailable", "attributes": {}})
                    helper = states.get("input_boolean." + entity_id.split(".", 1)[1])
                    areas[entity_id] = config.get("area")
                    sensors[entity_id] = {
                        "name": label(entity_id), "type": state["attributes"].get("device_class") or "",
                        "always": bool(config.get("always_on")), "switchable": helper is not None,
                        # The helper changes first, the sensor a moment later
                        "state": helper["state"] if helper else state["state"]}
                panels = []
                for entity in entities:
                    entity_id, area = entity["entity_id"], entity.get("area_id")
                    if entity_id not in states:
                        continue
                    master = area in (None, 0, "0")
                    panels.append({"id": entity_id, "name": label(entity_id), "state": states[entity_id]["state"],
                                   "master": master, "sensors": [s for s in sensors if master or areas[s] == area]})
                panels.sort(key=lambda p: (not p["master"], p["name"].lower()))
                self.cached, self.cached_at = {"sensors": sensors, "panels": panels}, time.monotonic()
            return self.cached

    def switch(self, entity_id, on):
        if not self.overview()["sensors"].get(entity_id, {}).get("switchable"):
            raise UnknownSensor(entity_id)
        self.request("/api/services/input_boolean/turn_" + ("on" if on else "off"),
                     {"entity_id": "input_boolean." + entity_id.split(".", 1)[1]})


class Sessions:
    def __init__(self, password):
        self.password, self.lock = password.encode(), threading.Lock()
        self.sessions, self.failures = {}, {}

    def login(self, password, address):
        """Returns a session id, None for a wrong password, False when the address is blocked."""
        now = time.monotonic()
        with self.lock:
            self.failures = {a: t for a, t in ((a, [x for x in t if now - x < FAILURE_SECONDS])
                                               for a, t in self.failures.items()) if t}
            if len(self.failures.get(address, [])) >= MAX_FAILURES:
                return False
            if not hmac.compare_digest(password.encode(), self.password):
                self.failures.setdefault(address, []).append(now)
                return None
            self.failures.pop(address, None)
            self.sessions = {s: end for s, end in self.sessions.items() if end > now}
            session = secrets.token_urlsafe(32)
            self.sessions[session] = now + SESSION_SECONDS
            return session

    def valid(self, session):
        with self.lock:
            return self.sessions.get(session, 0) > time.monotonic()

    def logout(self, session):
        with self.lock:
            self.sessions.pop(session, None)


class Handler(BaseHTTPRequestHandler):
    server_version, sys_version = "sensor-web", ""
    timeout = 20
    ha = sessions = page = None

    def reply(self, status, body, content_type="application/json", cookie=None):
        data = body if isinstance(body, bytes) else json.dumps(body).encode()
        self.send_response(status)
        self.send_header("Content-Type", content_type + "; charset=utf-8")
        self.send_header("Content-Length", str(len(data)))
        self.send_header("Cache-Control", "no-store")
        self.send_header("X-Content-Type-Options", "nosniff")
        self.send_header("X-Frame-Options", "DENY")
        self.send_header("Referrer-Policy", "no-referrer")
        self.send_header("Content-Security-Policy",
                         "default-src 'none'; style-src 'unsafe-inline'; script-src 'unsafe-inline'; connect-src 'self'")
        if cookie is not None:
            self.send_header("Set-Cookie", cookie)
        self.end_headers()
        self.wfile.write(data)

    def session(self):
        try:
            morsel = SimpleCookie(self.headers.get("Cookie", "")).get("session")
        except CookieError:
            return ""
        return morsel.value if morsel else ""

    def call_ha(self, action):
        try:
            self.reply(200, action())
        except UnknownSensor:
            self.reply(404, {"error": "Unknown sensor"})
        except HomeAssistantError as error:
            self.log_message("%s", error)
            self.reply(502, {"error": str(error)})
        except (OSError, ValueError) as error:  # URLError, HTTPError and timeouts are OSErrors
            self.log_message("Home Assistant: %s", error)
            self.reply(502, {"error": "Home Assistant does not answer"})

    def do_GET(self):
        path = self.path.split("?", 1)[0]
        if path == "/":
            self.reply(200, self.page, "text/html")
        elif path != "/api/sensors":
            self.reply(404, {"error": "Not found"})
        elif not self.sessions.valid(self.session()):
            self.reply(401, {"error": "Please sign in"})
        else:
            self.call_ha(self.ha.overview)

    def do_POST(self):
        # A JSON body cannot be sent by a form on another site.
        try:
            length = int(self.headers.get("Content-Length", ""))
        except ValueError:
            length = -1
        if not 0 <= length <= MAX_BODY or self.headers.get_content_type() != "application/json":
            self.close_connection = True
            return self.reply(400, {"error": "Bad request"})
        try:
            body = json.loads(self.rfile.read(length))
        except ValueError:
            body = None
        if not isinstance(body, dict):
            return self.reply(400, {"error": "Bad request"})

        if self.path == "/api/login":
            session = self.sessions.login(str(body.get("password", "")), self.client_address[0])
            if session is False:
                return self.reply(429, {"error": "Too many attempts, try again in 10 minutes"})
            if session is None:
                return self.reply(401, {"error": "Wrong password"})
            return self.reply(200, {}, cookie=f"session={session}; HttpOnly; SameSite=Strict; Path=/; Max-Age={SESSION_SECONDS}")
        if not self.sessions.valid(self.session()):
            return self.reply(401, {"error": "Please sign in"})
        if self.path == "/api/logout":
            self.sessions.logout(self.session())
            return self.reply(200, {}, cookie="session=; HttpOnly; SameSite=Strict; Path=/; Max-Age=0")
        if self.path == "/api/switch":
            if not isinstance(body.get("id"), str) or not isinstance(body.get("on"), bool):
                return self.reply(400, {"error": "Bad request"})

            def action():
                self.ha.switch(body["id"], body["on"])
                return self.ha.overview(fresh=True)
            return self.call_ha(action)
        self.reply(404, {"error": "Not found"})


def main():
    config = load_config()
    Handler.ha = HomeAssistant(config["HA_URL"], config["HA_TOKEN"])
    Handler.sessions = Sessions(config["PASSWORD"])
    Handler.page = (HERE / "index.html").read_bytes()
    host, port = config.get("HOST") or "0.0.0.0", int(config.get("PORT") or 8090)
    server = ThreadingHTTPServer((host, port), Handler)
    signal.signal(signal.SIGTERM, lambda *_: sys.exit(0))  # docker stop, systemctl stop
    print(f"Listening on {host}:{port}, stop with Ctrl+C", flush=True)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        print("Stopped")


if __name__ == "__main__":
    main()
