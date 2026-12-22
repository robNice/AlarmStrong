"""Compares the translations with the English originals. Usage (project root):
python store/tools/check_translations.py [language ...]      languages as in assets/help, e.g. fr pt-BR

Checks per language: string keys and placeholders of app and watch, structure of the help and the
privacy policy, names for the help screenshots, encoding, and short labels that got long.
"""
import json
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

sys.stdout.reconfigure(encoding="utf-8")
ROOT = Path(__file__).resolve().parents[2]
APP, WEAR = ROOT / "app/src/main", ROOT / "wear/src/main"
HELP, DEMO = APP / "assets/help", ROOT / "store/tools/help_demo"
# Segments of the mode toggle and buttons on the round watch have little room
SHORT = {"app": {"mode_home": 12, "mode_away": 12, "mode_night": 12, "mode_vacation": 12, "mode_custom_short": 10},
         "wear": {"action_disarm": 16, "mode_custom": 16, "open_sensors_arm_anyway": 20}}


def strings(path):
    return {e.get("name"): "".join(e.itertext()) for e in ET.parse(path).getroot().iter("string")
            if e.get("translatable") != "false"}


def placeholders(text):
    return sorted(re.findall(r"%\d+\$[sd]|%[sd]", text))


def outline(text):
    kinds = []
    for line in text.splitlines():
        if line.strip():
            picture = re.match(r"!\[.*]\((.+)\)$", line)
            kinds.append(picture.group(1) if picture else (re.match(r"(#+|-|\[toc])(?= )", line) or [""])[0])
    return kinds


def check(language):
    folder = "-" + language.replace("-", "-r")
    problems = []
    texts = {}
    for module, res in (("app", APP / "res"), ("wear", WEAR / "res")):
        path = res / f"values{folder}/strings.xml"
        if not path.exists():
            problems.append(f"missing {path.relative_to(ROOT)}")
            continue
        original, translated = strings(res / "values/strings.xml"), strings(path)
        texts[module] = translated
        problems += [f"{module}: missing {k}" for k in original if k not in translated]
        problems += [f"{module}: unknown {k}" for k in translated if k not in original]
        for key in original.keys() & translated.keys():
            if placeholders(original[key]) != placeholders(translated[key]):
                problems.append(f"{module}: placeholders of {key}")
            if original[key].count("\\n") != translated[key].count("\\n"):
                problems.append(f"{module}: line breaks of {key}")
            if re.search(r"(?<!\\)['\"]", translated[key]):
                problems.append(f"{module}: unescaped quote in {key}")
            limit = SHORT[module].get(key)
            if limit and len(translated[key].replace("\\u00AD", "")) > limit:
                problems.append(f"{module}: {key} is longer than {limit}: {translated[key]}")
    for name, original, path in (
        ("help", HELP / "en/help.md", HELP / language / "help.md"),
        ("privacy", APP / "res/raw/privacy_policy.txt", APP / f"res/raw{folder}/privacy_policy.txt"),
    ):
        if not path.exists():
            problems.append(f"missing {path.relative_to(ROOT)}")
        elif outline(original.read_text("utf-8")) != outline(path.read_text("utf-8")):
            problems.append(f"{name}: structure differs from English")
    demo = DEMO / f"{language}.json"  # only for languages with their own screenshots
    if demo.exists() and json.loads(demo.read_text("utf-8")).keys() != json.loads((DEMO / "en.json").read_text("utf-8")).keys():
        problems.append("demo names: keys differ")
    for path in (APP / f"res/values{folder}/strings.xml", WEAR / f"res/values{folder}/strings.xml",
                 APP / f"res/raw{folder}/privacy_policy.txt", HELP / language / "help.md", demo):
        if path.exists() and path.read_bytes().startswith(b"\xef\xbb\xbf"):
            problems.append(f"BOM in {path.relative_to(ROOT)}")
    # Labels the help quotes have to be the ones of the app
    help_path = HELP / language / "help.md"
    if help_path.exists() and "app" in texts:
        text = help_path.read_text("utf-8")
        for key in ("connection_test", "settings_tab_display", "settings_tab_behavior", "action_save", "action_disarm",
                    "detail_history", "open_sensors_arm_anyway", "behavior_loud", "behavior_full_screen",
                    "share_export_button", "share_import_confirm", "privacy_policy"):
            label = texts["app"].get(key, "").replace("\\'", "'")
            if label not in text:
                problems.append(f"help does not quote {key}: {label}")
        if "wear" in texts and texts["wear"].get("route_phone", "").replace("\\'", "'") not in text:
            problems.append("help does not quote route_phone of the watch")
    return problems


if __name__ == "__main__":
    failed = False
    for lang in sys.argv[1:] or sorted(p.name for p in HELP.iterdir() if p.name != "en"):
        found = check(lang)
        failed |= bool(found)
        print(lang, "ok" if not found else "\n  " + "\n  ".join(found))
    sys.exit(failed)
