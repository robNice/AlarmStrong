"""Writes the privacy policy of the app as public Markdown files: PRIVACY.md (English, linked in the Play Console)
and docs/privacy/<language>.md. The texts of the app (res/raw*/privacy_policy.txt) are the source.

Usage: python store/tools/export_privacy.py [--check]     --check only reports files that are out of date
"""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "app/src/main/res"
NAMES = {"ar": "العربية", "da": "Dansk", "de": "Deutsch", "el": "Ελληνικά", "en": "English", "es": "Español",
         "fi": "Suomi", "fr": "Français", "is": "Íslenska", "it": "Italiano", "ja": "日本語", "ko": "한국어",
         "nb": "Norsk bokmål", "nl": "Nederlands", "pl": "Polski", "pt": "Português", "pt-BR": "Português (Brasil)",
         "ru": "Русский", "sv": "Svenska", "tr": "Türkçe", "uk": "Українська"}
# German headings in Markdown files are ASCII only (AGENTS.md)
ASCII = str.maketrans({"ä": "ae", "ö": "oe", "ü": "ue", "Ä": "Ae", "Ö": "Oe", "Ü": "Ue", "ß": "ss"})


def target(language):
    return ROOT / ("PRIVACY.md" if language == "en" else f"docs/privacy/{language}.md")


def link(source, language):
    if source == "en":
        return f"docs/privacy/{language}.md"
    return "../../PRIVACY.md" if language == "en" else f"{language}.md"


def render(language):
    raw = "raw" if language == "en" else "raw-" + language.replace("-", "-r")
    lines = (RES / raw / "privacy_policy.txt").read_text("utf-8").splitlines()
    if language == "de":
        lines = [line.translate(ASCII) if line.startswith("#") else line for line in lines]
    others = " | ".join(f"**{name}**" if code == language else f"[{name}]({link(language, code)})"
                        for code, name in NAMES.items())
    out = [lines[0], "", others]
    for before, line in zip(lines, lines[1:]):
        if not (before.startswith("- ") and line.startswith("- ")):
            out.append("")
        out.append(line)
    return "\n".join(out).rstrip() + "\n"


if __name__ == "__main__":
    in_app = {"en"} | {re.sub("^raw-", "", p.parent.name).replace("-r", "-") for p in RES.glob("raw-*/privacy_policy.txt")}
    if in_app != set(NAMES):
        sys.exit(f"Languages differ from the app: {sorted(in_app ^ set(NAMES))}")
    outdated = []
    for lang in NAMES:
        path, text = target(lang), render(lang)
        if path.is_file() and path.read_text("utf-8") == text:
            continue
        outdated.append(str(path.relative_to(ROOT)))
        if "--check" not in sys.argv:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(text, "utf-8", newline="\n")
    print(("Out of date: " if "--check" in sys.argv else "Written: ") + ", ".join(outdated) if outdated else "Privacy files up to date")
    sys.exit(bool(outdated) and "--check" in sys.argv)
