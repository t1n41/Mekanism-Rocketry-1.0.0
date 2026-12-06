"""Modele bez rozciagania tekstur: zawsze 1 teksel = 1 px.
- T(nazwa):      stala tekstura 16x16 kafelkowana wzgledem swiata
- PROF(rodzaj):  tekstura generowana na wymiar sciany w poprzek (profil walca/belki/rury), kafelkowana wzdluz
- FIT(rodzaj):   tekstura generowana dokladnie na wymiar sciany (dennice, porty, ekrany, lampy)
Tekstury generowane trafiaja do textures/block/oil2/gen/."""
import os
PROJECT = os.path.dirname(os.path.dirname(os.path.abspath(__file__))) + '/'
MEKJAR = os.environ.get('MEKJAR', 'mekjar') + '/'  # unpacked Mekanism jar

import json, math, os
from PIL import Image
import mekgen

FACES = ['north', 'south', 'east', 'west', 'up', 'down']
FACE_AXES = {'north': (0, True, 1), 'south': (0, False, 1), 'east': (2, True, 1), 'west': (2, False, 1), 'up': (0, False, 2), 'down': (0, False, 2)}
NORMAL_AXIS = {'north': 2, 'south': 2, 'east': 0, 'west': 0, 'up': 1, 'down': 1}
AT_MAX = {'north': False, 'south': True, 'east': True, 'west': False, 'up': True, 'down': False}
TEXDIR = os.path.join(PROJECT, 'src/main/resources/assets/mekanism_rocketry/textures/block/oil2/gen/')
TEXREF = 'mekanism_rocketry:block/oil2/gen/'
REGISTRY = {}   # klucz -> (nazwa, canvas)


class T:
    def __init__(self, name):
        self.name = name


class PROF:
    """across: 'u' albo 'v' - kierunek profilu na scianie; wzdluz drugiego kierunku kafelkowanie z okresem rodzaju"""
    def __init__(self, kind, across, **kw):
        self.kind = kind; self.across = across; self.kw = kw


class RAW:
    """gotowa tekstura (np. z Mekanism) z regionem uv rozpietym na cala sciane"""
    def __init__(self, ref, uv):
        self.ref = ref; self.uv = uv


class FIT:
    def __init__(self, kind, **kw):
        self.kind = kind; self.kw = kw


def pow2(n):
    s = 16
    while s < n:
        s *= 2
    return s


def register(kind, w, h, period, across, kw):
    """zwraca (ref, S, frames)"""
    key = (kind, w, h, period, across, tuple(sorted(kw.items())))
    if key in REGISTRY:
        return REGISTRY[key]
    frames = mekgen.FRAMES.get(kind, 1)
    S = pow2(max(w, h, period or 0))
    name = '%s_%dx%d%s' % (kind, w, h, ('_' + '_'.join('%s%s' % kv for kv in sorted(kw.items()))) if kw else '')
    name = name.replace('.', 'p').replace(',', '').replace(' ', '').replace('(', '').replace(')', '')
    canv = Image.new('RGBA', (S, S * frames), (0, 0, 0, 0))
    gkw = dict(kw)
    if kind in ('pipe', 'beam'):
        gkw['axis'] = across
    for fi in range(frames):
        im = mekgen.GEN[kind](w, h, frame=fi, **gkw)
        # wypelnij cale plotno powtorzeniami (bezpieczne mipmapy) - tylko w obszarze klatki
        for oy in range(0, S, im.height):
            for ox in range(0, S, im.width):
                canv.paste(im, (ox, fi * S + oy))
    os.makedirs(TEXDIR, exist_ok=True)
    canv.save(TEXDIR + name + '.png')
    if frames > 1:
        json.dump({'animation': {'frametime': mekgen.FRAMETIME.get(kind, 4)}}, open(TEXDIR + name + '.png.mcmeta', 'w'))
    REGISTRY[key] = (TEXREF + name, S, frames)
    return REGISTRY[key]


class Box:
    def __init__(self, f, t, faces, light=False, rot=None):
        """faces: dict sciana -> T/PROF/FIT/None; klucz '*' = domyslna, 'side' = cztery boki"""
        self.f = [float(v) for v in f]; self.t = [float(v) for v in t]
        self.faces = faces; self.light = light; self.rot = rot

    def spec(self, face):
        if face in self.faces:
            return self.faces[face]
        if face in ('north', 'south', 'east', 'west') and 'side' in self.faces:
            return self.faces['side']
        if face in ('up', 'down') and 'ends' in self.faces:
            return self.faces['ends']
        return self.faces.get('*')


def iround(v):
    return max(1, int(round(v)))


def face_size(box, face):
    ha, _, va = FACE_AXES[face]
    return box.t[ha] - box.f[ha], box.t[va] - box.f[va]


def periods(box):
    per = [None, None, None]
    for face in FACES:
        s = box.spec(face)
        if s is None:
            continue
        ha, _, va = FACE_AXES[face]
        if isinstance(s, T):
            for ax in (ha, va):
                per[ax] = 16 if per[ax] is None else math.gcd(per[ax], 16)
        elif isinstance(s, PROF):
            P = mekgen.PERIOD[s.kind]
            ax = va if s.across == 'u' else ha
            per[ax] = P if per[ax] is None else math.gcd(per[ax], P)
    return per


def cuts(a, b, period, extra):
    if abs(b - a) < 1e-9:
        return [a, b]
    pts = {a, b}
    if period:
        k = math.floor(a / period + 1e-9) + 1
        while k * period < b - 1e-9:
            pts.add(k * period); k += 1
    for e in extra:
        if a + 1e-9 < e < b - 1e-9:
            pts.add(e)
    return sorted(pts)


def tex_and_uv(box, face, a, b, textures):
    s = box.spec(face)
    ha, flip, va = FACE_AXES[face]
    side = face not in ('up', 'down')
    W, H = face_size(box, face)

    def tiled(lo, hi, P):
        cell = math.floor(lo / P + 1e-9) * P
        return lo - cell, hi - cell

    if isinstance(s, T):
        ref = textures[s.name]; S = 16
        u0, u1 = tiled(a[ha], b[ha], 16); v0, v1 = tiled(a[va], b[va], 16)
        if flip:
            u0, u1 = 16 - u1, 16 - u0
        if side:
            v0, v1 = 16 - v1, 16 - v0
        k = 16 / S
    elif isinstance(s, PROF):
        P = mekgen.PERIOD[s.kind]
        if s.across == 'u':
            ref, S, _ = register(s.kind, iround(W), P, P, 'u', s.kw)
            u0, u1 = a[ha] - box.f[ha], b[ha] - box.f[ha]
            if flip:
                u0, u1 = W - u1, W - u0
            v0, v1 = tiled(a[va], b[va], P)
            if side:
                v0, v1 = P - v1, P - v0
            u0, u1 = u0 * iround(W) / W, u1 * iround(W) / W
        else:
            ref, S, _ = register(s.kind, P, iround(H), P, 'v', s.kw)
            u0, u1 = tiled(a[ha], b[ha], P)
            if flip:
                u0, u1 = P - u1, P - u0
            v0, v1 = a[va] - box.f[va], b[va] - box.f[va]
            if side:
                v0, v1 = H - v1, H - v0
            v0, v1 = v0 * iround(H) / H, v1 * iround(H) / H
        k = 16 / S
    elif isinstance(s, FIT):
        w, h = iround(W), iround(H)
        ref, S, _ = register(s.kind, w, h, None, None, s.kw)
        u0, u1 = a[ha] - box.f[ha], b[ha] - box.f[ha]
        if flip:
            u0, u1 = W - u1, W - u0
        v0, v1 = a[va] - box.f[va], b[va] - box.f[va]
        if side:
            v0, v1 = H - v1, H - v0
        u0, u1 = u0 * w / W, u1 * w / W
        v0, v1 = v0 * h / H, v1 * h / H
        k = 16 / S
    elif isinstance(s, RAW):
        u0, u1 = a[ha] - box.f[ha], b[ha] - box.f[ha]
        if flip:
            u0, u1 = W - u1, W - u0
        v0, v1 = a[va] - box.f[va], b[va] - box.f[va]
        if side:
            v0, v1 = H - v1, H - v0
        U0, V0, U1, V1 = s.uv
        fu = lambda u: U0 + (U1 - U0) * (u / W if W else 0)
        fv = lambda v: V0 + (V1 - V0) * (v / H if H else 0)
        return s.ref, [round(fu(u0), 5), round(fv(v0), 5), round(fu(u1), 5), round(fv(v1), 5)]
    else:
        return None
    return ref, [round(u0 * k, 5), round(v0 * k, 5), round(u1 * k, 5), round(v1 * k, 5)]


def pieces(box, textures, extra_planes=((), (), ())):
    out = []
    if box.rot:
        e = {'from': box.f, 'to': box.t, 'faces': {}, 'rotation': box.rot}
        for face in FACES:
            r = tex_and_uv(box, face, box.f, box.t, textures)
            if r:
                e['faces'][face] = {'texture': r[0], 'uv': r[1]}
        return [e]
    per = periods(box)
    xs = cuts(box.f[0], box.t[0], per[0], extra_planes[0])
    ys = cuts(box.f[1], box.t[1], per[1], extra_planes[1])
    zs = cuts(box.f[2], box.t[2], per[2], extra_planes[2])
    for i in range(len(xs) - 1):
        for j in range(len(ys) - 1):
            for k in range(len(zs) - 1):
                a = [xs[i], ys[j], zs[k]]; b = [xs[i + 1], ys[j + 1], zs[k + 1]]
                e = {'from': a, 'to': b, 'faces': {}}
                for face in FACES:
                    n = NORMAL_AXIS[face]
                    coord = b[n] if AT_MAX[face] else a[n]
                    orig = box.t[n] if AT_MAX[face] else box.f[n]
                    if abs(coord - orig) > 1e-6:
                        continue
                    r = tex_and_uv(box, face, a, b, textures)
                    if r:
                        e['faces'][face] = {'texture': r[0], 'uv': r[1]}
                if e['faces']:
                    if box.light:
                        e['forge_data'] = {'block_light': 15, 'sky_light': 15}
                    out.append(e)
    return out


def offset(e, d):
    e = json.loads(json.dumps(e))
    e['from'] = [e['from'][i] - d[i] for i in range(3)]
    e['to'] = [e['to'][i] - d[i] for i in range(3)]
    if 'rotation' in e:
        e['rotation']['origin'] = [e['rotation']['origin'][i] - d[i] for i in range(3)]
    return e


def clear_generated():
    if os.path.isdir(TEXDIR):
        for f in os.listdir(TEXDIR):
            os.remove(TEXDIR + f)
    REGISTRY.clear()
