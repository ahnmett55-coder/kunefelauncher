#!/usr/bin/env python3
"""Kozmetik modelleri (cosmetics.json + cosmetics.png) ve yükleme ekranı görselini üretir."""
import json, math, os
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "..", "src", "client", "resources", "assets", "kunefemenu")

def P(x, y, z, w, h, d, color, pivot=(0, 0, 0), rot=(0, 0, 0)):
    return dict(x=x, y=y, z=z, w=w, h=h, d=d, color=color, pivot=list(pivot), rot=list(rot))

# attach: head | body, back: arkadan önizleme, glow: parlak, price: 0 = ücretsiz (c<=3), diğerleri kilitli
C = []
def add(name, attach, parts, back=False, glow=False):
    C.append(dict(name=name, attach=attach, back=back, glow=glow, parts=parts))

add("Uzun Şapka", "head", [
    P(-6, -9, -6, 12, 1, 12, "#151515"), P(-4, -17, -4, 8, 8, 8, "#1c1c1c"), P(-4.2, -10.5, -4.2, 8.4, 1.5, 8.4, "#9a9a9a")])
add("Aşçı Şapkası", "head", [
    P(-4.3, -11, -4.3, 8.6, 3, 8.6, "#e9e9e9"), P(-5, -16, -5, 10, 5.2, 10, "#fafafa")])
add("Altın Taç", "head", [
    P(-4.3, -11, -4.3, 8.6, 3, 8.6, "#f2b81c"),
    P(-4.3, -14, -4.3, 2, 3, 2, "#ffd34d"), P(2.3, -14, -4.3, 2, 3, 2, "#ffd34d"),
    P(-4.3, -14, 2.3, 2, 3, 2, "#ffd34d"), P(2.3, -14, 2.3, 2, 3, 2, "#ffd34d"),
    P(-1, -13.5, -4.3, 2, 2.5, 1, "#e0361e")])
add("Cadı Şapkası", "head", [
    P(-7, -9, -7, 14, 1, 14, "#2a2438"), P(-4.2, -10.5, -4.2, 8.4, 1.6, 8.4, "#7a3fb0"),
    P(-4, -14, -4, 8, 4.5, 8, "#322a44"), P(-3, -18, -3, 6, 4.5, 6, "#322a44"),
    P(-1.5, 0, -1.5, 3, 3.5, 3, "#322a44", pivot=(0, -21, 0), rot=(0, 0, 18))])
add("Şeytan Boynuzları", "head", [
    P(-4.4, -11, -1, 2, 3, 2, "#b3121c"), P(-4.9, -13.5, -0.6, 1.4, 2.6, 1.4, "#e0262f"),
    P(2.4, -11, -1, 2, 3, 2, "#b3121c"), P(3.5, -13.5, -0.6, 1.4, 2.6, 1.4, "#e0262f")])
add("Melek Halesi", "head", [
    P(-4, -14, -4, 8, 1, 1, "#ffe58a"), P(-4, -14, 3, 8, 1, 1, "#ffe58a"),
    P(-4, -14, -3, 1, 1, 6, "#ffe58a"), P(3, -14, -3, 1, 1, 6, "#ffe58a")], glow=True)
add("Kanatlar", "body", [
    P(0, 0, 0, 11, 2, 1, "#f2f2f2", pivot=(1.5, 2, 2.5), rot=(0, 30, 8)),
    P(0, 0, 0, 9, 2, 1, "#dedede", pivot=(1.5, 4.5, 2.5), rot=(0, 30, 2)),
    P(0, 0, 0, 7, 2, 1, "#c9c9c9", pivot=(1.5, 7, 2.5), rot=(0, 30, -4)),
    P(-11, 0, 0, 11, 2, 1, "#f2f2f2", pivot=(-1.5, 2, 2.5), rot=(0, -30, -8)),
    P(-9, 0, 0, 9, 2, 1, "#dedede", pivot=(-1.5, 4.5, 2.5), rot=(0, -30, -2)),
    P(-7, 0, 0, 7, 2, 1, "#c9c9c9", pivot=(-1.5, 7, 2.5), rot=(0, -30, 4))], back=True)
add("Sırt Çantası", "body", [
    P(-3.5, 1, 2.1, 7, 9, 4, "#7a4a21"), P(-3.6, 1, 2.1, 7.2, 3, 4.2, "#5e3817"),
    P(-0.8, 4, 6.2, 1.6, 2, 0.6, "#d9b04c")], back=True)
add("Pelerin", "body", [
    P(-4, 0, 0, 8, 15, 1, "#b01e2d", pivot=(0, 0, 2.2), rot=(7, 0, 0)),
    P(-4, 14.5, 0, 8, 1.2, 1.1, "#ffd24a", pivot=(0, 0, 2.2), rot=(7, 0, 0))], back=True)
add("Viking Kaskı", "head", [
    P(-4.6, -9.6, -4.6, 9.2, 3.6, 9.2, "#8d8f94"), P(-4.7, -7.3, -4.7, 9.4, 1.2, 9.4, "#5d5f64"),
    P(-6.8, -9, -1, 2.4, 2, 2, "#f1e6c8"), P(-7.8, -11.4, -0.8, 1.6, 3, 1.6, "#f1e6c8"),
    P(4.4, -9, -1, 2.4, 2, 2, "#f1e6c8"), P(6.2, -11.4, -0.8, 1.6, 3, 1.6, "#f1e6c8")])

def wings(name, c1, c2, c3, big=1.0, tilt=30):
    parts = []
    for side in (1, -1):
        for k, (w, col) in enumerate(((11 * big, c1), (9 * big, c2), (7 * big, c3))):
            piv = (1.5 * side, 2 + 2.5 * k, 2.5)
            ang = (0, tilt * side, (8 - 6 * k) * side)
            x0 = 0 if side == 1 else -w
            parts.append(P(x0, 0, 0, w, 2, 1, col, pivot=piv, rot=ang))
    add(name, "body", parts, back=True)

add("Bere", "head", [
    P(-4.4, -10.5, -4.4, 8.8, 2, 8.8, "#2457a6"), P(-4, -12.5, -4, 8, 2.5, 8, "#2f6fd0"), P(-1, -14.5, -1, 2, 2, 2, "#e9e9e9")])
add("Kovboy Şapkası", "head", [
    P(-8, -9, -8, 16, 1, 16, "#8a5a24"), P(-4.5, -13, -4.5, 9, 4.5, 9, "#a8702c"), P(-4.6, -10.2, -4.6, 9.2, 1.2, 9.2, "#3a2410"),
    P(-1, -10.4, -4.8, 2, 1.6, 0.6, "#f2c230")])
add("Baret", "head", [
    P(-4.6, -12, -4.6, 9.2, 3.2, 9.2, "#f2c21c"), P(-5.4, -9.4, -5.4, 10.8, 1, 10.8, "#d9a912"), P(-1, -13.4, -4.6, 2, 1.4, 9.2, "#f6d44a")])
wings("Peri Kanadı", "#ff9ac8", "#f46fae", "#d9468f", 0.9, 28)
wings("Ejder Kanadı", "#c0222d", "#9a1620", "#5e0d14", 1.25, 36)
wings("Altın Kanat", "#ffd34d", "#f2b81c", "#c9890e", 1.15, 32)

# ---- v3.0 ek kozmetikler
for nm, a, b, c, big, tilt in [
    ("Ametist Kanat", "#e58ad8", "#c45bc0", "#8f3a94", 1.0, 30), ("Gece Kanadı", "#3a3f7a", "#272b5c", "#15183a", 1.15, 34),
    ("Zümrüt Kanat", "#5fe08a", "#36b862", "#1f8a45", 1.0, 28), ("Buz Kanadı", "#bfeaff", "#8fd3f2", "#5bb0dc", 1.1, 30),
    ("Lav Kanadı", "#ff8a2a", "#e0561a", "#a3300f", 1.2, 36), ("Okyanus Kanadı", "#3aa6ff", "#1f7fd6", "#12559c", 1.0, 30),
    ("Gün Batımı Kanadı", "#ffb066", "#f0708a", "#a04fb5", 1.1, 32), ("Gölge Kanadı", "#2b2b33", "#1c1c22", "#0f0f13", 1.3, 38),
    ("Gökkuşağı Kanadı", "#ff5a5a", "#ffd34d", "#5aa8ff", 1.15, 30), ("Kristal Kanat", "#d9f7ff", "#a8e8ff", "#7ad0f5", 0.9, 26)]:
    wings(nm, a, b, c, big, tilt)

def hat(name, parts, glow=False):
    add(name, "head", parts, glow=glow)

hat("Silindir Şapka", [P(-6, -9, -6, 12, 1, 12, "#1a1a20"), P(-4, -16, -4, 8, 7, 8, "#24242c"), P(-4.1, -11, -4.1, 8.2, 1.6, 8.2, "#b01e2d")])
hat("Kasket", [P(-4.4, -10.4, -4.4, 8.8, 2.6, 8.8, "#2a6fd6"), P(-4.4, -8.4, -8.2, 8.8, 0.9, 4, "#1b4b99")])
hat("Mezuniyet Kepi", [P(-4.4, -10.6, -4.4, 8.8, 2, 8.8, "#1a1a20"), P(-6.5, -12.6, -6.5, 13, 0.9, 13, "#24242c"), P(5.5, -12, -0.5, 0.6, 4, 0.6, "#f2c230")])
hat("Kürk Kalpak", [P(-5, -11, -5, 10, 4.5, 10, "#8a6a4a"), P(-5.3, -8, -5.3, 10.6, 1.4, 10.6, "#6a4d33")])
hat("Okçu Şapkası", [P(-4.4, -10.5, -4.4, 8.8, 2.6, 8.8, "#2f7d3a"), P(-4.4, -8.6, -7, 8.8, 0.8, 3, "#256030"), P(3, -14, -2, 0.6, 5, 0.6, "#e0262f")])
hat("Tenekelik", [P(-5.2, -12, -5.2, 10.4, 4.5, 10.4, "#8f9097"), P(-4.6, -12.3, -4.6, 9.2, 0.4, 9.2, "#3a3a40")])
hat("Gezgin Şapkası", [P(-7, -9, -7, 14, 0.8, 14, "#44308a"), P(-4.2, -13, -4.2, 8.4, 4, 8.4, "#5a3fb0"), P(-4.3, -10, -4.3, 8.6, 1.3, 8.6, "#f2c230")])
hat("Tavşan Kulakları", [P(-3.5, -20, -1, 2, 10, 2, "#f4f4f4", pivot=(0, -10, 0), rot=(0, 0, 8)), P(1.5, -20, -1, 2, 10, 2, "#f4f4f4", pivot=(0, -10, 0), rot=(0, 0, -8)), P(-3, -17, -0.6, 1, 6, 1, "#ff9ac8", pivot=(0, -10, 0), rot=(0, 0, 8)), P(2, -17, -0.6, 1, 6, 1, "#ff9ac8", pivot=(0, -10, 0), rot=(0, 0, -8))])
hat("Kedi Kulakları", [P(-4.2, -12, -1, 2.6, 3, 2, "#222222"), P(1.6, -12, -1, 2.6, 3, 2, "#222222"), P(-3.6, -11.4, -0.6, 1.4, 1.8, 1, "#ff9ac8"), P(2.2, -11.4, -0.6, 1.4, 1.8, 1, "#ff9ac8")])
hat("Ördek", [P(-3, -12.5, -3, 6, 4.5, 6, "#ffd21c"), P(-1.5, -10, -6.5, 3, 1.4, 3.5, "#ff8a1a"), P(-2, -11.6, -4, 1, 1, 1, "#111111"), P(1, -11.6, -4, 1, 1, 1, "#111111")])
hat("Pipo", [P(-4.6, -10, -4.6, 9.2, 1.6, 9.2, "#7a5a3a"), P(-1, -13.5, -1, 2, 4, 2, "#5a3f26"), P(-1.6, -14.5, -1.6, 3.2, 1.2, 3.2, "#3a2a1a")])
hat("Taç Yıldız", [P(-4.3, -11, -4.3, 8.6, 2.5, 8.6, "#c0c0d0"), P(-0.8, -15, -0.8, 1.6, 4, 1.6, "#ffe58a"), P(-2.5, -13.2, -0.8, 5, 1.2, 1.6, "#ffe58a")], glow=True)
hat("Kristal Taç", [P(-4.3, -11, -4.3, 8.6, 2.2, 8.6, "#6ad5ff"), P(-3.5, -15.5, -3.5, 1.8, 4.5, 1.8, "#a8ecff"), P(1.7, -15.5, -3.5, 1.8, 4.5, 1.8, "#a8ecff"), P(-0.9, -17, -0.9, 1.8, 6, 1.8, "#d9f7ff")], glow=True)
hat("Ateş Halkası", [P(-4.2, -13, -4.2, 8.4, 1.4, 1.4, "#ff8a2a"), P(-4.2, -13, 2.8, 8.4, 1.4, 1.4, "#ff8a2a"), P(-4.2, -13, -2.8, 1.4, 1.4, 5.6, "#ff5a1a"), P(2.8, -13, -2.8, 1.4, 1.4, 5.6, "#ff5a1a")], glow=True)
hat("Tilki Kulakları", [P(-4.4, -12.5, -1, 3, 4, 2, "#ff7a1a"), P(1.4, -12.5, -1, 3, 4, 2, "#ff7a1a"), P(-3.6, -11.5, -0.6, 1.4, 2, 1, "#fff2e0"), P(2.2, -11.5, -0.6, 1.4, 2, 1, "#fff2e0")])
add("Kalkan", "body", [P(-3.5, 1, 2.1, 7, 9, 1.4, "#8a8f98"), P(-3, 1.5, 3.4, 6, 8, 0.5, "#b01e2d"), P(-0.6, 3, 3.9, 1.2, 5, 0.4, "#ffd24a")], back=True)
add("Kılıç Sırtta", "body", [P(-0.6, -4, 2.2, 1.2, 14, 0.8, "#c9d2dc", pivot=(0, 5, 0), rot=(0, 0, 40)), P(-2, 6.2, 2.1, 4, 0.9, 1, "#5d4630", pivot=(0, 5, 0), rot=(0, 0, 40))], back=True)
add("Jetpack", "body", [P(-4.5, 1, 2.2, 3.8, 8, 3.2, "#6b7078"), P(0.7, 1, 2.2, 3.8, 8, 3.2, "#6b7078"), P(-3.8, 9, 2.6, 2.4, 1.6, 2.4, "#ff8a2a"), P(1.4, 9, 2.6, 2.4, 1.6, 2.4, "#ff8a2a")], back=True, glow=True)
add("Mor Pelerin", "body", [P(-4, 0, 0, 8, 15, 1, "#6a2fb0", pivot=(0, 0, 2.2), rot=(7, 0, 0)), P(-4, 14.5, 0, 8, 1.2, 1.1, "#f2c230", pivot=(0, 0, 2.2), rot=(7, 0, 0))], back=True)
add("Mavi Pelerin", "body", [P(-4, 0, 0, 8, 15, 1, "#1f6fd6", pivot=(0, 0, 2.2), rot=(7, 0, 0)), P(-4, 14.5, 0, 8, 1.2, 1.1, "#e9e9e9", pivot=(0, 0, 2.2), rot=(7, 0, 0))], back=True)
add("Siyah Pelerin", "body", [P(-4, 0, 0, 8, 15, 1, "#17171c", pivot=(0, 0, 2.2), rot=(7, 0, 0)), P(-4, 14.5, 0, 8, 1.2, 1.1, "#b01e2d", pivot=(0, 0, 2.2), rot=(7, 0, 0))], back=True)

def shade(hexc, f):
    h = hexc.lstrip("#")
    r, g, b = int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16)
    return (min(255, int(r * f)), min(255, int(g * f)), min(255, int(b * f)), 255)

# --- doku atlası (shelf packer)
SIZE = 256
img = Image.new("RGBA", (SIZE, SIZE), (255, 0, 255, 255))
dr = ImageDraw.Draw(img)
cx = cy = rowh = 0
for c in C:
    for p in c["parts"]:
        w, h, d = math.ceil(p["w"]), math.ceil(p["h"]), math.ceil(p["d"])
        rw, rh = 2 * d + 2 * w + 1, d + h + 1
        if cx + rw > SIZE:
            cx, cy, rowh = 0, cy + rowh, 0
        assert cy + rh <= SIZE, "atlas dolu"
        p["u"], p["v"] = cx, cy
        col = p["color"]
        faces = [
            ((cx + d, cy, w, d), 1.18), ((cx + d + w, cy, w, d), 0.62),
            ((cx, cy + d, d, h), 0.82), ((cx + d, cy + d, w, h), 1.0),
            ((cx + d + w, cy + d, d, h), 0.82), ((cx + 2 * d + w, cy + d, w, h), 0.9)]
        for (fx, fy, fw, fh), f in faces:
            dr.rectangle([fx, fy, fx + fw, fy + fh], fill=shade(col, f))
        cx += rw
        rowh = max(rowh, rh)
img.save(os.path.join(OUT, "textures", "cosmetic.png")) if os.path.isdir(os.path.join(OUT, "textures")) else None
os.makedirs(os.path.join(OUT, "textures"), exist_ok=True)
img.save(os.path.join(OUT, "textures", "cosmetic.png"))

# --- kozmetik ikonları (karaktersiz önizleme): kutuların basit 3B izdüşümü
def rot_mat(rx, ry, rz):
    rx, ry, rz = map(math.radians, (rx, ry, rz))
    def mm(a, b): return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
    X = [[1, 0, 0], [0, math.cos(rx), -math.sin(rx)], [0, math.sin(rx), math.cos(rx)]]
    Y = [[math.cos(ry), 0, math.sin(ry)], [0, 1, 0], [-math.sin(ry), 0, math.cos(ry)]]
    Z = [[math.cos(rz), -math.sin(rz), 0], [math.sin(rz), math.cos(rz), 0], [0, 0, 1]]
    return mm(Z, mm(Y, X))
def app(m, v): return [sum(m[i][k] * v[k] for k in range(3)) for i in range(3)]

def render_icon(c, size=128):
    SS = 4
    view = rot_mat(-18, 205 if c["back"] else 28, 0)
    faces = []
    for p in c["parts"]:
        x, y, z, w, h, d = p["x"], p["y"], p["z"], p["w"], p["h"], p["d"]
        R = rot_mat(*p["rot"])
        V = [(x + a * w, y + b * h, z + e * d) for a in (0, 1) for b in (0, 1) for e in (0, 1)]
        W3 = []
        for v in V:
            r = app(R, v)
            r = [r[i] + p["pivot"][i] for i in range(3)]
            W3.append(app(view, r))
        idx = lambda a, b, e: a * 4 + b * 2 + e
        quads = [([idx(0,0,0), idx(0,1,0), idx(0,1,1), idx(0,0,1)], 0.8), ([idx(1,0,0), idx(1,1,0), idx(1,1,1), idx(1,0,1)], 0.8),
                 ([idx(0,0,0), idx(1,0,0), idx(1,0,1), idx(0,0,1)], 1.2), ([idx(0,1,0), idx(1,1,0), idx(1,1,1), idx(0,1,1)], 0.6),
                 ([idx(0,0,0), idx(1,0,0), idx(1,1,0), idx(0,1,0)], 0.95), ([idx(0,0,1), idx(1,0,1), idx(1,1,1), idx(0,1,1)], 1.0)]
        for q, f in quads:
            pts = [W3[i] for i in q]
            depth = sum(pt[2] for pt in pts) / 4
            faces.append((depth, [(pt[0], pt[1]) for pt in pts], shade(p["color"], f)))
    xs = [pt[0] for _, ps, _ in faces for pt in ps]; ys = [pt[1] for _, ps, _ in faces for pt in ps]
    minx, maxx, miny, maxy = min(xs), max(xs), min(ys), max(ys)
    sc = size * SS * 0.78 / max(maxx - minx, maxy - miny, 1e-3)
    ox = size * SS / 2 - (minx + maxx) / 2 * sc; oy = size * SS / 2 - (miny + maxy) / 2 * sc
    im = Image.new("RGBA", (size * SS, size * SS), (0, 0, 0, 0))
    d2 = ImageDraw.Draw(im)
    for depth, ps, col in sorted(faces, key=lambda t: t[0], reverse=True):
        d2.polygon([(a * sc + ox, b * sc + oy) for a, b in ps], fill=col, outline=shade("#000000", 1))
    return im.resize((size, size), Image.LANCZOS)

os.makedirs(os.path.join(OUT, "textures", "icon"), exist_ok=True)
for i, c in enumerate(C, 1):
    render_icon(c).save(os.path.join(OUT, "textures", "icon", "c%d.png" % i))

for c in C:
    for p in c["parts"]:
        del p["color"]
with open(os.path.join(OUT, "cosmetics.json"), "w", encoding="utf-8") as f:
    json.dump(dict(texture=SIZE, items=C), f, ensure_ascii=False)

# --- yükleme ekranı (1600x900 tasarım)
W, H = 1600, 900
bg = Image.new("RGBA", (W, H), (18, 14, 11, 255))
d = ImageDraw.Draw(bg)
def font(sz, bold=True):
    return ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf" if bold else "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf", sz)
ORANGE, TXT, MUT = (255, 122, 26, 255), (241, 232, 216, 255), (154, 141, 123, 255)
logo = Image.open(os.path.join(HERE, "logo.png")).convert("RGBA")
logo.thumbnail((200, 200))
bg.alpha_composite(logo, (W // 2 - logo.width // 2, 60))
t = "KÜNEFECRAFT"
tw = d.textlength(t, font=font(30))
d.text((W // 2 - tw / 2, 270), t, font=font(30), fill=ORANGE)
def column(x, title, lines):
    d.line([(x, 340), (x + 640, 340)], fill=ORANGE, width=2)
    d.text((x, 360), title, font=font(30), fill=ORANGE)
    y = 410
    for ln in lines:
        d.rectangle([x, y + 9, x + 8, y + 17], fill=ORANGE)
        d.text((x + 22, y), ln, font=font(21, False), fill=TXT)
        y += 36
column(150, "BU SÜRÜMDE", [
    "Yeni ESC menüsü ve kartlı Künefe Menü.",
    "Model kozmetikler: şapka, kanat, pelerin.",
    "Kozmetikleri KünefeLauncher'lı herkes görür.",
    "Emoteler: Y tuşu, herkes görür.",
    "FPS modu ve akıllı kozmetik azaltma.",
    "Yakınlaştırma, koşu kilidi, vuruş kutuları.",
    "Zaman ve hava durumu değiştirici.",
    "Arkadaşına tek tıkla katıl.",
    "Sağ Shift ile Künefe Menü her yerde.",
    "Sunucuya otomatik giriş ve otomatik login."])
column(810, "İPUCU", [
    "Kozmetiği almadan önce menüde dene.",
    "Sağ Shift: Künefe Menü'yü açar.",
    "Y: emote menüsü.",
    "C: yakınlaştırma (basılı tut).",
    "El pozisyonu açılınca büyük tutuş olur.",
    "Oyun kasıyorsa Performans > FPS Modu.",
    "HUD'u 'HUD Düzeni'nde sürükle.",
    "Skin Mağazası'ndan istediğin skini al."])
t2 = "Oyun hazırlanıyor..."
tw2 = d.textlength(t2, font=font(26))
d.text((W // 2 - tw2 / 2, 770), t2, font=font(26), fill=TXT)
bg.save(os.path.join(OUT, "textures", "loading.png"))
print("ok", len(C), "kozmetik")
