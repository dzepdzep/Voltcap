#!/usr/bin/env python3
"""Update 820: builds app/src/main/assets/bios/requirements.json - WHAT each RetroArch core asks for and HOW to recognise a file.

Facts only: file names, folders, sizes and checksums, as libretro publishes them. No BIOS content, no download links.
  - per-core requirements (path in the system folder, optional or not): github.com/libretro/libretro-core-info, <core>_libretro.info
  - names, sizes and checksums: github.com/libretro/libretro-database, dat/System.dat
Standalone emulators are by hand in data/BiosEmulators.kt (their own documentation is named there).

  python3 tools/bios/gen_requirements.py [--cache DIR]     fetches (or reuses DIR) and writes the asset
"""
import argparse, json, os, re, sys, urllib.request

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
SRC = os.path.join(ROOT, "app/src/main/java/com/shelf/launcher/data")
OUT = os.path.join(ROOT, "app/src/main/assets/bios/requirements.json")
INFO = "https://raw.githubusercontent.com/libretro/libretro-core-info/master/%s_libretro.info"
DAT = "https://raw.githubusercontent.com/libretro/libretro-database/master/dat/System.dat"

# The checksum list's sections -> Voltcap's consoles. A section that is not here is a console Voltcap has no core for.
SECTIONS = {
    "3DO Company, The - 3DO": ["3DO"], "Arcade": ["Arcade", "NeoGeo"], "Atari - 7800": ["Atari7800"], "Atari - Jaguar": ["Jaguar"],
    "Atari - Lynx": ["Lynx"], "Coleco - ColecoVision": ["ColecoVision"], "Commodore - Amiga": ["Amiga"], "Commodore - C128": ["C64"],
    "DOS": ["DOS"], "Mattel - Intellivision": ["Intellivision"], "Microsoft - MSX": ["MSX"], "Microsoft - Xbox": ["Xbox"],
    "NEC - PC Engine - TurboGrafx 16 - SuperGrafx": ["PCEngine", "PCEngineCD"], "Nintendo - Famicom Disk System": ["NES"],
    "Nintendo - Game Boy Advance": ["GBA"], "Nintendo - GameCube": ["GameCube"], "Nintendo - Gameboy Color": ["GBC", "GB"],
    "Nintendo - Gameboy": ["GB", "GBC"], "Nintendo - Nintendo 64DD": ["N64"], "Nintendo - Nintendo DS": ["NDS"],
    "Nintendo - Nintendo DSi": ["NDS"], "Nintendo - Nintendo Entertainment System": ["NES"], "Nintendo - Pokemon Mini": ["PokemonMini"],
    "Nintendo - Satellaview": ["SNES"], "Nintendo - SuFami Turbo": ["SNES"], "Nintendo - Super Game Boy": ["GB", "SNES"],
    "Nintendo - Super Nintendo Entertainment System": ["SNES"], "SNK - NeoGeo CD": ["NeoGeoCD"], "Sega - 32X": ["32X"],
    "Sega - Dreamcast": ["Dreamcast"], "Sega - Dreamcast-based Arcade": ["Naomi", "Atomiswave"], "Sega - Game Gear": ["GameGear"],
    "Sega - Master System - Mark III": ["MasterSystem"], "Sega - Mega CD - Sega CD": ["SegaCD"],
    "Sega - Mega Drive - Genesis": ["Genesis", "MegaDrive"], "Sega - Saturn": ["Saturn"], "Sony - PlayStation 2": ["PS2"],
    "Sony - PlayStation": ["PS1"],
}
# One file for one of the section's consoles only.
OWN = {"dc/awbios.zip": ["Atomiswave"], "aes.zip": ["NeoGeo"], "irrmaze.zip": ["NeoGeo"], "fbneo/neocdz.zip": ["NeoGeoCD"],
       "dc/naomi.zip": ["Naomi"], "dc/naomi2.zip": ["Naomi"], "dc/hod2bios.zip": ["Naomi"], "dc/f355dlx.zip": ["Naomi"],
       "dc/f355bios.zip": ["Naomi"], "dc/airlbios.zip": ["Naomi"], "kronos/stvbios.zip": ["Saturn"]}
FBNEO_ARCADE = {"bubsys", "cchip", "decocass", "isgsm", "midssio", "nmk004", "pgm", "skns", "ym2608", "namcoc69", "namcoc70", "namcoc75"}
# Asked for by a core but no console's BIOS: programs, databases, themes, palettes, SD card images.
NOT_BIOS = re.compile(r"(GameIndex\.yaml|codehandler\.bin|ppge_atlas\.zim|^scummvm/|\.(xml|dat|db|pal|dll|so|dylib|SHA|FNT)$|sd_card\.bin|"
                      r"^Machines/|^Databases/|^pcsx2/bios$|^soundfonts|\.sf2$|games\.xml|\.jar$|vsaturn)", re.I)
# No official checksum: they differ on every console (they hold its settings).
UNIQUE = {"dsi_firmware.bin": ["NDS"], "dsi_nand.bin": ["NDS"], "eos.rom": ["ColecoVision"]}


def cores():
    ids = set()
    for f in ("CoreRegistry.kt", "EmulatorCatalog.kt"):
        ids |= set(re.findall(r'LibretroCore\("([^"]+)"', open(os.path.join(SRC, f), encoding="utf-8").read()))
    return sorted(ids)


def fetch(url, path):
    if os.path.isfile(path):
        return open(path, encoding="utf-8").read()
    try:
        with urllib.request.urlopen(url, timeout=40) as r:
            text = r.read().decode("utf-8")
    except urllib.error.HTTPError as e:
        if e.code == 404:
            return None
        raise
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "w", encoding="utf-8").write(text)
    return text


def parse_dat(text):
    files, section = [], None
    for line in text.splitlines():
        m = re.match(r'\s*comment "([^"]+)"', line)
        if m:
            section = m[1]
            continue
        m = re.match(r'\s*rom \( name (?:"([^"]+)"|(\S+)) size (\d+)(.*)\)', line)
        if not m or section not in SECTIONS:
            continue
        name, rest = m[1] or m[2], m[4]
        md5, sha1 = re.search(r"\bmd5 (\w{32})", rest), re.search(r"\bsha1 (\w{40})", rest)
        if NOT_BIOS.search(name) or not md5:
            continue
        stem = os.path.splitext(name.split("/")[-1])[0]
        on = OWN.get(name) or (["Arcade"] if stem in FBNEO_ARCADE else SECTIONS[section])
        files.append({"n": name, "p": on, "s": int(m[3]), "m": md5[1].lower(), "h": sha1[1].lower() if sha1 else ""})
    return files


def parse_info(text, known):
    base = {f["n"].split("/")[-1].lower(): f for f in known}
    full = {f["n"].lower(): f for f in known}
    out = []
    n = int((re.search(r'firmware_count\s*=\s*"?(\d+)', text) or [0, 0])[1])
    for i in range(n):
        def v(k):
            m = re.search(r'^firmware%d_%s\s*=\s*"?([^"\n]*)"?' % (i, k), text, re.M)
            return m[1].strip() if m else ""
        path = v("path")
        if not path or NOT_BIOS.search(path):
            continue
        name = path.split("/")[-1].lower()
        f = full.get(path.lower()) or base.get(name)
        if f is None and name not in UNIQUE:
            print("  no checksum for", path, file=sys.stderr)
            continue
        d = re.sub(r"^\S+(?: \| \S+)? \((.*)\)$", r"\1", v("desc").rstrip(")") + ")") if "(" in v("desc") else v("desc")
        out.append({"f": path, "d": d.strip(), "o": 0 if v("opt") == "false" else 1, "p": f["p"] if f else UNIQUE[name]})
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--cache", default=os.path.join(ROOT, "build", "bios-cache"))
    a = ap.parse_args()
    files = parse_dat(fetch(DAT, os.path.join(a.cache, "System.dat")))
    req, missing = {}, []
    for c in cores():
        t = fetch(INFO % c, os.path.join(a.cache, "info", c + ".info"))
        if t is None:
            missing.append(c)
            continue
        r = parse_info(t, files)
        if r:
            req[c] = r
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    head = "libretro-core-info and libretro-database (System.dat): names, sizes and checksums only. Generated by tools/bios/gen_requirements.py"
    with open(OUT, "w", encoding="utf-8", newline="\n") as o:
        dump = lambda x: json.dumps(x, ensure_ascii=False, separators=(",", ":"))
        o.write('{"source":' + dump(head) + ',\n"cores":{\n' + ",\n".join(dump(k) + ":" + dump(v) for k, v in req.items()) +
                '},\n"files":[\n' + ",\n".join(dump(f) for f in files) + "]}\n")
    print("%d cores with files, %d known files, %d cores without an info file: %s" % (len(req), len(files), len(missing), " ".join(missing)))


if __name__ == "__main__":
    main()
