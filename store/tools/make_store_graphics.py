"""Builds the store graphics in store/playstore/<language>/ from listing.json and the raw help screenshots.

    phone_1.png ... phone_6.png   1080 x 1920, caption from "captions" above the screenshot in a phone frame
    feature_graphic.png           1024 x 500, icon, wordmark, "feature_tagline" and a tilted phone

The raw screenshots come from store/help_raw/<language>/ (store/tools/capture_help.py); English if a language has
none. The bars of the emulator are replaced by a plain status bar and a gesture handle.
The pages are rendered with headless Chrome or Edge; set CHROME to the browser executable if it is not found.

Usage: python store/tools/make_store_graphics.py [language ...]
"""
import html
import json
import os
import shutil
import subprocess
import sys
import tempfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
STORE, RAW = ROOT / "store/playstore", ROOT / "store/help_raw"
WORDMARK = ROOT / "app/src/main/res/drawable-nodpi"
SHOTS = ["main", "detail", "alarm", "code", "open_sensors", "settings_behavior"]
STATUS_BAR, NAVIGATION_BAR = 78, 2256  # end and start of the bars in the 1080 x 2400 screenshots

STYLE = """
  html, body { margin: 0; width: 100vw; height: 100vh; overflow: hidden; }
  body { position: relative; font-family: "Segoe UI", Arial, sans-serif; color: #fff;
    background: radial-gradient(ellipse at 50% 0%, rgba(0,230,210,0.28), rgba(0,230,210,0) 60%),
                linear-gradient(165deg, #1D4A61 0%, #123044 45%, #070F17 100%); }
  .phone { position: absolute; background: #05080c; box-shadow: 0 40px 80px rgba(0,0,0,0.55), inset 0 0 0 3px #3a5566; }
  .phone img { display: block; width: 100%; }
  :lang(ja) { word-break: auto-phrase; }
  :lang(ko) { word-break: keep-all; }
"""
PHONE_PAGE = """<!doctype html><html lang="{lang}"><head><meta charset="utf-8"><style>{style}
  .caption {{ position: absolute; left: 70px; right: 70px; top: 60px; height: 330px; display: flex;
    align-items: center; justify-content: center; text-align: center; font-size: 72px; font-weight: 700;
    line-height: 1.18; text-wrap: balance; }}
  .phone {{ left: 210px; top: 430px; width: 632px; padding: 14px; border-radius: 66px; }}
  .phone img {{ border-radius: 52px; }}
</style></head><body><div class="caption"><div dir="auto">{caption}</div></div>
<div class="phone"><img src="{shot}"></div></body></html>"""
FEATURE_PAGE = """<!doctype html><html lang="{lang}"><head><meta charset="utf-8"><style>{style}
  .icon {{ position: absolute; left: 64px; top: 62px; width: 136px; height: 136px; border-radius: 32px;
    box-shadow: 0 0 0 2px rgba(0,230,210,0.45), 0 14px 30px rgba(0,0,0,0.4); }}
  .word {{ position: absolute; left: 64px; top: 236px; width: 540px; height: 92px; }}
  .tagline {{ position: absolute; left: 64px; top: 350px; width: 560px; font-size: 30px; font-weight: 600;
    line-height: 1.25; color: #D5E6EC; text-align: left; text-wrap: balance; }}
  .phone {{ left: 712px; top: 34px; width: 280px; padding: 8px; border-radius: 34px; transform: rotate(8deg);
    transform-origin: top left; }}
  .phone img {{ border-radius: 27px; }}
</style></head><body><img class="icon" src="{icon}"><img class="word" src="{word}">
<div class="tagline" dir="auto">{tagline}</div><div class="phone"><img src="{shot}"></div></body></html>"""


def find_browser():
    for candidate in (os.environ.get("CHROME", ""), r"C:\Program Files\Google\Chrome\Application\chrome.exe",
                      r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe",
                      shutil.which("google-chrome") or "", shutil.which("chromium") or ""):
        if candidate and Path(candidate).is_file():
            return candidate
    sys.exit("No Chrome or Edge found; set CHROME to the browser executable")


def clean(source, target):
    """Plain bars in the color of the screen instead of the clock, notifications and buttons of the emulator."""
    image = Image.open(source).convert("RGB")
    draw = ImageDraw.Draw(image)
    top, bottom = image.getpixel((4, STATUS_BAR)), image.getpixel((4, NAVIGATION_BAR - 8))
    draw.rectangle((0, 0, image.width, STATUS_BAR), fill=top)
    draw.rectangle((0, NAVIGATION_BAR - 4, image.width, image.height), fill=bottom)
    ink = (40, 40, 45) if sum(bottom) > 380 else (255, 255, 255)
    draw.rounded_rectangle((400, 2352, 680, 2362), 5, fill=ink)
    image.save(target)


def wordmark(target):
    """The two parts of the wordmark, white and in the turquoise of the logo."""
    parts = [Image.open(WORDMARK / f"wordmark_{n}.png").getchannel("A") for n in ("alarm", "strong")]
    image = Image.new("RGBA", parts[0].size, (0, 0, 0, 0))
    for mask, color in zip(parts, ((255, 255, 255, 255), (0, 230, 210, 255))):
        image.paste(Image.new("RGBA", image.size, color), (0, 0), mask)
    image.save(target)


def render(browser, page, size, target):
    with tempfile.TemporaryDirectory(ignore_cleanup_errors=True) as folder:
        work = Path(folder)
        (work / "page.html").write_text(page, "utf-8")
        subprocess.run([browser, "--headless=new", "--disable-gpu", "--hide-scrollbars", "--force-device-scale-factor=1",
                        f"--user-data-dir={work / 'profile'}", f"--window-size={size[0]},{size[1]}",
                        f"--screenshot={work / 'shot.png'}", "--virtual-time-budget=3000", (work / "page.html").as_uri()],
                       check=True, timeout=60, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        image = Image.open(work / "shot.png").convert("RGB")
        if image.size != size:
            raise RuntimeError(f"{target}: rendered {image.size}, expected {size}")
        image.save(target, optimize=True)


def pages(language, work):
    folder = STORE / language
    listing = json.loads((folder / "listing.json").read_text("utf-8"))
    raw = next(p for p in (RAW / language, RAW / language.split("-")[0], RAW / "en") if p.is_dir())
    common = {"lang": language, "style": STYLE}

    def text(value):
        return html.escape(value).replace("Home Assistant", "Home&nbsp;Assistant")
    if len(listing["captions"]) != len(SHOTS):
        sys.exit(f"{language}: {len(SHOTS)} captions expected")
    for number, (name, caption) in enumerate(zip(SHOTS, listing["captions"]), start=1):
        shot = work / f"{language}_{name}.png"
        clean(raw / f"{name}.png", shot)
        yield PHONE_PAGE.format(caption=text(caption), shot=shot.as_uri(), **common), (1080, 1920), folder / f"phone_{number}.png"
    yield (FEATURE_PAGE.format(tagline=text(listing["feature_tagline"]), icon=(STORE / "en-US/icon_512.png").as_uri(),
                               word=(work / "word.png").as_uri(), shot=(work / f"{language}_main.png").as_uri(), **common),
           (1024, 500), folder / "feature_graphic.png")


if __name__ == "__main__":
    chrome = find_browser()
    with tempfile.TemporaryDirectory() as tmp, ThreadPoolExecutor(4) as pool:
        wordmark(Path(tmp) / "word.png")
        jobs = [page for lang in sys.argv[1:] or sorted(p.parent.name for p in STORE.glob("*/listing.json"))
                for page in pages(lang, Path(tmp))]
        list(pool.map(lambda job: render(chrome, *job), jobs))
        print(f"{len(jobs)} graphics written")
