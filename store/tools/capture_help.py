"""Takes the screenshots of the help page and writes them to assets/help/<language>.

Only the languages with names in help_demo/ have pictures of their own (default: all of them);
the app shows the English ones for the others.

Usage (project root): python store/tools/capture_help.py PHONE WATCH PACKAGE [language ...]
PHONE, WATCH: adb serials of two paired emulators (1080 px wide phone with three buttons, Wear OS large round); ADB: env variable.
WATCH can be "-": the two pictures of the watch then stay as they are.
PACKAGE: the app, set up once with the server http://10.0.2.2:8123 (token "test"), both panels, light theme.
Port 8123 has to be free: the script runs mock_alarmo.py itself, with the names of help_demo/<language>.json.
Raw screenshots go to store/help_raw (not in the repository); --convert only redoes the pictures from there.
"""
import json
import os
import re
import socket
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

from PIL import Image, ImageDraw

sys.stdout.reconfigure(encoding="utf-8")
ROOT = Path(__file__).resolve().parents[2]
HELP, RAW = ROOT / "app/src/main/assets/help", ROOT / "store/help_raw"
ADB = os.environ.get("ADB", "adb")
WIDTH, QUALITY = 540, 80
# Part of the 1080 x 2400 screenshot that matters (top, bottom), without the status bar. The bottom is
# the limit: it moves up to the next gap, so that no line of text is cut and no empty space remains
CROPS = {"main": (82, 2100), "detail": (82, 1800), "code": (655, 2250), "open_sensors": (560, 1760),
         "settings_connection": (100, 1900), "settings_display": (100, 1900), "settings_behavior": (100, 1900),
         "settings_share": (100, 1900), "alarm": (100, 1950)}
FIXED = {"code", "open_sensors"}


class Device:
    def __init__(self, serial):
        self.serial = serial

    def shell(self, command):
        return subprocess.run([ADB, "-s", self.serial, "shell", command], capture_output=True).stdout.decode("utf-8")

    def nodes(self):
        for _ in range(5):
            xml = self.shell("uiautomator dump /data/local/tmp/u.xml >/dev/null; cat /data/local/tmp/u.xml")
            if "<node" in xml:
                root = ET.fromstring(xml[xml.index("<?xml"):xml.rindex(">") + 1].encode())
                return [(n.get("text") or n.get("content-desc") or "", n.get("class"),
                         list(map(int, re.findall(r"\d+", n.get("bounds"))))) for n in root.iter("node")]
            time.sleep(0.5)
        return []

    def find(self, text, timeout=15):
        end = time.time() + timeout
        while True:
            found = [n for n in self.nodes() if n[0] == text]
            if found:
                return found
            if time.time() > end:
                raise RuntimeError(f"not found: {text!r} among {[n[0] for n in self.nodes() if n[0]]}")
            time.sleep(0.4)

    def tap(self, text, index=0):
        self.touch(self.find(text)[index][2])

    def touch(self, box):
        self.shell(f"input tap {(box[0] + box[2]) // 2} {(box[1] + box[3]) // 2}")
        time.sleep(0.7)

    def shot(self, path):
        path.write_bytes(subprocess.run([ADB, "-s", self.serial, "exec-out", "screencap", "-p"],
                                        capture_output=True).stdout)


def strings(module, language):
    folder = "values" if language == "en" else "values-" + language.replace("-", "-r")
    root = ET.parse(ROOT / module / "src/main/res" / folder / "strings.xml").getroot()

    def plain(text):
        text = re.sub(r"\\u([0-9A-Fa-f]{4})", lambda m: chr(int(m.group(1), 16)), text)
        return text.replace("\\'", "'").replace('\\"', '"')
    return {e.get("name"): plain("".join(e.itertext())) for e in root.iter("string")}


def capture(phone, watch, package, language):
    out = RAW / language
    out.mkdir(parents=True, exist_ok=True)
    names = ROOT / f"store/tools/help_demo/{language}.json"
    text = strings("app", language)
    demo = json.loads(names.read_text("utf-8"))
    server = subprocess.Popen([sys.executable, "-u", str(ROOT / "store/tools/mock_alarmo.py"), "8123", str(names)],
                              stdin=subprocess.PIPE, stdout=subprocess.DEVNULL, text=True)

    def console(command):
        server.stdin.write(command + "\n")
        server.stdin.flush()

    try:
        for device, activity in ((watch, "de.robnice.alarmstrong.wear.WearMainActivity"),
                                 (phone, "de.robnice.alarmstrong.MainActivity")):
            if not device:
                continue
            device.shell(f"am force-stop {package}")
            device.shell(f"cmd locale set-app-locales {package} --user 0 --locales {language}")
            device.shell("input keyevent KEYCODE_WAKEUP; wm dismiss-keyguard")
            device.shell(f"am start -W -n {package}/{activity}")
        # Only the background of the app remains in the status bar
        phone.shell("cmd statusbar send-disable-flag clock system-icons notification-icons")
        phone.find(demo["garage"])
        time.sleep(1.5)
        phone.shot(out / "main.png")

        phone.tap(demo["garage"])
        phone.find(demo["garage_door"])
        phone.tap(text["state_disarmed"], -1)
        phone.find(text["code_confirm"])
        phone.tap("1"), phone.tap("2")
        phone.shot(out / "code.png")
        phone.shell("input keyevent KEYCODE_BACK")
        time.sleep(0.8)

        # The other page: its dot is the second of three
        dots = [n for n in phone.nodes() if n[0].startswith(demo["house"] + ", ")]
        phone.touch(dots[0][2])
        phone.find(demo["front_door"])
        time.sleep(1)
        phone.shot(out / "detail.png")
        phone.tap(text["mode_away"])
        phone.find(text["open_sensors_title"])
        time.sleep(0.5)
        phone.shot(out / "open_sensors.png")
        phone.tap(text["action_cancel"])

        phone.tap(text["settings_title"])
        for tab in ("display", "behavior", "share", "connection"):
            phone.tap(text[f"settings_tab_{tab}"])
            time.sleep(0.8)
            if tab == "connection":
                # A typical address instead of the one of the emulator; not saved
                phone.touch(next(n for n in phone.nodes() if "EditText" in n[1])[2])
                phone.shell("input keycombination 113 29; input keyevent 67; "
                            "input text https://ha.example.com")
                time.sleep(0.5)
                if "mInputShown=true" in phone.shell("dumpsys input_method"):
                    phone.shell("input keyevent KEYCODE_BACK")
                time.sleep(1)
            phone.shot(out / f"settings_{tab}.png")
        phone.shell(f"am force-stop {package}; am start -W -n {package}/de.robnice.alarmstrong.MainActivity")
        phone.find(demo["garage"])

        if watch:
            watch.find(demo["house"])
            time.sleep(1)
            watch.shot(out / "watch_panel.png")
        phone.shell("input keyevent KEYCODE_SLEEP")
        time.sleep(1.5)
        console("t")
        if watch:
            watch.find(strings("wear", language)["state_triggered"].replace("\u00ad", ""))
        time.sleep(1.5 if watch else 4)
        phone.shot(out / "alarm.png")
        if watch:
            watch.shot(out / "watch_alarm.png")
        console("d")
        time.sleep(1)
    finally:
        phone.shell("cmd statusbar send-disable-flag none")
        server.kill()


def gap_above(image, limit, margin):
    """Bottom edge in the lowest gap of at least 12 empty rows above the limit, close below the content."""
    grey = image.convert("L").crop((80, 0, 1000, limit))
    pixels = grey.tobytes()
    width = grey.width

    def empty(y):
        row = pixels[y * width:(y + 1) * width]
        return max(row) - min(row) < 6

    y, rows = limit - 1, 0
    while y > 0 and rows < 12:
        rows = rows + 1 if empty(y) else 0
        y -= 1
    while empty(y):
        y -= 1
    return min(limit, y + margin)


def convert(language):
    target = HELP / language
    total = 0
    for name, (top, bottom) in CROPS.items():
        image = Image.open(RAW / language / f"{name}.png").convert("RGB")
        if name not in FIXED:
            # The cards of the overview have a border of their own below the content
            bottom = gap_above(image, bottom, 75 if name == "main" else 30)
        image = image.crop((0, top, image.width, bottom))
        image = image.resize((WIDTH, round(image.height * WIDTH / image.width)), Image.LANCZOS)
        image.save(target / f"{name}.webp", "WEBP", quality=QUALITY, method=6)
        total += (target / f"{name}.webp").stat().st_size
    # The two watch screens as round pictures side by side
    shots = [Image.open(RAW / language / f"watch_{n}.png").convert("RGBA") for n in ("panel", "alarm")]
    size, gap = shots[0].width, 40
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, size - 1, size - 1), fill=255)
    pair = Image.new("RGBA", (size * 2 + gap, size), (0, 0, 0, 0))
    for index, shot in enumerate(shots):
        pair.paste(shot, (index * (size + gap), 0), mask)
    pair = pair.resize((WIDTH, round(pair.height * WIDTH / pair.width)), Image.LANCZOS)
    pair.save(target / "watch.webp", "WEBP", quality=QUALITY, method=6)
    return total + (target / "watch.webp").stat().st_size


if __name__ == "__main__":
    args = [a for a in sys.argv[1:] if a != "--convert"]
    phone_serial, watch_serial, app = args[:3]
    if "--convert" not in sys.argv:
        with socket.socket() as probe:
            if probe.connect_ex(("127.0.0.1", 8123)) == 0:
                sys.exit("Port 8123 is in use: stop the other server first")
    failed = []
    for lang in args[3:] or sorted(p.stem for p in (ROOT / "store/tools/help_demo").glob("*.json")):
        started = time.time()
        try:
            if "--convert" not in sys.argv:
                capture(Device(phone_serial), Device(watch_serial) if watch_serial != "-" else None, app, lang)
            print(f"{lang}: {convert(lang) // 1024} KB, {time.time() - started:.0f} s", flush=True)
        except Exception as e:  # go on with the other languages
            failed.append(lang)
            print(f"{lang}: FAILED {e}", flush=True)
    sys.exit(bool(failed))
