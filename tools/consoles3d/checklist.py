"""checklist.py: writes docs/claude/museum/consoles3d.md from the models themselves (each file's head says sizes, photographs and what is approximate), the packed files and looked.txt
(sets somebody compared with the photographs in the app's own renderer: "<set> <date> <what was seen>")."""
import ast, os, re, struct
H = os.path.dirname(os.path.abspath(__file__)); R = os.path.join(H, '..', '..'); A = os.path.join(R, 'app/src/main/assets/museum/consoles3d')
NAMES = {'thor': 'AYN Thor', 'flip2': 'Retroid Pocket Flip 2', 'portal': 'AYN Odin 2 Portal', 'rpc': 'Retroid Pocket Classic (6 buttons)', 'rpc4': 'Retroid Pocket Classic (4 buttons)', 'nova': 'Retroid Pocket Nova', 'kpa': 'KONKR Pocket Advance', 'android': 'AYN Odin 2', 'pc': 'IBM PC 5150',
         'ps3': 'PlayStation 3', 'psx': 'PlayStation', 'ps5': 'PlayStation 5', 'dreamcast': 'Dreamcast', 'ps2': 'PlayStation 2', 'ps2_slim': 'PlayStation 2 Slim', 'ps3_slim': 'PlayStation 3 Slim', 'ps4': 'PlayStation 4', 'xboxseries_s': 'Xbox Series S', 'xboxseries_x': 'Xbox Series X', 'xboxone': 'Xbox One',
         'xbox360': 'Xbox 360', 'xbox': 'Xbox', 'nes': 'Nintendo Entertainment System', 'famicom': 'Family Computer', 'snes': 'Super Nintendo / Super Famicom', 'snesna': 'Super Nintendo (America)', 'n64': 'Nintendo 64', 'n64dd': 'Nintendo 64DD', 'gamecube': 'GameCube', 'wii': 'Wii', 'wiiu': 'Wii U',
         'switch': 'Nintendo Switch', 'switch2': 'Nintendo Switch 2', 'gameboy': 'Game Boy', 'gbc': 'Game Boy Color', 'gba': 'Game Boy Advance', 'gba_sp': 'Game Boy Advance SP', 'nds': 'Nintendo DS Lite', '3ds': 'Nintendo 3DS', 'virtualboy': 'Virtual Boy', 'pokemini': 'Pokémon mini', 'genesis': 'Genesis / Mega Drive',
         'sega32x': 'Sega 32X', 'segacd': 'Sega CD / Mega-CD', 'saturn': 'Saturn', 'gamegear': 'Game Gear', 'mastersystem': 'Master System', 'atari2600': 'Atari 2600', 'atari5200': 'Atari 5200', 'atari7800': 'Atari 7800', 'jaguar': 'Atari Jaguar', 'lynx': 'Atari Lynx', 'pcengine': 'PC Engine',
         'pcenginecd': 'PC Engine Duo', 'tg16': 'TurboGrafx-16', 'neogeo': 'Neo Geo AES', 'neogeocd': 'Neo Geo CD', 'ngp': 'Neo Geo Pocket', 'ngpc': 'Neo Geo Pocket Color', 'wonderswan': 'WonderSwan', 'wonderswancolor': 'WonderSwan Color', 'colecovision': 'ColecoVision', 'intellivision': 'Intellivision', '3do': '3DO Interactive Multiplayer',
         'psp': 'PSP', 'psvita': 'PlayStation Vita', 'vectrex': 'Vectrex', 'c64': 'Commodore 64', 'amiga': 'Amiga 500', 'msx': 'MSX (Sony HB-75P)', 'arcade': 'Arcade (Sega New Astro City)', 'atomiswave': 'Sammy Atomiswave', 'naomi': 'Sega NAOMI'}


def counts(k):
    """(triangles near, far) out of the packed file."""
    p = os.path.join(A, k + '.vcm')
    if not os.path.exists(p): return None
    b = open(p, 'rb').read(); magic, size, n = struct.unpack_from('<4sHH', b); return magic, size, n, len(b)


def main():
    looked = {}
    for l in open(os.path.join(H, 'looked.txt')):
        if l.strip() and l[0] != '#': a = l.split(None, 2); looked[a[0]] = (a[1], a[2].strip())
    users = {}; src = open(os.path.join(R, 'app/src/main/java/com/shelf/launcher/museum/ConsoleModels.kt')).read()
    for a, b in re.findall(r'"(\w+)" to "(\w+)"', src.split('private val of = mapOf(')[1].split('\n    )')[0]): users.setdefault(b, []).append(a)
    rows = []; notes = []; ok = 0; seen = set()
    for l in open(os.path.join(H, 'all_sets.txt')):
        if not l.strip(): continue
        k = l.split()[0]; pieces = [p for p in l.split('|')[0].split()[1:]]; mods = list(dict.fromkeys(p.split(':')[0] for p in pieces)); txt = open(os.path.join(H, 'models', mods[0] + '.py')).read(); doc = ' '.join((ast.get_docstring(ast.parse(txt)) or '').split())
        c = counts(k); mb = sum(os.path.getsize(os.path.join(A, f)) for f in os.listdir(A) if f == k + '.vcm' or f.startswith(k + '_') and f.count('_') == k.count('_') + 1 or False) / 1e6; lk = looked.get(k); ok += bool(c and lk)
        marks = sorted(set(re.findall(r"art\('(\w+)'", txt))); u = ', '.join(users.get(k, [])) or {'thor': 'the museum\'s middle', 'flip2': 'the museum\'s middle', 'portal': 'the museum\'s middle', 'rpc': 'the museum\'s middle', 'rpc4': 'the museum\'s middle', 'nova': 'the museum\'s middle', 'kpa': 'the museum\'s middle'}.get(k, 'built, not shown yet')
        rows.append(f"| {NAMES.get(k, k)} | `{mods[0]}.py` | {u} | {'yes' if c else '**no**'}{f' ({mb:.1f} MB)' if c else ''} | {lk[0] if lk else '**not yet**'} |")
        notes.append(f"### {NAMES.get(k, k)}\n{doc}\n\n" + (f"Real marks used: {', '.join('`' + m + '`' for m in marks)}. " if marks else '') + (f"Seen in the app's renderer ({lk[0]}): {lk[1]}" if lk else 'Not yet compared in the app\'s renderer.') + '\n')
    out = open(os.path.join(H, 'checklist_head.md')).read().replace('{N}', str(len(rows))).replace('{OK}', str(ok)) + '\n| System | Model | Used for | In the app | Compared in the app |\n|---|---|---|---|---|\n' + '\n'.join(rows) + '\n\n## Each model: sizes, photographs, what is approximate\n\n' + '\n'.join(notes)
    open(os.path.join(R, 'docs/claude/museum/consoles3d.md'), 'w').write(out); print(len(rows), 'systems,', ok, 'done')


main()
