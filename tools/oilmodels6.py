"""Modele rafinerii, wiezy separacyjnej i platformy wiertniczej w stylu Mekanism (Digital Miner).
Tekstury: oryginalne piksele z Mekanism (licencja MIT) - wyciete regiony digital_miner / chemical_tank /
isotopic_centrifuge / elements2 rozkladane 9-slice z kafelkowaniem 1:1 (bez skalowania), porty i monitory
jako gotowe moduly Mekanism (ports, ports_led, ports_large, digital_miner_elements1, ekrany)."""
import os
PROJECT = os.path.dirname(os.path.dirname(os.path.abspath(__file__))) + '/'
MEKJAR = os.environ.get('MEKJAR', 'mekjar') + '/'  # unpacked Mekanism jar

import json, sys, glob, os
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import mekbuild2 as mb
import mekgen
from mekbuild2 import Box, T, PROF, FIT, RAW

RES = os.path.join(PROJECT, 'src/main/resources/assets/mekanism_rocketry/')
M = RES + 'models/block/'
JAVA = os.path.join(PROJECT, 'src/main/java/pl/sternik/mekrocketry/')
P = 'mekanism_rocketry:block/oil2/'
MEK = 'mekanism:block/models/'
mb.clear_generated()

# ekran wylaczony (ten sam uklad uv co ekrany Digital Minera: 256x256, region 12x8 jednostek)
_e1 = Image.open(mekgen.MEKTEX + 'digital_miner_elements1.png').convert('RGBA')
_off = Image.new('RGBA', (256, 256), (0, 0, 0, 255))
_off.paste(_e1.crop((1, 1, 13, 9)).resize((192, 128), Image.NEAREST), (0, 0))
_off.save(RES + 'textures/block/oil2/screen_off.png')
SCREEN_OFF = P + 'screen_off'
SWAP = {SCREEN_OFF: P + 'screen_refinery'}


def MKF(p):
    return FIT('mk', p=p)


def write_model(name, elements, display=None, swap=None):
    refs = {}
    els_ = json.loads(json.dumps(elements))
    for e in els_:
        for fc in e['faces'].values():
            ref = fc['texture']
            if swap and ref in swap:
                ref = swap[ref]
            if ref not in refs:
                refs[ref] = 't%d' % len(refs)
            fc['texture'] = '#' + refs[ref]
    tex = {v: k for k, v in refs.items()}
    tex['particle'] = MEK + 'digital_miner'
    d = {'parent': 'block/block', 'render_type': 'minecraft:cutout', 'textures': tex, 'elements': els_}
    if display:
        d['display'] = display
    json.dump(d, open(M + name + '.json', 'w'))


def els(B, planes=((), (), ())):
    out = []
    for b in B:
        out += mb.pieces(b, {}, planes)
    return out


# ---------------- moduly Mekanism ----------------
LED = {'energy': (8, 8, 16, 16), 'gas': (0, 0, 8, 8), 'fluid': (8, 0, 16, 8)}


def port(B, face, plane, ch, cy, kind):
    """port Mekanism na scianie `face` lezacej w plaszczyznie `plane`; ch = srodek w poziomie, cy = srodek w pionie.
    energia = zielony, gaz = zloty, plyn = pomaranczowy (jak w Mekanism), przedmioty = duzy port (jak Logistical Sorter)."""
    big = kind == 'item'
    s = 5 if big else 4
    tex, led = (MEK + 'ports_large', MEK + 'ports_large_led') if big else (MEK + 'ports', MEK + 'ports_led')
    uvf = (0, 0, 5, 5) if big else (0, 0, 8, 8)
    uvs = (0, 0, 5, 0.5) if big else (0, 0, 8, 1)
    uvl = (0, 0, 5, 5) if big else LED[kind]
    if face in ('east', 'west'):
        d = 1 if face == 'east' else -1
        f = [min(plane, plane + d), cy - s, ch - s]; t = [max(plane, plane + d), cy + s, ch + s]
        lf = [plane + d, cy - s, ch - s]; lt = [plane + d, cy + s, ch + s]
    else:
        d = 1 if face == 'south' else -1
        f = [ch - s, cy - s, min(plane, plane + d)]; t = [ch + s, cy + s, max(plane, plane + d)]
        lf = [ch - s, cy - s, plane + d]; lt = [ch + s, cy + s, plane + d]
    faces = {k: RAW(tex, uvs) for k in ('north', 'south', 'east', 'west', 'up', 'down')}
    faces[face] = RAW(tex, uvf)
    B.append(Box(f, t, faces))
    B.append(Box(lf, lt, {face: RAW(led, uvl)}, light=True))


def monitor(B, xc, y0, zf):
    """monitor Digital Minera (14x10x2) na scianie polnocnej w z = zf; ekran wlacza sie gdy maszyna pracuje"""
    e1 = MEK + 'digital_miner_elements1'
    B.append(Box([xc - 7, y0, zf - 2], [xc + 7, y0 + 10, zf], {'north': RAW(e1, (0, 0, 7, 5)), 'east': RAW(e1, (7, 0, 8, 5)), 'south': RAW(e1, (8, 0, 15, 5)),
                                                             'west': RAW(e1, (8, 0, 7, 5)), 'up': RAW(e1, (0, 5, 7, 6)), 'down': RAW(e1, (0, 6, 7, 5))}))
    B.append(Box([xc - 6, y0 + 1, zf - 2.02], [xc + 6, y0 + 9, zf - 2.02], {'north': RAW(SCREEN_OFF, (0, 0, 12, 8))}, light=True))


def beam(B, x0, z0, y0, y1, along='x', feet=True):
    """slup Digital Minera 8x4 (along = dluzszy bok) ze stopa"""
    e2 = MEK + 'digital_miner_elements2'
    if along == 'x':
        f, t = [x0, y0, z0], [x0 + 8, y1, z0 + 4]
        faces = {'north': MKF('beam_side'), 'south': MKF('beam_side'), 'east': MKF('beam_edge'), 'west': MKF('beam_edge'), 'up': RAW(e2, (0, 0, 4, 2))}
    else:
        f, t = [x0, y0, z0], [x0 + 4, y1, z0 + 8]
        faces = {'east': MKF('beam_side'), 'west': MKF('beam_side'), 'north': MKF('beam_edge'), 'south': MKF('beam_edge'), 'up': RAW(e2, (0, 0, 4, 2))}
    B.append(Box(f, t, faces))
    if feet:
        cx, cz = (f[0] + t[0]) / 2, (f[2] + t[2]) / 2
        if along == 'x':
            ff, ft = [cx - 5, 0, cz - 3.5], [cx + 5, 2, cz + 3.5]
            B.append(Box(ff, ft, {'north': RAW(e2, (4, 0, 9, 1)), 'south': RAW(e2, (4, 0, 9, 1)), 'east': RAW(e2, (9, 0, 12.5, 1)), 'west': RAW(e2, (9, 0, 12.5, 1)),
                                  'up': RAW(e2, (11, 9, 16, 12.5)), 'down': RAW(e2, (11, 12.5, 16, 16))}))
        else:
            ff, ft = [cx - 3.5, 0, cz - 5], [cx + 3.5, 2, cz + 5]
            B.append(Box(ff, ft, {'east': RAW(e2, (4, 0, 9, 1)), 'west': RAW(e2, (4, 0, 9, 1)), 'north': RAW(e2, (9, 0, 12.5, 1)), 'south': RAW(e2, (9, 0, 12.5, 1)),
                                  'up': RAW(e2, (11, 9, 16, 12.5)), 'down': RAW(e2, (11, 12.5, 16, 16))}))


def rod(B, f, t, axis):
    """cienki pret/porecz z tekstury slupa Minera"""
    if axis == 'y':
        B.append(Box(f, t, {'side': MKF('beam_edge'), 'ends': MKF('beam_top')}))
    elif axis == 'x':
        B.append(Box(f, t, {'north': MKF('beam_edge_h'), 'south': MKF('beam_edge_h'), 'up': MKF('beam_edge_h'), 'down': MKF('beam_edge_h'), 'east': MKF('beam_top'), 'west': MKF('beam_top')}))
    else:
        B.append(Box(f, t, {'east': MKF('beam_edge_h'), 'west': MKF('beam_edge_h'), 'up': MKF('beam_edge'), 'down': MKF('beam_edge'), 'north': MKF('beam_top'), 'south': MKF('beam_top')}))


def plinth(B, f, t):
    B.append(Box(f, t, {'side': MKF('miner_band'), 'up': MKF('miner_plate'), 'down': MKF('miner_under')}))


def housing(B, f, t, front='north', top='miner_vent'):
    faces = {k: MKF('miner_side') for k in ('north', 'south', 'east', 'west')}
    faces[front] = MKF('miner_front')
    faces['up'] = MKF(top); faces['down'] = MKF('miner_under')
    B.append(Box(f, t, faces))


def slab(B, f, t):
    """warstwa jak rdzen Digital Minera (plyty ze srubami)"""
    B.append(Box(f, t, {'side': MKF('miner_slab'), 'up': MKF('miner_under'), 'down': MKF('miner_under')}))


def tank(B, x0, x1, z0, z1, y0, y1, segs=1):
    """zbiornik w stylu Chemical Tank: jasne panele z pasem, ciemne narozniki, pokrywa z zaworem"""
    hs = (y1 - y0) / segs
    for i in range(segs):
        a = y0 + i * hs; b = a + hs - (3 if i < segs - 1 else 0)
        B.append(Box([x0 + 1, a, z0 + 1], [x1 - 1, b, z1 - 1], {'side': MKF('tank_body'), 'down': MKF('tank_dark'), 'up': MKF('tank_top') if i == segs - 1 else MKF('tank_dark')}))
        if i < segs - 1:
            slab(B, [x0 + 0.5, b, z0 + 0.5], [x1 - 0.5, b + 3, z1 - 0.5])
    for (cx, cz) in ((x0, z0), (x1 - 3, z0), (x0, z1 - 3), (x1 - 3, z1 - 3)):
        B.append(Box([cx, y0, cz], [cx + 3, y1 + 1, cz + 3], {'side': MKF('tank_dark'), 'ends': MKF('tank_dark')}))


def lamp(B, f, t):
    B.append(Box(f, t, {'*': FIT('lamp')}, light=True))


# ---------------- podzial na komorki 3x3x3 dla BER ----------------
def emit_multiblock(R, prefix, AX, AY, AZ, parts_class, shapes_class, label):
    planes = ([a * 16 - 16 for a in AX] + [a * 16 + 32 for a in AX], [a * 16 - 16 for a in AY] + [a * 16 + 32 for a in AY], [a * 16 - 16 for a in AZ] + [a * 16 + 32 for a in AZ])
    cells = {}
    for e in els(R, planes):
        c = [(e['from'][i] + e['to'][i]) / 2 for i in range(3)]

        def pick(A, i):
            ok = [a for a in A if a * 16 - 16 - 1e-6 <= e['from'][i] and e['to'][i] <= a * 16 + 32 + 1e-6]
            return min(ok or A, key=lambda a: abs(c[i] - (a * 16 + 8)))
        ax = pick(AX, 0); ay = pick(AY, 1); az = pick(AZ, 2)
        le = mb.offset(e, [ax * 16, ay * 16, az * 16])
        if not all(-16 - 1e-6 <= v <= 32 + 1e-6 for v in le['from'] + le['to']):
            raise SystemExit('poza komorka %s' % e)
        cells.setdefault((ax, ay, az), []).append(le)
    for f in glob.glob(M + prefix + '_part_*.json'):
        os.remove(f)
    parts = []
    for i, (cell, ce) in enumerate(sorted(cells.items())):
        name = '%s_part_%d' % (prefix, i)
        write_model(name, ce)
        has = any(fc['texture'] in SWAP for e in ce for fc in e['faces'].values())
        if has:
            write_model(name + '_active', ce, swap=SWAP)
        parts.append((name, cell, has))
    if parts_class == 'RefineryParts':
        src = 'package pl.sternik.mekrocketry.client;\n\nimport java.util.List;\n\n/** wygenerowane przez rocketry/oilmodels6.py - czesci modelu: %s */\npublic final class RefineryParts {\n\n    public record Part(String name, int x, int y, int z, boolean hasActive) {\n    }\n\n    public static final List<Part> PARTS = List.of(\n' % label
        tail = '\n    );\n\n    private RefineryParts() {\n    }\n}\n'
    else:
        src = 'package pl.sternik.mekrocketry.client;\n\nimport java.util.List;\nimport pl.sternik.mekrocketry.client.RefineryParts.Part;\n\n/** wygenerowane przez rocketry/oilmodels6.py - czesci modelu: %s */\npublic final class %s {\n\n    public static final List<Part> PARTS = List.of(\n' % (label, parts_class)
        tail = '\n    );\n\n    private %s() {\n    }\n}\n' % parts_class
    src += ',\n'.join('        new Part("%s", %d, %d, %d, %s)' % (n, c[0], c[1], c[2], 'true' if a else 'false') for n, c, a in parts)
    open(JAVA + 'client/%s.java' % parts_class, 'w').write(src + tail)
    boxes = [b for b in R if not b.rot and min(b.t[i] - b.f[i] for i in range(3)) >= 2]
    p = JAVA + 'common/oil/%s.java' % shapes_class
    src = open(p).read()
    a = src.index('    private static final double[][] BOXES = {'); bpos = src.index('    };', a)
    src = src[:a] + '    private static final double[][] BOXES = {\n' + ',\n'.join('        {' + ', '.join('%g' % v for v in bb.f + bb.t) + '}' for bb in boxes) + '\n' + src[bpos:]
    open(p, 'w').write(src)
    print(label, 'parts', len(parts), 'elements', sum(len(v) for v in cells.values()))


# ======================================================================
#  RAFINERIA 5x3x3   x: -32..48 (x+ = lewo), z: 0..48 (z+ = tyl)
# ======================================================================
R = []
plinth(R, [-31, 2, 1], [47, 10, 47])
# dwa zbiorniki w stylu Chemical Tank
tank(R, 17, 47, 16, 46, 10, 44)
tank(R, -31, -1, 16, 46, 10, 44)
for (x0, x1) in ((17, 47), (-31, -1)):
    R.append(Box([x0 + 4, 44.5, 20], [x1 - 4, 46, 42], {'side': MKF('miner_slab'), 'up': MKF('cent_cap')}))
# nagrzewnica miedzy zbiornikami
housing(R, [-1, 10, 17], [17, 38, 45])
for y in (18, 30):
    slab(R, [-1.5, y, 22], [17.5, y + 5, 40])
# konsola z trzema monitorami jak w Digital Minerze
housing(R, [-14, 10, 3], [30, 18, 13])
for xc in (-6, 8, 22):
    rod(R, [xc - 1, 18, 8], [xc + 1, 21, 10], 'y')
    monitor(R, xc, 21, 9)
# szafa sterownicza (prawy przedni rog)
housing(R, [-30, 10, 2], [-16, 34, 14])
lamp(R, [-24, 34, 7], [-22, 36, 9])
# porty (poziom gruntu): energia z tylu, gaz + przedmioty z lewej, plyn + gaz (mieszanka) z prawej
port(R, 'south', 47, 8, 8, 'energy')
port(R, 'east', 47, 24, 8, 'gas')
port(R, 'east', 47, 8, 8, 'item')
port(R, 'west', -31, 24, 8, 'fluid')
port(R, 'west', -31, 40, 8, 'gas')
SWAP[SCREEN_OFF] = P + 'screen_refinery'
emit_multiblock(R, 'oil_refinery', [-2, 1, 2], [1, 2], [-1, 1, 2], 'RefineryParts', 'RefineryShapes', 'rafineria 5x3x3')

# ======================================================================
#  WIEZA SEPARACYJNA 4x4x10   x: -16..48, z: 0..64, kolumna nad lx 0..1, lz 1..2
# ======================================================================
W = []
plinth(W, [-15, 2, 1], [47, 12, 63])
for (x, z) in ((40, 0), (-16, 60), (40, 60)):
    beam(W, x, z, 2, 36, 'x')
housing(W, [-14, 12, 5], [-2, 40, 33])
monitor(W, -8, 24, 5)
lamp(W, [-9, 40, 18], [-7, 42, 20])
housing(W, [0, 12, 16], [32, 24, 48], top='miner_plate')
tank(W, 2, 30, 18, 46, 24, 150, segs=3)
slab(W, [4, 151, 20], [28, 154, 44])
W.append(Box([10, 154, 26], [22, 156, 38], {'side': MKF('miner_slab'), 'up': MKF('cent_cap')}))
rod(W, [14, 156, 30], [18, 162, 34], 'y')
lamp(W, [21, 154, 31], [23, 156, 33])


def platform(B, y):
    B.append(Box([-15, y, 1], [47, y + 2, 63], {'side': MKF('miner_slab'), 'up': MKF('miner_vent'), 'down': MKF('miner_vent')}))
    for (x0, x1, z) in ((-15, 47, 2), (-15, 47, 60)):
        slab(B, [x0, y - 4, z], [x1, y, z + 2])
    for x in (-15, 1, 15, 31, 45):
        rod(B, [x, y + 2, 1], [x + 2, y + 10, 3], 'y'); rod(B, [x, y + 2, 61], [x + 2, y + 10, 63], 'y')
    for z in (17, 31, 45):
        rod(B, [-15, y + 2, z], [-13, y + 10, z + 2], 'y'); rod(B, [45, y + 2, z], [47, y + 10, z + 2], 'y')
    rod(B, [-15, y + 10, 1], [47, y + 12, 3], 'x'); rod(B, [-15, y + 10, 61], [47, y + 12, 63], 'x')
    rod(B, [-15, y + 10, 3], [-13, y + 12, 61], 'z'); rod(B, [45, y + 10, 3], [47, y + 12, 61], 'z')


for py in (56, 98, 140):
    platform(W, py)
W.append(Box([-1, 24, 15.5], [7, 150, 16], {'north': FIT('ladder4'), 'south': FIT('ladder4')}))
port(W, 'south', 63, 8, 8, 'energy')
port(W, 'east', 47, 24, 8, 'gas')
port(W, 'west', -15, 40, 8, 'fluid')
port(W, 'west', -15, 56, 8, 'gas')
SWAP[SCREEN_OFF] = P + 'screen_tower'
emit_multiblock(W, 'separation_tower', [-2, 0, 2], [1, 3, 5, 7, 9], [-1, 1, 3], 'TowerParts', 'TowerShapes', 'wieza separacyjna 4x4x10')

# ======================================================================
#  PLATFORMA WIERTNICZA 3x3x6   x/z: -16..32
# ======================================================================
DISPLAY = {'gui': {'rotation': [30, 225, 0], 'translation': [0, -1.5, 0], 'scale': [0.3, 0.3, 0.3]}, 'ground': {'translation': [0, 3, 0], 'scale': [0.12, 0.12, 0.12]},
           'fixed': {'scale': [0.3, 0.3, 0.3]}, 'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.15, 0.15, 0.15]},
           'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, -2, 0], 'scale': [0.09, 0.09, 0.09]},
           'firstperson_lefthand': {'rotation': [0, 225, 0], 'translation': [0, -2, 0], 'scale': [0.09, 0.09, 0.09]}}


def legs(B, lo, hi, y0, y1, braces, diag=True, s=3):
    for x in (lo, hi):
        for z in (lo, hi):
            rod(B, [x, y0, z], [x + s, y1, z + s], 'y')
    for by in braces:
        rod(B, [lo, by, lo], [hi + s, by + 2, lo + 2], 'x'); rod(B, [lo, by, hi + s - 2], [hi + s, by + 2, hi + s], 'x')
        rod(B, [lo, by, lo + 2], [lo + 2, by + 2, hi + s - 2], 'z'); rod(B, [hi + s - 2, by, lo + 2], [hi + s, by + 2, hi + s - 2], 'z')
    if diag:
        cx = (lo + hi + s) / 2; cy = (y0 + y1) / 2; L = min(hi - lo, y1 - y0) * 1.25
        for ang in (45, -45):
            for zz in (lo + 0.5, hi + s - 1):
                B.append(Box([cx - L / 2, cy - 0.75, zz], [cx + L / 2, cy + 0.75, zz + 0.5], {'*': MKF('beam_edge_h')}, rot={'angle': ang, 'axis': 'z', 'origin': [cx, cy, zz + 0.25]}))
            for xx in (lo + 0.5, hi + s - 1):
                B.append(Box([xx, cy - 0.75, cx - L / 2], [xx + 0.5, cy + 0.75, cx + L / 2], {'*': MKF('beam_edge_h')}, rot={'angle': ang, 'axis': 'x', 'origin': [xx + 0.25, cy, cx]}))


G = []
plinth(G, [-15, 2, -15], [31, 12, 31])
for x in (-15, 23):
    for z in (-14, 26):
        beam(G, x, z, 2, 22, 'x')
housing(G, [-6, 12, 21], [22, 20, 29], front='south')
tank(G, -10, 18, -13, -4, 12, 20)
tank(G, 21, 29, -2, 18, 12, 20)
housing(G, [-13, 12, -2], [-7, 20, 18], front='west')
G.append(Box([-12, 20, -12], [28, 22, 28], {'side': MKF('miner_slab'), 'up': MKF('miner_vent'), 'down': MKF('miner_under')}))
housing(G, [-11, 22, -10], [-1, 32, -3])
monitor(G, -6, 22, -10)
legs(G, -5, 18, 22, 32, [], diag=False)
rod(G, [6, 12, 6], [10, 32, 10], 'y')
port(G, 'south', 31, 8, 8, 'energy')
port(G, 'east', 31, 8, 8, 'fluid')
port(G, 'west', -15, 8, 8, 'fluid')
SWAP[SCREEN_OFF] = P + 'screen_rig'
base = els(G)
write_model('oil_rig_base', base, display=DISPLAY)
write_model('oil_rig_base_active', base, display=DISPLAY, swap=SWAP)
json.dump({'parent': 'mekanism_rocketry:block/oil_rig_base'}, open(M + 'oil_rig.json', 'w'))
json.dump({'parent': 'mekanism_rocketry:block/oil_rig_base_active'}, open(M + 'oil_rig_active.json', 'w'))
write_model('oil_rig_item', base, display=DISPLAY)
U1 = []
legs(U1, -5, 18, 0, 29, [14])
for (f, t) in (([-5, 29, -5], [21, 32, 4]), ([-5, 29, 12], [21, 32, 21]), ([-5, 29, 4], [4, 32, 12]), ([12, 29, 4], [21, 32, 12])):
    slab(U1, f, t)
write_model('oil_rig_upper1', els(U1))
U2 = []
legs(U2, 0, 13, 0, 26, [12, 24], diag=False)
slab(U2, [0, 26, 0], [16, 29, 16])
U2.append(Box([2, 29, 2], [14, 30, 14], {'side': MKF('miner_slab'), 'up': MKF('cent_cap')}))
lamp(U2, [7, 30, 7], [9, 32, 9])
write_model('oil_rig_upper2', els(U2))
write_model('oil_rig_hook', els([Box([5, 0, 5], [11, 7, 11], {'side': MKF('miner_side'), 'up': MKF('tank_dark'), 'down': MKF('tank_dark')}),
                                 Box([7, -3, 7], [9, 0, 9], {'*': MKF('tank_dark')})]))
write_model('oil_rig_cable', els([Box([7.5, 0, 7.5], [8.5, 16, 8.5], {'side': PROF('cable', 'u'), 'ends': MKF('tank_dark')})]))
print('rig base elements', len(base), 'generated textures', len(mb.REGISTRY))
