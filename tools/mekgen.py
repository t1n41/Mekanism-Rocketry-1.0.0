"""Generatory tekstur na wymiar (1 teksel = 1 px). Paleta z tekstur Mekanism."""
import os
PROJECT = os.path.dirname(os.path.dirname(os.path.abspath(__file__))) + '/'
MEKJAR = os.environ.get('MEKJAR', 'mekjar') + '/'  # unpacked Mekanism jar

from PIL import Image
import math, random

K0 = (16, 16, 16); K1 = (28, 28, 28); K2 = (36, 36, 36); K3 = (50, 50, 50); K4 = (63, 63, 63)
K5 = (81, 81, 81); K6 = (100, 100, 100); K7 = (120, 120, 120); K8 = (150, 150, 150); K9 = (185, 185, 185)
GOLD = (202, 168, 78)


def sh(c, k):
    return tuple(max(0, min(255, int(v * k))) for v in c)


def lerp(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def new(w, h, c=K5):
    return Image.new('RGBA', (w, h), c + (255,))


def put(im, x, y, c):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), c + (255,))


def noise(im, a=2, seed=0):
    r = random.Random(seed * 7919 + im.width * 31 + im.height)
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y))
            d = r.randint(-a, a)
            im.putpixel((x, y), tuple(max(0, min(255, v + d)) for v in p[:3]) + (p[3],))
    return im


def cyl_k(t):
    """jasnosc walca w poprzek: t 0..1, swiatlo z lewej-gory"""
    return 0.45 + 0.75 * max(0.0, math.cos((t - 0.32) * math.pi * 0.95)) ** 0.8


# ---------------- PROFILE ----------------
def column(w, h, frame=0):
    """w = szerokosc sciany, h = okres (32)"""
    B = (150, 152, 156)
    im = new(w, h)
    ks = [cyl_k((x + 0.5) / w) for x in range(w)]
    for y in range(h):
        for x in range(w):
            k = ks[x]
            if y in (0, 16): k *= 0.6
            if y in (1, 17): k *= 1.12
            if w >= 8 and x == int(w * 0.68) and y not in (0, 1, 16, 17): k *= 0.8
            put(im, x, y, sh(B, k))
    for x in range(1, w - 1, 4):
        for y in (3, 19):
            put(im, x, y, sh(B, ks[x] * 1.3)); put(im, x, y + 1, sh(B, ks[x] * 0.62))
    return noise(im, 2, 1)


def tank(w, h, frame=0):
    """w = okres (32), h = wysokosc sciany w poprzek"""
    B = (176, 178, 182)
    im = new(w, h)
    ks = [cyl_k((y + 0.5) / h) for y in range(h)]
    for y in range(h):
        for x in range(w):
            k = ks[y]
            if x == 0: k *= 0.62
            if x == 1: k *= 1.1
            if x == 16: k *= 0.78
            put(im, x, y, sh(B, k))
    for y in range(1, h - 1, 4):
        put(im, 3, y, sh(B, ks[y] * 1.25)); put(im, 4, y, sh(B, ks[y] * 0.65))
    if h >= 12:
        my = h // 2 - 1
        for x in range(21, 29):
            for y in range(my, my + 2):
                put(im, x, y, GOLD if ((x + y) // 2) % 2 == 0 else K1)
        for x in range(21, 29):
            put(im, x, my - 1, sh(B, ks[my - 1] * 0.55)); put(im, x, my + 2, sh(B, ks[my + 2] * 0.55))
    return noise(im, 2, 2)


def pipe(w, h, frame=0, axis='y'):
    """profil w poprzek (w lub h zalezy od kierunku); okres 16"""
    B = (140, 142, 146)
    across_u = axis == 'u'
    W, H = (w, h)
    im = new(W, H)
    n = W if across_u else H
    for y in range(H):
        for x in range(W):
            t = ((x if across_u else y) + 0.5) / n
            along = y if across_u else x
            k = cyl_k(t)
            if along in (0, 1): k *= 0.7
            if along == 2: k *= 1.1
            put(im, x, y, sh(B, k))
    return noise(im, 1, 3)


def beam(w, h, frame=0, axis='u'):
    """dwuteownik: profil w poprzek, okres 16"""
    across_u = axis == 'u'
    W, H = w, h
    im = new(W, H)
    n = W if across_u else H
    for y in range(H):
        for x in range(W):
            i = x if across_u else y
            along = y if across_u else x
            if n >= 3:
                if i == 0: c = K7
                elif i == n - 1: c = K3
                else: c = K4 if n < 6 or (i not in (1, n - 2)) else K5
            elif n == 2:
                c = K6 if i == 0 else K4
            else:
                c = K5
            if along in (0,): c = sh(c, 0.8)
            if along == 1 and n >= 3: c = sh(c, 1.15)
            put(im, x, y, c)
    return noise(im, 1, 4)


def band(w, h, frame=0):
    """pierscien / opaska: profil w pionie (h), okres 16 w poziomie"""
    im = new(w, h, K4)
    for y in range(h):
        for x in range(w):
            if y == 0: c = K7
            elif y == h - 1: c = K2
            else: c = K4
            put(im, x, y, c)
    if h >= 3:
        my = h // 2
        for x in range(1, w, 4):
            put(im, x, my, K8); put(im, x + 1, my, K3)
    return noise(im, 1, 5)


def deck_side(w, h, frame=0):
    """krawedz pokladu z pasem ostrzegawczym, profil w pionie"""
    im = new(w, h, K4)
    for y in range(h):
        for x in range(w):
            put(im, x, y, K4)
    if h >= 6:
        top = 1; bot = h - 2
        for y in range(top + 1, bot):
            for x in range(w):
                put(im, x, y, GOLD if ((x + y) // 2) % 2 == 0 else K1)
        for x in range(w):
            put(im, x, 0, K7); put(im, x, top, K2); put(im, x, bot, K2); put(im, x, h - 1, K3)
    elif h >= 2:
        for x in range(w):
            put(im, x, 0, K7)
            for y in range(1, h):
                put(im, x, y, GOLD if ((x + y) // 2) % 2 == 0 else K1)
    else:
        for x in range(w):
            put(im, x, 0, K6)
    return noise(im, 1, 6)


# ---------------- FIT ----------------
def cap(w, h, frame=0):
    im = new(w, h, K3)
    cx, cy = (w - 1) / 2, (h - 1) / 2; R = min(w, h) / 2
    for y in range(h):
        for x in range(w):
            r = math.hypot((x - cx) / max(1, w / 2), (y - cy) / max(1, h / 2))
            c = lerp(K7, K4, r)
            if 0.78 < r < 0.9: c = K6
            if r < 0.3: c = K4
            if r < 0.16: c = K1
            if r >= 1.0:
                im.putpixel((x, y), (0, 0, 0, 0)); continue
            put(im, x, y, c)
    nb = 8 if R >= 5 else 4
    for a in range(nb):
        x = int(round(cx + (w / 2) * 0.84 * math.cos(a * 2 * math.pi / nb))); y = int(round(cy + (h / 2) * 0.84 * math.sin(a * 2 * math.pi / nb)))
        put(im, x, y, K9)
    return noise(im, 1, 7)


def tank_end(w, h, frame=0):
    im = new(w, h, K3)
    cx, cy = (w - 1) / 2, (h - 1) / 2
    for y in range(h):
        for x in range(w):
            r = math.hypot((x - cx) / max(1, w / 2), (y - cy) / max(1, h / 2))
            c = lerp(K8, K5, r)
            if 0.82 < r < 0.92: c = K6
            if r < 0.18: c = K4
            if r < 0.09: c = K2
            if r >= 1.0:
                im.putpixel((x, y), (0, 0, 0, 0)); continue
            put(im, x, y, c)
    nb = 12 if min(w, h) >= 12 else 6
    for a in range(nb):
        x = int(round(cx + (w / 2) * 0.87 * math.cos(a * 2 * math.pi / nb))); y = int(round(cy + (h / 2) * 0.87 * math.sin(a * 2 * math.pi / nb)))
        put(im, x, y, K9)
    return noise(im, 1, 8)


PORT_COL = {'energy': (64, 210, 96), 'fluid': (52, 112, 230), 'gas': (230, 205, 64), 'item': (225, 64, 64)}


def port(w, h, frame=0, pk='energy'):
    col = PORT_COL[pk]
    im = new(w, h, K3)
    for y in range(h):
        for x in range(w):
            if x == 0 or y == 0: c = K6
            elif x == w - 1 or y == h - 1: c = K1
            elif x == 1 or y == 1 or x == w - 2 or y == h - 2: c = K2
            else: c = K1
            put(im, x, y, c)
    m = max(1, min(w, h) // 4)
    for y in range(m + 1, h - m - 1):
        for x in range(m + 1, w - m - 1):
            c = col
            if y == m + 1: c = lerp(col, (255, 255, 255), 0.45)
            if x == m + 1: c = lerp(col, (255, 255, 255), 0.3)
            if y == h - m - 2 or x == w - m - 2: c = sh(col, 0.7)
            put(im, x, y, c)
    return im


def screen(w, h, frame=0, active=0):
    im = new(w, h, K2)
    for y in range(h):
        for x in range(w):
            if x == 0 or y == 0: c = K6
            elif x == w - 1 or y == h - 1: c = K1
            elif x == 1 or y == 1: c = K1
            elif x == w - 2 or y == h - 2: c = K5
            else: c = (8, 22, 26) if active else (10, 16, 20)
            put(im, x, y, c)
    if active:
        rows = range(3, h - 3, 2)
        for i, y in enumerate(rows):
            ln = 2 + ((frame + i * 3) * 5) % max(2, w - 6)
            for x in range(3, min(w - 3, 3 + ln)):
                put(im, x, y, (90, 230, 200) if i % 3 else (60, 200, 255))
        put(im, w - 3, h - 3, (255, 60, 50) if frame % 2 else (120, 30, 25))
    else:
        put(im, w - 3, h - 3, (90, 20, 20))
    return im


def lamp(w, h, frame=0):
    im = new(w, h, (200, 30, 30))
    cx, cy = (w - 1) / 2, (h - 1) / 2
    for y in range(h):
        for x in range(w):
            r = math.hypot((x - cx) / max(1, w / 2), (y - cy) / max(1, h / 2))
            put(im, x, y, lerp((255, 210, 190), (190, 20, 20), r))
    return im


def plain(w, h, frame=0, tone=3):
    c = [K1, K2, K3, K4, K5, K6][tone]
    im = new(w, h, c)
    if w >= 3 and h >= 3:
        for x in range(w):
            put(im, x, 0, sh(c, 1.35)); put(im, x, h - 1, sh(c, 0.7))
        for y in range(h):
            put(im, 0, y, sh(c, 1.25)); put(im, w - 1, y, sh(c, 0.75))
    return noise(im, 1, 9)


def hook(w, h, frame=0):
    im = new(w, h, K2)
    for y in range(h):
        for x in range(w):
            put(im, x, y, GOLD if ((x + y) // 2) % 2 == 0 else K1)
    for x in range(w):
        put(im, x, 0, K6); put(im, x, h - 1, K2)
    return im


def cable(w, h, frame=0):
    im = new(w, h, (30, 28, 26))
    return noise(im, 3, 10)


GEN = {'column': column, 'tank': tank, 'pipe': pipe, 'beam': beam, 'band': band, 'deck_side': deck_side,
       'cap': cap, 'tank_end': tank_end, 'port': port, 'screen': screen, 'lamp': lamp, 'plain': plain, 'hook': hook, 'cable': cable}
PERIOD = {'column': 32, 'tank': 32, 'pipe': 16, 'beam': 16, 'band': 16, 'deck_side': 16, 'cable': 16, 'hook': 16}
GEN['screen_on'] = lambda w, h, frame=0: screen(w, h, frame, active=1)
FRAMES = {'screen_on': 8}
FRAMETIME = {'screen_on': 4}


def tank_u(w, h, frame=0):
    """zbiornik z profilem w poziomie (dla gornych scian zbiornikow wzdluz z)"""
    return tank(h, w).transpose(Image.Transpose.TRANSPOSE)


GEN['tank_u'] = tank_u
PERIOD['tank_u'] = 32


# =====================================================================
#  v4: wszystko FIT - kazda sciana dostaje wlasna teksture na wymiar,
#  detale (panele, szwy, nity, kratki, kolnierze) rozkladane wg rozmiaru
# =====================================================================
def fill(im, x0, y0, x1, y1, c):
    for y in range(max(0, y0), min(im.height, y1)):
        for x in range(max(0, x0), min(im.width, x1)):
            put(im, x, y, c)


def bevel(im, x0, y0, x1, y1, hi, lo):
    for x in range(x0, x1):
        put(im, x, y0, hi); put(im, x, y1 - 1, lo)
    for y in range(y0, y1):
        put(im, x0, y, hi); put(im, x1 - 1, y, lo)


def split(n, target):
    c = max(1, int(round(n / target)))
    return [int(round(i * n / c)) for i in range(c + 1)]


def rivet(im, x, y, base):
    put(im, x, y, sh(base, 1.45)); put(im, x + 1, y + 1, sh(base, 0.55))


def clear(im, x, y):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), (0, 0, 0, 0))


def oriented(fn):
    """fn(across, along) rysuje profil w poziomie; across='v' -> transpozycja"""
    def g(w, h, frame=0, across='u', **kw):
        if across == 'u':
            return fn(w, h, **kw)
        return fn(h, w, **kw).transpose(Image.Transpose.TRANSPOSE)
    return g


def g_deck_top(w, h, frame=0):
    im = new(w, h, K4)
    xs = split(w, 20); ys = split(h, 20)
    for j in range(len(ys) - 1):
        for i in range(len(xs) - 1):
            x0, x1, y0, y1 = xs[i], xs[i + 1], ys[j], ys[j + 1]
            for y in range(y0 + 1, y1 - 1):
                for x in range(x0 + 1, x1 - 1):
                    r = (y - y0) % 4; o = 0 if ((y - y0) // 4) % 2 == 0 else 2
                    if r == 1 and (x - x0 + o) % 4 == 1:
                        put(im, x, y, K6); put(im, x + 1, y, K6)
                    elif r == 2 and (x - x0 + o) % 4 == 2:
                        put(im, x, y, K2)
            bevel(im, x0, y0, x1, y1, K6, K2)
            if x1 - x0 >= 8 and y1 - y0 >= 8:
                for (rx, ry) in ((x0 + 2, y0 + 2), (x1 - 4, y0 + 2), (x0 + 2, y1 - 4), (x1 - 4, y1 - 4)):
                    rivet(im, rx, ry, K5)
    return noise(im, 1, 21)


def g_deck_side(w, h, frame=0):
    im = new(w, h, K4)
    if h >= 4:
        for y in range(1, h - 1):
            for x in range(w):
                put(im, x, y, GOLD if ((x + y) // 2) % 2 == 0 else K1)
        for x in range(w):
            put(im, x, 0, K7); put(im, x, h - 1, K2)
        post = min(3, max(1, w // 8))
        for x0 in (0, w - post):
            fill(im, x0, 0, x0 + post, h, K3); bevel(im, x0, 0, x0 + post, h, K6, K1)
            if post >= 2 and h >= 4:
                rivet(im, x0, h // 2 - 1, K5)
    else:
        for x in range(w):
            put(im, x, 0, K6)
            for y in range(1, h):
                put(im, x, y, GOLD if ((x + y) // 2) % 2 == 0 else K1)
    return noise(im, 1, 22)


def g_wall(w, h, frame=0, var=0):
    B = K5
    im = new(w, h, B)
    xs = split(w, 12)
    belt = h // 3 if h >= 12 else None
    for i in range(len(xs) - 1):
        x0, x1 = xs[i], xs[i + 1]
        bevel(im, x0, 0, x1, h, K6, K3)
        if x1 - x0 >= 6:
            for ry in (2, h - 4):
                rivet(im, x0 + 2, ry, B); rivet(im, x1 - 4, ry, B)
    if belt:
        fill(im, 0, belt, w, belt + 2, K4)
        for x in range(w):
            put(im, x, belt, K7); put(im, x, belt + 2, K2)
        for x in range(2, w - 2, 5):
            rivet(im, x, belt, K4)
    npan = len(xs) - 1
    vi = var % npan
    x0, x1 = xs[vi] + 2, xs[vi + 1] - 2
    vy0 = (belt + 4) if belt else 2; vy1 = h - 5
    if x1 - x0 >= 4 and vy1 - vy0 >= 6:
        fill(im, x0, vy0, x1, vy1, K1)
        for y in range(vy0, vy1):
            if (y - vy0) % 2 == 0:
                for x in range(x0, x1):
                    put(im, x, y, K6 if x < x1 - 1 else K4)
        bevel(im, x0 - 1, vy0 - 1, x1 + 1, vy1 + 1, K3, K7)
    if npan >= 2 and h >= 10:
        li = (vi + 1) % npan
        lx = (xs[li] + xs[li + 1]) // 2 - 3; ly = (belt - 4) if belt and belt >= 6 else 3
        for x in range(lx, lx + 6):
            for y in range(ly, ly + 3):
                put(im, x, y, GOLD)
        for x in range(lx + 1, lx + 5, 2):
            put(im, x, ly + 1, K1)
    bevel(im, 0, 0, w, h, K7, K2)
    return noise(im, 1, 23 + var)


def g_roof(w, h, frame=0):
    im = new(w, h, K4)
    bevel(im, 0, 0, w, h, K6, K2)
    if w >= 6 and h >= 6:
        fill(im, 2, 2, w - 2, h - 2, K5); bevel(im, 2, 2, w - 2, h - 2, K3, K7)
        for (rx, ry) in ((1, 1), (w - 3, 1), (1, h - 3), (w - 3, h - 3)):
            rivet(im, rx, ry, K4)
    if w >= 12 and h >= 12:
        cx, cy = (w - 1) / 2, (h - 1) / 2; R = min(w, h) / 2 - 3
        for y in range(h):
            for x in range(w):
                r = math.hypot(x - cx, y - cy)
                if r <= R:
                    a = math.atan2(y - cy, x - cx)
                    c = K1
                    if r > R - 1: c = K7 if (y < cy) else K3
                    elif r < 1.6: c = K6
                    elif int((a + math.pi) / (2 * math.pi) * 10) % 2 == 0: c = K3
                    put(im, x, y, c)
    return noise(im, 1, 24)


def g_housing(w, h, frame=0, tone=2):
    c = [K1, K2, K3, K4, K5, K6][tone]
    im = new(w, h, c)
    if w >= 3 and h >= 3:
        bevel(im, 0, 0, w, h, sh(c, 1.45), sh(c, 0.6))
    if w >= 7 and h >= 7:
        fill(im, 2, 2, w - 2, h - 2, sh(c, 0.85)); bevel(im, 2, 2, w - 2, h - 2, sh(c, 0.6), sh(c, 1.3))
        for (rx, ry) in ((1, 1), (w - 3, 1), (1, h - 3), (w - 3, h - 3)):
            rivet(im, rx, ry, c)
    if w >= 12 and h >= 5:
        my = h // 2
        for x in range(4, w - 4):
            put(im, x, my, sh(c, 0.55)); put(im, x, my + 1, sh(c, 1.25))
    return noise(im, 1, 25 + tone)


def g_grate(w, h, frame=0):
    im = new(w, h, K4)
    xs = split(w, 8); ys = split(h, 8)
    for y in range(h):
        for x in range(w):
            if x % 2 == 1 and y % 2 == 1:
                clear(im, x, y)
            else:
                put(im, x, y, K4 if (x + y) % 2 else K5)
    for x in xs[1:-1]:
        for y in range(h): put(im, x, y, K6)
    for y in ys[1:-1]:
        for x in range(w): put(im, x, y, K6)
    bevel(im, 0, 0, w, h, K7, K2)
    return im


def g_ladder(w, h, frame=0):
    im = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    for y in range(h):
        for x in (0, w - 1):
            put(im, x, y, K6 if x == 0 else K4)
        if w >= 6:
            put(im, 1, y, K4); put(im, w - 2, y, K3)
    for y in range(h % 4 // 2 + 1, h - 1, 4):
        for x in range(1, w - 1):
            put(im, x, y, K7); put(im, x, y + 1, K3)
    return im


def _column(n, L):
    B = (150, 152, 156)
    im = new(n, L)
    ks = [cyl_k((x + 0.5) / n) for x in range(n)]
    seams = split(L, 24)
    wx = int(n * 0.68)
    for y in range(L):
        for x in range(n):
            k = ks[x]
            if n >= 8 and x == wx: k *= 0.8
            put(im, x, y, sh(B, k))
    for s in seams[1:-1]:
        for x in range(n):
            put(im, x, s, sh(B, ks[x] * 0.6)); put(im, x, s + 1, sh(B, ks[x] * 1.12))
        for x in range(1, n - 1, 4):
            rivet(im, x, s + 3, sh(B, ks[x]))
    if n >= 12 and L >= 30:
        ly = seams[1] // 2 if len(seams) > 2 else L // 2
        lx = int(n * 0.2)
        for x in range(lx, lx + 6):
            for y in range(ly, ly + 4):
                put(im, x, y, GOLD)
        bevel(im, lx, ly, lx + 6, ly + 4, (240, 210, 120), (120, 96, 40))
        put(im, lx + 2, ly + 1, K1); put(im, lx + 3, ly + 2, K1)
    return noise(im, 2, 31)


def _tank(n, L):
    B = (176, 178, 182)
    im = new(n, L)
    ks = [cyl_k((x + 0.5) / n) for x in range(n)]
    seams = split(L, 20)
    for y in range(L):
        for x in range(n):
            put(im, x, y, sh(B, ks[x]))
    for s in seams:
        if 0 < s < L:
            for x in range(n):
                put(im, x, s, sh(B, ks[x] * 0.62)); put(im, x, s + 1, sh(B, ks[x] * 1.1))
            for x in range(1, n - 1, 4):
                rivet(im, x, s + 2, sh(B, ks[x]))
    if n >= 10 and L >= 16:
        mid = len(seams) // 2
        a, b = seams[mid - 1] if mid >= 1 else 0, seams[mid]
        cy = (a + b) // 2
        x0, x1 = int(n * 0.3), int(n * 0.7)
        for y in range(cy - 3, cy + 3):
            for x in range(x0, x1):
                put(im, x, y, GOLD if ((x + y) // 2) % 2 == 0 else K1)
        for x in range(x0, x1):
            put(im, x, cy - 4, sh(B, ks[x] * 0.55)); put(im, x, cy + 3, sh(B, ks[x] * 0.55))
    return noise(im, 2, 32)


def _pipe(n, L):
    B = (140, 142, 146)
    im = new(n, L)
    ks = [cyl_k((x + 0.5) / n) for x in range(n)]
    for y in range(L):
        for x in range(n):
            put(im, x, y, sh(B, ks[x]))
    joints = split(L, 28)
    for j in joints:
        rows = (j, j + 1) if j == 0 else ((j - 2, j - 1) if j == L else (j - 1, j))
        for i, y in enumerate(rows):
            for x in range(n):
                put(im, x, y, sh(K6, ks[x] * (1.15 if i == 0 else 0.7)))
        if n >= 4:
            put(im, n // 2, rows[0], K9)
    return noise(im, 1, 33)


def _beam(n, L):
    im = new(n, L)
    for y in range(L):
        for x in range(n):
            if n >= 3:
                c = K7 if x == 0 else (K3 if x == n - 1 else (K5 if x in (1, n - 2) and n >= 6 else K4))
            elif n == 2:
                c = K6 if x == 0 else K4
            else:
                c = K5
            put(im, x, y, c)
    if L >= 6:
        for j in split(L, 16):
            y0 = min(max(0, j - 1), L - 2)
            for x in range(n):
                put(im, x, y0, K6); put(im, x, y0 + 1, K3)
            if n >= 2:
                put(im, n // 2, y0, K9)
    return noise(im, 1, 34)


def _cable(n, L):
    im = new(n, L, (30, 28, 26))
    for y in range(L):
        for x in range(n):
            if (x + y) % 3 == 0:
                put(im, x, y, (52, 48, 44))
    return im


def g_band(w, h, frame=0):
    im = new(w, h, K4)
    for x in range(w):
        put(im, x, 0, K7); put(im, x, h - 1, K2)
    if h >= 3:
        my = h // 2
        xs = split(w, 6)
        for x in xs[:-1]:
            xx = x + 2
            if xx < w - 1:
                put(im, xx, my, K8); put(im, xx + 1, my, K3)
    return noise(im, 1, 35)


def g_flare_top(w, h, frame=0):
    im = new(w, h, K2)
    cx, cy = (w - 1) / 2, (h - 1) / 2
    for y in range(h):
        for x in range(w):
            r = math.hypot((x - cx) / (w / 2), (y - cy) / (h / 2))
            c = K3 if r > 0.75 else lerp((255, 150, 40), (60, 20, 10), r / 0.75)
            if 0.72 < r <= 0.8: c = K6
            put(im, x, y, c)
    bevel(im, 0, 0, w, h, K6, K1)
    return im


GEN.update({'deck_top': g_deck_top, 'deck_side4': g_deck_side, 'wall4': g_wall, 'roof4': g_roof, 'housing': g_housing,
            'grate4': g_grate, 'ladder4': g_ladder, 'column4': oriented(_column), 'tank4': oriented(_tank),
            'pipe4': oriented(_pipe), 'beam4': oriented(_beam), 'cable4': oriented(_cable), 'band4': g_band, 'flare_top': g_flare_top})


# ===================== v5: rafineria 5x3x3 (uklad IE, styl Mekanism) =====================
FLUID_COL = (217, 180, 90)


def g_base_side(w, h, frame=0):
    """boczna sciana podstawy: rama + rzad ciemnych szczelin wentylacyjnych"""
    im = new(w, h, K4)
    bevel(im, 0, 0, w, h, K6, K1)
    fill(im, 1, 1, w - 1, 2, K5)
    xs = split(w - 4, 12)
    if h >= 7:
        y0, y1 = 3, h - 2
        for i in range(len(xs) - 1):
            a, b = 2 + xs[i] + 1, 2 + xs[i + 1] - 1
            if b - a >= 3:
                fill(im, a, y0, b, y1, K1)
                bevel(im, a - 1, y0 - 1, b + 1, y1 + 1, K2, K6)
                for x in range(a, b):
                    put(im, x, y0, (0, 0, 0))
            put(im, 2 + xs[i], (y0 + y1) // 2, K8)
    return noise(im, 1, 41)


def g_rim(w, h, frame=0):
    im = new(w, h, K5)
    bevel(im, 0, 0, w, h, K7, K2)
    if min(w, h) >= 2:
        for i in range(2, max(w, h) - 2, 6):
            if w >= h: rivet(im, i, h // 2 - (1 if h > 2 else 0), K5)
            else: rivet(im, w // 2 - (1 if w > 2 else 0), i, K5)
    return noise(im, 1, 42)


def g_mtank_side(w, h, frame=0, var=0):
    B = (150, 153, 160)
    im = new(w, h, K4)
    for y in range(h):
        for x in range(w):
            put(im, x, y, sh(B, 1.12 - 0.3 * y / h))
    bevel(im, 0, 0, w, h, K6, K2)
    fill(im, 1, 1, 3, h - 1, K4); fill(im, w - 3, 1, w - 1, h - 1, K4)
    for x in range(1, 3): 
        for y in range(1, h - 1): put(im, x, y, K5 if x == 1 else K3)
    for x in range(w - 3, w - 1):
        for y in range(1, h - 1): put(im, x, y, K5 if x == w - 3 else K3)
    for ry in split(h, 10)[1:-1]:
        for x in range(3, w - 3):
            put(im, x, ry, sh(B, 0.6)); put(im, x, ry + 1, sh(B, 1.2))
    for y in range(3, h - 3, 5):
        rivet(im, 1, y, K4); rivet(im, w - 3, y, K4)
    if var == 1 and w >= 14 and h >= 14:
        lx, ly = w // 2 - 4, h - 8
        for x in range(lx, lx + 8):
            for y in range(ly, ly + 3):
                put(im, x, y, GOLD if ((x + y) // 2) % 2 == 0 else K1)
    return noise(im, 1, 43 + var)


def g_mtank_top(w, h, frame=0):
    im = new(w, h, K4)
    bevel(im, 0, 0, w, h, K6, K2)
    fill(im, 2, 2, w - 2, h - 2, K5); bevel(im, 2, 2, w - 2, h - 2, K3, K7)
    for (rx, ry) in ((1, 1), (w - 3, 1), (1, h - 3), (w - 3, h - 3), (w // 2, 1), (w // 2, h - 3), (1, h // 2), (w - 3, h // 2)):
        rivet(im, rx, ry, K4)
    cx, cy = (w - 1) / 2, (h - 1) / 2; R = min(w, h) * 0.28
    for y in range(h):
        for x in range(w):
            r = math.hypot(x - cx, y - cy)
            if r <= R:
                c = K6 if r > R - 1 else (K4 if r > R - 2.2 else lerp(K7, K5, r / R))
                put(im, x, y, c)
    for a in range(8):
        put(im, int(round(cx + (R - 1.6) * math.cos(a * math.pi / 4))), int(round(cy + (R - 1.6) * math.sin(a * math.pi / 4))), K9)
    put(im, int(cx), int(cy), GOLD); put(im, int(cx) + 1, int(cy), GOLD)
    return noise(im, 1, 45)


def _gauge(w, h, frame=0, active=0):
    im = new(w, h, (140, 110, 50))
    fr = (200, 160, 70)
    bevel(im, 0, 0, w, h, sh(fr, 1.2), sh(fr, 0.55))
    fill(im, 1, 1, w - 1, h - 1, fr)
    gy1 = h - 5 if h >= 12 else h - 1
    fill(im, 2, 2, w - 2, gy1, (20, 26, 32))
    level = int((gy1 - 2) * (0.35 + 0.1 * (frame % 4))) if active else int((gy1 - 2) * 0.25)
    for y in range(gy1 - level, gy1):
        for x in range(2, w - 2):
            put(im, x, y, sh(FLUID_COL, 1.15 if x == 2 else (0.75 if x == w - 3 else 1.0)))
    for y in range(2, gy1):
        put(im, 3, y, (110, 140, 160)) if y % 3 == 0 else None
    if h >= 12:
        ly = h - 4; lx = w // 2 - 1
        fill(im, lx - 1, ly - 1, lx + 3, ly + 3, K2)
        c = (80, 255, 110) if active else (40, 90, 50)
        fill(im, lx, ly, lx + 2, ly + 2, c)
    return im


def _heater(w, h, frame=0, active=0):
    im = new(w, h, K3)
    bevel(im, 0, 0, w, h, K6, K1)
    fill(im, 2, 2, w - 2, h - 2, K4); bevel(im, 2, 2, w - 2, h - 2, K2, K6)
    ox0, ox1 = w // 2 - max(2, w // 4), w // 2 + max(2, w // 4)
    oy0, oy1 = h // 2 - 1, h - 3
    for y in range(oy0, oy1):
        for x in range(ox0, ox1):
            if active:
                t = (y - oy0) / max(1, oy1 - oy0)
                c = lerp((255, 220, 90), (230, 70, 20), 1 - t)
                if (x + y + frame) % 5 == 0: c = (255, 245, 170)
            else:
                c = (24, 18, 16)
            put(im, x, y, c)
    bevel(im, ox0 - 1, oy0 - 1, ox1 + 1, oy1 + 1, K1, K6)
    for x in range(ox0, ox1, 2):
        for y in range(oy0, oy1):
            if x != ox0: put(im, x, y, K2)
    put(im, w // 2, 3, (255, 90, 40) if active else (90, 30, 20)); put(im, w // 2 - 1, 3, (255, 90, 40) if active else (90, 30, 20))
    return im


GEN.update({'base_side': g_base_side, 'rim': g_rim, 'mtank_side': g_mtank_side, 'mtank_top': g_mtank_top,
            'gauge': lambda w, h, frame=0: _gauge(w, h, frame, 0), 'gauge_on': lambda w, h, frame=0: _gauge(w, h, frame, 1),
            'heater': lambda w, h, frame=0: _heater(w, h, frame, 0), 'heater_on': lambda w, h, frame=0: _heater(w, h, frame, 1)})
FRAMES.update({'gauge_on': 4, 'heater_on': 5}); FRAMETIME.update({'gauge_on': 20, 'heater_on': 3})


# ===================== v6: tekstury Mekanism (MIT) ciete 9-slice z kafelkowaniem 1:1 =====================
MEKTEX = os.path.join(MEKJAR, 'assets/mekanism/textures/block/models/')
_SRC = {}


def _src(name):
    if name not in _SRC:
        _SRC[name] = Image.open(MEKTEX + name + '.png').convert('RGBA')
    return _SRC[name]


MK = {
    'miner_vent': ('digital_miner', (0, 0, 32, 12), (4, 4, 3, 3), 0),
    'miner_front': ('digital_miner', (0, 12, 32, 41), (3, 3, 6, 12), 0),
    'miner_band': ('digital_miner', (0, 30, 32, 41), (3, 3, 1, 1), 0),
    'miner_dark': ('digital_miner', (0, 41, 32, 53), (3, 3, 3, 3), 0),
    'miner_side': ('digital_miner', (32, 0, 44, 29), (2, 2, 5, 6), 0),
    'miner_slab': ('digital_miner', (44, 0, 59, 5), (4, 4, 1, 1), 0),
    'miner_slab_v': ('digital_miner', (44, 0, 59, 5), (4, 4, 1, 1), 1),
    'miner_plate': ('digital_miner', (32, 34, 64, 50), (8, 8, 3, 3), 0),
    'miner_under': ('digital_miner', (32, 49, 64, 64), (3, 3, 3, 3), 0),
    'beam_side': ('digital_miner_elements2', (0, 4, 8, 32), (1, 1, 2, 2), 0),
    'beam_edge': ('digital_miner_elements2', (8, 4, 12, 32), (1, 1, 2, 2), 0),
    'beam_side_h': ('digital_miner_elements2', (0, 4, 8, 32), (1, 1, 2, 2), 1),
    'beam_edge_h': ('digital_miner_elements2', (8, 4, 12, 32), (1, 1, 2, 2), 1),
    'beam_top': ('digital_miner_elements2', (0, 0, 8, 4), (1, 1, 1, 1), 0),
    'tank_body': ('chemical_tank', (0, 10, 20, 22), (1, 1, 3, 7), 0),
    'tank_top': ('chemical_tank', (0, 0, 10, 10), (3, 3, 3, 3), 0),
    'tank_dark': ('chemical_tank', (10, 0, 20, 10), (1, 1, 1, 1), 0),
    'cent_panel': ('isotopic_centrifuge', (10, 2, 20, 12), (2, 2, 2, 2), 0),
    'cent_cap': ('isotopic_centrifuge', (20, 0, 32, 13), (3, 3, 3, 3), 0),
}


def _axis_map(n, n0, a, b):
    """indeks w zrodle dla pozycji 0..n-1; a/b = marginesy staly lewy/prawy, srodek kafelkowany"""
    out = []
    if n0 - a - b <= 0:
        a = n0 // 2; b = n0 - a - 1
    mid = n0 - a - b
    if n < a + b:
        h = n // 2
        for i in range(n):
            out.append(i if i < h else n0 - (n - i))
        return out
    for i in range(n):
        if i < a:
            out.append(i)
        elif i >= n - b:
            out.append(n0 - (n - i))
        else:
            out.append(a + (i - a) % mid)
    return out


def g_mk(w, h, frame=0, p='miner_front'):
    src, (x0, y0, x1, y1), (l, r, t, b), rot = MK[p]
    sw = _src(src).crop((x0, y0, x1, y1))
    if rot:
        sw = sw.transpose(Image.Transpose.ROTATE_90)
    W0, H0 = sw.size
    xs = _axis_map(w, W0, l, r); ys = _axis_map(h, H0, t, b)
    im = Image.new('RGBA', (w, h), (32, 33, 36, 255))
    for y in range(h):
        for x in range(w):
            c = sw.getpixel((xs[x], ys[y]))
            if c[3] >= 128:
                im.putpixel((x, y), c[:3] + (255,))
    return im


GEN['mk'] = g_mk
