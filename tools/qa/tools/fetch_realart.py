#!/usr/bin/env python3
"""791: fetch the REAL RETAIL ARTWORK the Status Bar 2.0 gallery renders with (StatusGallery791RoboTest).

Box art and in-game snaps of 12 well-known games from the libretro-thumbnails project (the community thumbnail set RetroArch
uses) into app/build/realart/ - build output only: never committed, never bundled in the app (QA rule R25: no third-party
pictures in the repository without rights). Usage: python3 tools/qa/tools/fetch_realart.py [out_dir]
"""
import os, sys, urllib.parse, urllib.request

BASE = "https://raw.githubusercontent.com/libretro-thumbnails/{repo}/master/{kind}/{name}.png"
SNES, GBA, PS1 = "Nintendo_-_Super_Nintendo_Entertainment_System", "Nintendo_-_Game_Boy_Advance", "Sony_-_PlayStation"
GAMES = [  # (stem used by the test, libretro repo, libretro name)
    ("Chrono_Trigger", SNES, "Chrono Trigger (USA)"),
    ("Super_Metroid", SNES, "Super Metroid (Japan, USA) (En,Ja)"),
    ("Super_Mario_World", SNES, "Super Mario World (USA)"),
    ("Metroid_Fusion", GBA, "Metroid Fusion (USA)"),
    ("Golden_Sun", GBA, "Golden Sun (USA, Europe)"),
    ("Advance_Wars", GBA, "Advance Wars (USA)"),
    ("Legend_of_Zelda_The_-_The_Minish_Cap", GBA, "Legend of Zelda, The - The Minish Cap (USA)"),
    ("Castlevania_-_Symphony_of_the_Night", PS1, "Castlevania - Symphony of the Night (USA)"),
    ("Final_Fantasy_VII", PS1, "Final Fantasy VII (USA)"),
    ("Metal_Gear_Solid", PS1, "Metal Gear Solid (USA)"),
    ("Super_Mario_64", "Nintendo_-_Nintendo_64", "Super Mario 64 (USA)"),
    ("Sonic_The_Hedgehog_2", "Sega_-_Mega_Drive_-_Genesis", "Sonic The Hedgehog 2 (World)"),
]


def fetch(repo, kind, name, depth=0):
    data = urllib.request.urlopen(BASE.format(repo=repo, kind=kind, name=urllib.parse.quote(name)), timeout=40).read()
    # libretro-thumbnails keeps some names as git symlinks: the file is then the target's name
    if len(data) < 200 and data.endswith(b".png") and depth < 2:
        return fetch(repo, kind, data.decode().rsplit(".png", 1)[0], depth + 1)
    return data


def main():
    out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(__file__), "..", "..", "..", "app", "build", "realart")
    os.makedirs(out, exist_ok=True)
    bad = 0
    for stem, repo, name in GAMES:
        for kind, prefix in (("Named_Boxarts", "box"), ("Named_Snaps", "sna")):
            try:
                data = fetch(repo, kind, name)
                if not data.startswith(b"\x89PNG"):
                    raise ValueError("not a PNG")
                open(os.path.join(out, f"{prefix}_{stem}.png"), "wb").write(data)
            except Exception as e:  # noqa: BLE001 - report every miss, keep going
                bad += 1
                print(f"FAIL {stem} {kind}: {e}")
    print(f"{'PASS' if bad == 0 else 'FAIL'}: {len(GAMES) * 2 - bad}/{len(GAMES) * 2} pictures in {os.path.abspath(out)}")
    return 0 if bad == 0 else 1


if __name__ == "__main__":
    sys.exit(main())
