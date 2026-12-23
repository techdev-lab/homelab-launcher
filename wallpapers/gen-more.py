"""More bundled wallpapers (1920x1080 JPEG masters): kids 07-12, serene 11-16, homelab 07-12 and the Islamic set 01-06.

Everything is drawn from code: no photos, no third-party images, no people or faces, no lettering in the Islamic set.
Needs Pillow only. Usage: python wallpapers/gen-more.py [set ...]   (writes into wallpapers/<set>/)
Then run python wallpapers/to-webp.py. Seeds are fixed per picture, so adding one never changes the others.
"""
import math
import random
import sys
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw, ImageFilter

W, H = 1920, 1080
S = 2  # supersampling for smooth edges
HERE = Path(__file__).resolve().parent


def pt(x, y):
    return (x * S, y * S)


class Canvas:
    def __init__(self, stops):
        """A vertical gradient from [(pos, (r, g, b)), ...]."""
        column = Image.new("RGB", (1, H))
        for y in range(H):
            t = y / (H - 1)
            for (p0, c0), (p1, c1) in zip(stops, stops[1:]):
                if p0 <= t <= p1:
                    k = (t - p0) / ((p1 - p0) or 1)
                    column.putpixel((0, y), tuple(round(a + (b - a) * k) for a, b in zip(c0, c1)))
                    break
        self.im = column.resize((W * S, H * S))
        self.d = ImageDraw.Draw(self.im, "RGBA")

    def circle(self, x, y, r, fill):
        self.d.ellipse([pt(x - r, y - r), pt(x + r, y + r)], fill=fill)

    def ellipse(self, x0, y0, x1, y1, fill=None, outline=None, width=1):
        self.d.ellipse([pt(x0, y0), pt(x1, y1)], fill=fill, outline=outline, width=width * S)

    def rect(self, x0, y0, x1, y1, fill, radius=0):
        self.d.rounded_rectangle([pt(x0, y0), pt(x1, y1)], radius=radius * S, fill=fill)

    def poly(self, points, fill):
        self.d.polygon([pt(x, y) for x, y in points], fill=fill)

    def line(self, points, fill, width):
        self.d.line([pt(x, y) for x, y in points], fill=fill, width=int(width * S), joint="curve")

    def glow(self, x, y, r, color, strength):
        r = int(r)
        g = ImageChops.invert(Image.radial_gradient("L")).resize((2 * r * S, 2 * r * S))
        # radial_gradient reaches 255 at the corners; shift so the light ends inside the circle
        g = g.point(lambda v: int(max(0, v - 75) / 180 * 255 * strength))
        self.im.paste(Image.new("RGB", g.size, color), (int((x - r) * S), int((y - r) * S)), g)
        self.d = ImageDraw.Draw(self.im, "RGBA")

    def stars(self, rng, n, bottom, alpha=200):
        for _ in range(n):
            self.circle(rng.uniform(0, W), rng.uniform(0, bottom), rng.choice((0.8, 1.0, 1.3, 2.0)),
                        (255, 248, 225, int(rng.uniform(70, alpha))))

    def crescent(self, x, y, r, color=(250, 230, 170)):
        self.glow(x, y, r * 4, color, 0.22)
        mask = Image.new("L", self.im.size, 0)
        m = ImageDraw.Draw(mask)
        m.ellipse([pt(x - r, y - r), pt(x + r, y + r)], fill=255)
        m.ellipse([pt(x - r * 0.45, y - r * 1.12), pt(x + r * 1.45, y + r * 0.72)], fill=0)
        self.im.paste(Image.new("RGB", self.im.size, color), (0, 0), mask)
        self.d = ImageDraw.Draw(self.im, "RGBA")

    def hill(self, base, amp, freq, phase, fill):
        points = [(x, base + math.sin(x / W * freq * math.tau + phase) * amp
                   + math.sin(x / W * freq * 2.3 * math.tau + phase * 2) * amp * 0.3) for x in range(0, W + 1, 12)]
        self.poly(points + [(W, H), (0, H)], fill)
        return points

    def done(self):
        return self.im.resize((W, H), Image.LANCZOS)


def star8(c, x, y, r, fill=None, outline=None, width=2):
    """The eight-point star: two squares, drawn as one 16-corner outline."""
    pts = []
    for i in range(16):
        rad = r if i % 2 == 0 else r * 0.7654
        a = i * math.pi / 8
        pts.append((x + math.cos(a) * rad, y + math.sin(a) * rad))
    if fill:
        c.poly(pts, fill)
    if outline:
        c.line(pts + pts[:2], outline, width)


def star5(c, x, y, r, fill):
    c.poly([(x + math.cos(-math.pi / 2 + i * math.pi / 5) * (r if i % 2 == 0 else r * 0.45),
             y + math.sin(-math.pi / 2 + i * math.pi / 5) * (r if i % 2 == 0 else r * 0.45)) for i in range(10)], fill)


def cloud(c, x, y, s, fill):
    for dx, dy, r in ((-60, 10, 38), (-20, -12, 52), (32, -4, 44), (68, 14, 30)):
        c.circle(x + dx * s, y + dy * s, r * s, fill)
    c.rect(x - 92 * s, y + 12 * s, x + 94 * s, y + 46 * s, fill, int(17 * s))


# ---- kids ------------------------------------------------------------------------------------------

def toy_train(c, rng):
    c.glow(1500, 250, 420, (255, 235, 150), 0.7)
    c.circle(1500, 250, 80, (255, 226, 110))
    for x, y, s in ((260, 190, 1.2), (780, 120, 0.9), (1120, 300, 0.7)):
        cloud(c, x, y, s, (255, 255, 255, 200))
    c.hill(640, 70, 1.3, 1.0, (86, 160, 140))
    c.hill(760, 50, 1.8, 3.0, (58, 130, 112))
    c.rect(0, 880, W, H, (40, 92, 78))
    c.rect(0, 905, W, 915, (185, 180, 190))
    for x in range(10, W, 60):
        c.rect(x, 915, x + 26, 932, (110, 74, 60))
    for i, col in enumerate(((235, 86, 92), (250, 186, 60), (80, 150, 230), (170, 110, 220))):
        x = 330 + i * 270
        top = 700 if i == 3 else 750
        c.rect(x, top, x + 240, 870, col, 22)
        c.rect(x + 240, 830, x + 270, 845, (60, 60, 80))
        if i == 3:
            c.rect(x - 8, 685, x + 250, 712, (110, 70, 160), 10)
            c.rect(x + 170, 610, x + 212, 700, (110, 70, 160), 8)
            for k, (dx, dy, r) in enumerate(((200, 560, 34), (260, 500, 46), (340, 440, 56))):
                c.circle(x + dx, dy, r, (255, 255, 255, 190 - k * 40))
        for wx in (x + 30, x + 135):
            c.rect(wx, top + 24, wx + 75, top + 74, (255, 244, 205), 10)
        for wx in (x + 55, x + 185):
            c.circle(wx, 875, 34, (45, 42, 66))
            c.circle(wx, 875, 12, (245, 220, 120))


def kite_day(c, rng):
    for x, y, s in ((300, 250, 1.5), (1620, 180, 1.1), (1000, 560, 0.8)):
        cloud(c, x, y, s, (255, 255, 255, 170))
    for x, y, r, a, b in ((520, 330, 130, (240, 80, 100), (255, 190, 70)), (1180, 230, 100, (120, 90, 220), (90, 210, 200)),
                          (1530, 470, 82, (70, 180, 100), (255, 225, 90))):
        c.poly([(x, y - r), (x + r * 0.7, y), (x, y)], a)
        c.poly([(x, y - r), (x - r * 0.7, y), (x, y)], b)
        c.poly([(x, y + r * 1.3), (x + r * 0.7, y), (x, y)], b)
        c.poly([(x, y + r * 1.3), (x - r * 0.7, y), (x, y)], a)
        tail = [(x + math.sin(i / 3) * 34 + i * 3, y + r * 1.3 + i * 13) for i in range(26)]
        c.line(tail, (80, 60, 90), 3)
        for i in range(4, 26, 6):
            tx, ty = tail[i]
            c.poly([(tx - 18, ty - 10), (tx, ty), (tx - 18, ty + 10)], a)
            c.poly([(tx + 18, ty - 10), (tx, ty), (tx + 18, ty + 10)], a)
    c.hill(880, 45, 1.2, 0.5, (90, 170, 100))
    c.hill(960, 30, 2.0, 2.5, (60, 130, 84))


def butterfly_meadow(c, rng):
    c.glow(960, 360, 800, (255, 225, 190), 0.5)
    c.hill(760, 55, 1.4, 2.0, (92, 150, 108))
    c.hill(880, 40, 2.1, 0.3, (54, 112, 86))
    colors = ((255, 120, 150), (255, 205, 80), (170, 130, 250), (255, 150, 90), (255, 250, 240))
    for _ in range(70):
        x, y, col = rng.uniform(20, W - 20), rng.uniform(820, 1040), rng.choice(colors)
        c.line([(x, y), (x + 4, y + 60)], (40, 90, 60), 4)
        for k in range(6):
            c.circle(x + math.cos(k * math.tau / 6) * 15, y + math.sin(k * math.tau / 6) * 15, 11, col)
        c.circle(x, y, 9, (255, 230, 120))
    for x, y, s, col, inner in ((380, 380, 1.3, (255, 120, 170), (255, 210, 90)), (1420, 300, 1.0, (100, 180, 255), (190, 240, 255)),
                                (960, 560, 0.75, (255, 170, 70), (255, 235, 150)), (1680, 620, 0.6, (180, 130, 255), (235, 210, 255))):
        for side in (-1, 1):
            c.circle(x + side * 62 * s, y - 34 * s, 62 * s, col)
            c.circle(x + side * 46 * s, y + 46 * s, 44 * s, col)
            c.circle(x + side * 66 * s, y - 36 * s, 30 * s, inner)
            c.line([(x, y - 60 * s), (x + side * 34 * s, y - 112 * s)], (70, 45, 80), 5 * s)
            c.circle(x + side * 34 * s, y - 112 * s, 7 * s, (70, 45, 80))
        c.rect(x - 11 * s, y - 66 * s, x + 11 * s, y + 76 * s, (70, 45, 80), int(11 * s))


def hot_air(c, rng):
    c.glow(400, 800, 900, (255, 190, 130), 0.45)
    for x, y, s in ((200, 640, 1.3), (1300, 160, 1.0), (1700, 700, 1.4)):
        cloud(c, x, y, s, (255, 240, 235, 150))
    for x, y, r, a, b in ((470, 330, 170, (230, 80, 100), (255, 200, 90)), (1080, 450, 125, (70, 140, 220), (245, 245, 250)),
                          (1540, 300, 150, (130, 90, 200), (90, 200, 180)), (830, 190, 62, (250, 150, 60), (255, 230, 140))):
        c.circle(x, y, r, a)
        c.poly([(x - r * 0.87, y + r * 0.5), (x + r * 0.87, y + r * 0.5), (x + r * 0.22, y + r * 1.45),
                (x - r * 0.22, y + r * 1.45)], a)
        c.ellipse(x - r * 0.55, y - r, x + r * 0.55, y + r, fill=b)
        c.poly([(x - r * 0.48, y + r * 0.5), (x + r * 0.48, y + r * 0.5), (x + r * 0.12, y + r * 1.45),
                (x - r * 0.12, y + r * 1.45)], b)
        c.ellipse(x - r * 0.18, y - r, x + r * 0.18, y + r, fill=a)
        for dx in (-0.2, 0.2):
            c.line([(x + r * dx, y + r * 1.45), (x + r * dx * 0.9, y + r * 1.75)], (90, 60, 60), 3)
        c.rect(x - r * 0.24, y + r * 1.72, x + r * 0.24, y + r * 2.02, (150, 100, 66), int(r * 0.06))
    c.hill(930, 40, 1.5, 1.2, (70, 105, 130))
    c.hill(1000, 25, 2.4, 4.0, (48, 76, 104))


def snowy_village(c, rng):
    c.stars(rng, 220, 650)
    c.crescent(1600, 190, 60, (255, 242, 200))
    c.hill(720, 60, 1.2, 4.0, (140, 160, 205))
    for x, w, h, col in ((170, 230, 190, (205, 80, 95)), (470, 190, 240, (80, 120, 190)), (760, 260, 170, (225, 160, 70)),
                         (1150, 200, 220, (130, 95, 170)), (1470, 250, 180, (70, 150, 135))):
        base = 870
        c.rect(x, base - h, x + w, base, col)
        c.poly([(x - 30, base - h), (x + w / 2, base - h - 115), (x + w + 30, base - h)], (240, 245, 255))
        for wx in (x + 30, x + w - 80):
            c.glow(wx + 25, base - h + 70, 75, (255, 210, 110), 0.5)
            c.rect(wx, base - h + 45, wx + 50, base - h + 100, (255, 222, 130), 6)
        c.rect(x + w / 2 - 28, base - 70, x + w / 2 + 28, base, (90, 60, 70), 14)
    c.hill(875, 18, 1.8, 0.8, (222, 232, 250))
    for x in (80, 700, 1060, 1800):
        for i in range(3):
            c.poly([(x - 70 + i * 14, 900 - i * 55), (x, 790 - i * 55), (x + 70 - i * 14, 900 - i * 55)], (38, 100, 94))
    for _ in range(240):
        c.circle(rng.uniform(0, W), rng.uniform(0, H), rng.uniform(1.5, 4.5), (255, 255, 255, 170))


def mushroom_forest(c, rng):
    for i in range(18):
        x = i * 115 + rng.uniform(-30, 30)
        c.rect(x, 0, x + rng.uniform(24, 54), 900, (30, 62, 84, 130))
    c.glow(960, 640, 800, (90, 200, 180), 0.35)
    c.hill(870, 30, 1.7, 1.0, (30, 80, 76))
    for x, s, col in ((300, 1.5, (232, 82, 100)), (660, 0.8, (250, 170, 70)), (1270, 1.1, (150, 110, 225)),
                      (1620, 1.6, (240, 110, 150)), (960, 0.55, (80, 170, 230))):
        c.glow(x, 900 - 200 * s, 260 * s, col, 0.3)
        c.rect(x - 38 * s, 900 - 190 * s, x + 38 * s, 920, (245, 230, 205), int(34 * s))
        cap = [(x + math.cos(a) * 170 * s, 900 - 170 * s + math.sin(a) * 140 * s)
               for a in (math.pi + i * math.pi / 40 for i in range(41))]
        c.poly(cap, col)
        for dx, dy, r in ((-90, -55, 22), (0, -102, 28), (82, -52, 20), (-20, -36, 13)):
            c.circle(x + dx * s, 900 - 170 * s + dy * s, r * s, (255, 245, 235))
    c.hill(980, 22, 2.6, 2.0, (18, 54, 54))
    for _ in range(90):
        x, y = rng.uniform(0, W), rng.uniform(150, 900)
        c.glow(x, y, 14, (255, 240, 130), 0.8)
        c.circle(x, y, 2.5, (255, 250, 190))


# ---- serene ----------------------------------------------------------------------------------------

def reflect(c, horizon, dim=0.55):
    """Mirrors what is above the horizon into the water below it."""
    img = c.im
    top = img.crop((0, (horizon - (H - horizon)) * S, W * S, horizon * S)).transpose(Image.FLIP_TOP_BOTTOM)
    top = Image.blend(Image.new("RGB", top.size, (6, 14, 26)), top.filter(ImageFilter.GaussianBlur(5)), dim)
    img.paste(top, (0, horizon * S))
    c.d = ImageDraw.Draw(img, "RGBA")


def mountain_lake(c, rng):
    c.glow(1250, 560, 700, (220, 150, 120), 0.45)
    for base, col, peaks in ((600, (74, 82, 112), 5), (660, (44, 54, 82), 4), (700, (26, 36, 58), 7)):
        pts = [(0, 700)]
        for i in range(peaks * 2 + 1):
            x = i * W / (peaks * 2)
            pts.append((x, base - rng.uniform(100, 210) if i % 2 else base - rng.uniform(0, 45)))
        c.poly(pts + [(W, 700)], col)
    reflect(c, 700)
    for _ in range(60):
        x, y = rng.uniform(0, W), rng.uniform(715, 1060)
        c.line([(x, y), (x + rng.uniform(30, 150), y)], (170, 180, 210, 34), 2)


def reeds(c, rng):
    c.glow(620, 520, 650, (190, 200, 170), 0.4)
    c.circle(620, 480, 90, (214, 214, 188))
    for layer, col in ((0, (52, 80, 82, 170)), (1, (26, 50, 56, 230)), (2, (12, 28, 34, 255))):
        for _ in range(60 + layer * 20):
            x = rng.choice((rng.uniform(0, 560), rng.uniform(1150, W), rng.uniform(0, W) if layer == 2 else rng.uniform(1300, W)))
            h = rng.uniform(160, 560) * (1 - layer * 0.18)
            bend = rng.uniform(-60, 60)
            stem = [(x + bend * (t / 8) ** 2, H - h * t / 8) for t in range(9)]
            c.line(stem, col, 4)
            if rng.random() < 0.3:
                tx, ty = stem[-1]
                c.ellipse(tx - 7, ty - 4, tx + 7, ty + 52, fill=col)


def lanterns_water(c, rng):
    c.stars(rng, 160, 420, 150)
    c.hill(640, 30, 1.1, 2.0, (14, 24, 46))
    c.rect(0, 670, W, H, (10, 22, 44))
    spots = [(rng.uniform(80, W - 80), rng.uniform(110, 560), rng.uniform(0.35, 1.0)) for _ in range(22)]
    for x, y, s in spots:
        c.glow(x, y, 90 * s, (255, 170, 80), 0.45)
        c.poly([(x - 22 * s, y - 30 * s), (x + 22 * s, y - 30 * s), (x + 16 * s, y + 26 * s), (x - 16 * s, y + 26 * s)],
               (246, 184, 100, 235))
        for k in range(8):
            yy = 720 + (600 - y) * 0.6 + k * 11
            half = (20 - k * 2) * s
            c.line([(x - half, yy), (x + half, yy)], (246, 184, 100, int(120 - k * 13)), 3)


def blossom(c, rng):
    c.glow(1350, 400, 700, (240, 200, 210), 0.3)

    def branch(x, y, angle, length, width):
        x2, y2 = x + math.cos(angle) * length, y + math.sin(angle) * length
        c.line([(x, y), (x2, y2)], (40, 30, 42), width)
        if width < 6:
            for _ in range(7):
                bx, by = x2 + rng.uniform(-45, 45), y2 + rng.uniform(-40, 40)
                col = rng.choice(((232, 180, 196), (214, 150, 176), (242, 214, 222)))
                for k in range(5):
                    c.circle(bx + math.cos(k * math.tau / 5) * 8, by + math.sin(k * math.tau / 5) * 8, 7.5, col)
                c.circle(bx, by, 4, (240, 214, 150))
        elif length > 40:
            for turn in (-0.5, 0.35):
                branch(x2, y2, angle + turn + rng.uniform(-0.2, 0.2), length * 0.78, width * 0.66)

    branch(-20, 150, 0.12, 270, 30)
    branch(W + 20, 930, math.pi + 0.35, 180, 18)
    for _ in range(110):
        x, y = rng.uniform(100, W), rng.uniform(250, H)
        c.ellipse(x - 8, y - 5, x + 8, y + 5, fill=(230, 180, 198, rng.randint(70, 180)))


def morning_hills(c, rng):
    c.glow(960, 470, 760, (240, 214, 160), 0.45)
    c.circle(960, 500, 100, (232, 208, 160))
    for i, col in enumerate(((112, 140, 130), (84, 118, 108), (60, 94, 86), (40, 70, 66), (24, 48, 48))):
        c.hill(560 + i * 105, 55 - i * 5, 1.0 + i * 0.35, i * 1.9, col)
        if i < 3:
            c.rect(0, 605 + i * 105, W, 635 + i * 105, (220, 225, 210, 14))


def moon_waves(c, rng):
    c.stars(rng, 260, 520, 170)
    c.glow(1330, 260, 480, (190, 205, 235), 0.35)
    c.circle(1330, 260, 78, (222, 228, 240))
    c.rect(0, 610, W, H, (14, 30, 54))
    for i in range(46):
        y = 620 + (i / 46) ** 1.5 * 470
        for _ in range(16):
            x = rng.uniform(0, W)
            near = max(0.0, 1 - abs(x - 1330) / (110 + i * 7))
            alpha = int(25 + near * 165)
            length = 20 + i * 2.4
            c.line([(x, y), (x + length / 2, y - 2 - i * 0.05), (x + length, y)], (170, 195, 232, alpha), 1.5 + i * 0.05)


# ---- homelab ---------------------------------------------------------------------------------------

def iso_racks(c, rng):
    c.glow(960, 620, 900, (30, 90, 120), 0.4)
    def box(x, y, w, d, h):
        a, b = (w * 0.866, w * 0.5), (-d * 0.866, d * 0.5)
        c.poly([(x, y), (x + a[0], y - a[1]), (x + a[0], y - a[1] - h), (x, y - h)], (26, 46, 66))
        c.poly([(x, y), (x + b[0], y - b[1]), (x + b[0], y - b[1] - h), (x, y - h)], (16, 30, 46))
        c.poly([(x, y - h), (x + a[0], y - h - a[1]), (x + a[0] + b[0], y - h - a[1] - b[1]), (x + b[0], y - h - b[1])],
               (42, 70, 94))
        for k in range(1, int(h // 24)):
            yy = y - k * 24
            c.line([(x + 8, yy - 5), (x + a[0] - 8, yy - a[1] + 5)], (80, 130, 160, 90), 2)
            col = rng.choice(((60, 230, 160), (60, 230, 160), (80, 190, 255), (255, 180, 70)))
            c.circle(x + a[0] - 18, yy - a[1] - 2, 3.5, col)
    for row in range(2):
        for i in range(5):
            box(330 + i * 215 + row * 250, 700 - i * 62 + row * 230, 150, 120, 300)


def topology(c, rng):
    cx, cy = 960, 540
    c.glow(cx, cy, 700, (20, 110, 120), 0.35)
    for r in (170, 320, 470):
        c.ellipse(cx - r * 1.6, cy - r, cx + r * 1.6, cy + r, outline=(90, 180, 190, 45), width=2)
    hubs = []
    for r, n, size in ((170, 5, 20), (320, 9, 13), (470, 14, 8)):
        nodes = [(cx + math.cos(i * math.tau / n + r) * r * 1.6, cy + math.sin(i * math.tau / n + r) * r) for i in range(n)]
        parents = hubs or [(cx, cy)]
        for x, y in nodes:
            px, py = min(parents, key=lambda p: math.dist(p, (x, y)))
            c.line([(px, py), (x, y)], (80, 200, 190, 100), 2)
            t = rng.uniform(0.25, 0.75)
            c.circle(px + (x - px) * t, py + (y - py) * t, 3.5, (255, 196, 90))
        for x, y in nodes:
            c.glow(x, y, size * 3, (70, 220, 190), 0.4)
            c.circle(x, y, size, (16, 40, 52))
            c.circle(x, y, size * 0.45, (150, 250, 220))
        hubs = nodes
    c.rect(cx - 55, cy - 40, cx + 55, cy + 40, (22, 60, 74), 14)
    for k in range(3):
        c.rect(cx - 36, cy - 24 + k * 19, cx + 36, cy - 14 + k * 19, (130, 240, 210), 4)


def data_rain(c, rng):
    """Falling columns of small blocks: the idea of code rain without any lettering."""
    for col in range(64):
        x = col * 30 + 6
        head, length = rng.uniform(0, H + 200), rng.randint(8, 28)
        for k in range(length):
            y = head - k * 26
            alpha = int(210 * (1 - k / length) ** 1.5)
            colour = (190, 255, 220, alpha) if k == 0 else (50, 200, 140, alpha)
            for bit in range(6):
                if rng.random() < 0.55:
                    bx, by = x + (bit % 2) * 8, y + (bit // 2) * 7
                    c.rect(bx, by, bx + 5, by + 4, colour)


def fibre(c, rng):
    for i in range(70):
        col = rng.choice(((70, 190, 255), (90, 240, 200), (170, 130, 255), (255, 140, 190)))
        y0, y3 = rng.gauss(560, 40), rng.uniform(-60, H + 60)
        y1, y2 = y0 + rng.uniform(-60, 60), y3 + rng.uniform(-140, 140)
        pts = []
        for s in range(41):
            t = s / 40
            u = 1 - t
            pts.append((t * (W + 40) - 20, u ** 3 * y0 + 3 * u * u * t * y1 + 3 * u * t * t * y2 + t ** 3 * y3))
        c.line(pts, col + (80,), 2)
        k = rng.randint(14, 39)
        c.glow(pts[k][0], pts[k][1], 26, col, 0.8)
        c.circle(pts[k][0], pts[k][1], 3, (240, 250, 255))


def chip(c, rng):
    c.glow(960, 540, 760, (40, 80, 140), 0.45)
    for side in range(4):
        for i in range(17):
            o = -240 + i * 30
            run = rng.uniform(90, 200)
            bend = o * 0.9
            pts = [(o, 270), (o, 270 + run * 0.4), (o + bend, 270 + run), (o + bend, 270 + run + rng.uniform(60, 330))]
            turned = [((x, y), (-y, x), (-x, -y), (y, -x))[side] for x, y in pts]
            turned = [(960 + x, 540 + y) for x, y in turned]
            c.line(turned, (70, 150, 210, 110), 3)
            c.circle(turned[-1][0], turned[-1][1], 6, (110, 200, 240, 180))
    c.rect(690, 270, 1230, 810, (24, 34, 54), 26)
    c.rect(720, 300, 1200, 780, (14, 22, 38), 16)
    for gx in range(6):
        for gy in range(6):
            x, y = 750 + gx * 72, 330 + gy * 72
            lit = rng.random()
            col = (60, 210, 200, 170) if lit > 0.8 else (110, 120, 220, 130) if lit > 0.6 else (44, 66, 96, 200)
            c.rect(x, y, x + 60, y + 60, col, 6)


def hexes(c, rng):
    r = 62
    for row in range(13):
        for col in range(20):
            x = col * r * 1.732 + (row % 2) * r * 0.866
            y = row * r * 1.5
            pts = [(x + math.cos(math.pi / 6 + k * math.pi / 3) * (r - 5),
                    y + math.sin(math.pi / 6 + k * math.pi / 3) * (r - 5)) for k in range(6)]
            near = max(0.0, 1 - math.dist((x, y), (1350, 380)) / 900)
            c.line(pts + pts[:2], (90, 170, 200, int(25 + near * 100)), 2)
            roll = rng.random()
            if roll > 0.93 - near * 0.15:
                fill = rng.choice(((60, 220, 160), (60, 220, 160), (80, 170, 250), (245, 180, 80)))
                c.poly(pts, fill + (int(40 + near * 110),))
                c.circle(x, y, 6, fill)


# ---- islamic ---------------------------------------------------------------------------------------

def dome(c, x, y, rx, ry, fill, finial=(228, 190, 100)):
    """A slightly pointed dome with its crescent finial; (x, y) is the middle of its base."""
    n = 30
    left = [(x - rx * math.cos(i / n * math.pi / 2), y - ry * math.sin(i / n * math.pi / 2)) for i in range(n + 1)]
    right = [(2 * x - px, py) for px, py in reversed(left)]
    c.poly(left[:-1] + [(x, y - ry * 1.09)] + right[1:], fill)
    c.line([(x, y - ry * 1.05), (x, y - ry * 1.05 - ry * 0.3)], finial, max(2, rx * 0.04))
    r = max(5, rx * 0.11)
    top = y - ry * 1.38 - r
    c.d.arc([pt(x - r, top - r), pt(x + r, top + r)], 20, 290, fill=finial, width=int(max(2, r * 0.4) * S))


def minaret(c, x, base, height, w, fill, light=(255, 214, 140)):
    c.rect(x - w / 2, base - height, x + w / 2, base, fill)
    for frac, wide in ((0.55, 1.9), (0.82, 1.7)):
        y = base - height * frac
        c.rect(x - w * wide / 2, y, x + w * wide / 2, y + w * 0.35, fill, 3)
        for k in (-0.55, 0, 0.55):
            c.rect(x + k * w - 2, y - w * 0.55, x + k * w + 2, y, light + (190,))
    dome(c, x, base - height, w * 0.42, w * 1.25, fill)


def arcade(c, x0, x1, base, height, step, wall, light):
    c.rect(x0, base - height, x1, base, wall)
    x = x0 + step * 0.2
    while x + step * 0.6 <= x1:
        w = step * 0.6
        top = base - height * 0.72
        c.poly([(x, base), (x, top + w * 0.4), (x + w * 0.18, top + w * 0.1), (x + w / 2, top - w * 0.12),
                (x + w * 0.82, top + w * 0.1), (x + w, top + w * 0.4), (x + w, base)], light)
        x += step
    c.rect(x0, base - height - 6, x1, base - height + 4, wall)


def lantern(c, x, y, s, rng):
    c.line([(x, 0), (x, y - 62 * s)], (150, 120, 80), 2)
    c.glow(x, y, 170 * s, (255, 175, 70), 0.5)
    gold = (176, 134, 66)
    c.poly([(x - 30 * s, y - 36 * s), (x, y - 72 * s), (x + 30 * s, y - 36 * s)], gold)
    c.poly([(x - 30 * s, y - 36 * s), (x + 30 * s, y - 36 * s), (x + 42 * s, y), (x + 26 * s, y + 46 * s),
            (x - 26 * s, y + 46 * s), (x - 42 * s, y)], (255, 196, 96))
    for dx in (-22, 0, 22):
        c.line([(x + dx * s * 0.75, y - 36 * s), (x + dx * 1.7 * s, y), (x + dx * s * 0.75, y + 46 * s)], gold, 4 * s)
    c.rect(x - 34 * s, y - 40 * s, x + 34 * s, y - 31 * s, gold, 3)
    c.rect(x - 30 * s, y + 44 * s, x + 30 * s, y + 56 * s, gold, 3)
    c.poly([(x - 12 * s, y + 56 * s), (x + 12 * s, y + 56 * s), (x, y + 78 * s)], gold)


def kaaba(c, rng):
    c.stars(rng, 150, 400, 150)
    c.crescent(300, 190, 44)
    c.glow(960, 790, 950, (230, 180, 110), 0.35)
    for x, h in ((150, 560), (420, 470), (1500, 470), (1770, 560)):
        minaret(c, x, 780, h, 34, (58, 60, 92))
    for x in (260, 560, 1360, 1660):
        dome(c, x, 668, 70, 62, (66, 68, 100))
    arcade(c, 0, W, 780, 120, 80, (80, 76, 104), (232, 188, 120))
    c.rect(0, 780, W, H, (60, 54, 70))
    for k in range(1, 5):
        c.ellipse(960 - k * 230, 885 - k * 34, 960 + k * 230, 885 + k * 56, outline=(226, 200, 160, 55 - k * 8), width=3)
    # the Kaaba: a plain black cube seen from a corner, with a gold band and door
    c.poly([(770, 560), (990, 578), (990, 900), (770, 868)], (16, 15, 20))
    c.poly([(990, 578), (1150, 548), (1150, 860), (990, 900)], (28, 26, 33))
    c.poly([(770, 560), (932, 533), (1150, 548), (990, 578)], (44, 41, 50))
    c.poly([(770, 628), (990, 650), (990, 684), (770, 661)], (206, 166, 82))
    c.poly([(990, 650), (1150, 616), (1150, 648), (990, 684)], (176, 140, 68))
    c.poly([(1030, 730), (1088, 717), (1088, 868), (1030, 882)], (190, 150, 72))
    c.line([(1059, 724), (1059, 875)], (120, 92, 44), 3)


def prophets_mosque(c, rng):
    c.glow(960, 700, 900, (214, 140, 110), 0.4)
    c.stars(rng, 100, 330, 130)
    c.crescent(1610, 180, 40)
    for x, h, w in ((230, 640, 40), (560, 520, 32), (1400, 560, 34), (1730, 640, 40)):
        minaret(c, x, 850, h, w, (196, 176, 160))
    for x in (380, 700, 1240, 1560):
        dome(c, x, 742, 62, 55, (116, 124, 150))
    c.rect(780, 640, 1140, 760, (178, 156, 140))
    for x in range(800, 1120, 56):
        c.rect(x, 668, x + 32, 736, (255, 214, 140), 16)
    c.glow(960, 520, 330, (80, 200, 140), 0.25)
    dome(c, 960, 640, 172, 190, (36, 128, 92))
    for k in (-0.6, -0.2, 0.2, 0.6):
        c.line([(960 + math.cos(a) * 172 * k, 640 - math.sin(a) * 196) for a in (i * math.pi / 40 for i in range(21))],
               (90, 170, 130, 120), 3)
    arcade(c, 0, W, 860, 120, 90, (138, 118, 112), (250, 205, 130))
    c.rect(0, 860, W, H, (48, 42, 54))
    for x in (330, 800, 1120, 1590):
        c.line([(x, 1000), (x, 900)], (90, 84, 96), 8)
        for side in (-1, 1):
            c.poly([(x, 888), (x + side * 92, 912), (x + side * 70, 924), (x, 910)], (166, 156, 160))


def ramadan_night(c, rng):
    c.stars(rng, 240, 800)
    c.crescent(960, 260, 110)
    star5(c, 1075, 225, 24, (250, 230, 170))
    for x, y, s in ((230, 330, 1.35), (470, 210, 0.9), (650, 130, 0.6), (1300, 140, 0.65), (1490, 250, 1.0), (1720, 370, 1.4)):
        lantern(c, x, y, s, rng)
    col = (16, 18, 42)
    for x, w, h in ((0, 260, 90), (240, 180, 150), (600, 240, 80), (1060, 200, 130), (1500, 190, 100), (1690, 240, 150)):
        c.rect(x, 1000 - h, x + w, H, col)
    for x in (520, 1420):
        minaret(c, x, 1010, 250, 28, col)
    for x, r in ((330, 62), (960, 110), (1180, 56)):
        c.rect(x - r, 920, x + r, H, col)
        dome(c, x, 922, r, r, col)
    c.rect(0, 990, W, H, col)
    for _ in range(40):
        x, y = rng.uniform(20, W - 20), rng.uniform(995, 1055)
        c.rect(x, y, x + 8, y + 14, (245, 190, 100, 170), 4)


def tiles(c, rng):
    step = 240
    for row in range(-1, 6):
        for col in range(-1, 9):
            x, y = col * step + 120, row * step + 60
            star8(c, x, y, 112, fill=(22, 68, 80), outline=(186, 154, 92, 150), width=3)
            star8(c, x, y, 68, fill=(18, 52, 68), outline=(90, 160, 160, 130), width=2)
            star8(c, x, y, 28, fill=(150, 122, 74))
            cx, cy = x + step / 2, y + step / 2
            c.poly([(cx, cy - 74), (cx + 74, cy), (cx, cy + 74), (cx - 74, cy)], (36, 40, 76))
            star8(c, cx, cy, 34, outline=(186, 154, 92, 120), width=2)
    c.glow(960, 540, 1100, (6, 14, 24), 0.45)


def desert_night(c, rng):
    c.stars(rng, 420, 760)
    c.glow(520, 760, 800, (120, 90, 130), 0.4)
    c.crescent(1450, 230, 74)
    c.hill(720, 55, 0.9, 0.6, (76, 58, 86))
    c.hill(810, 60, 1.2, 3.3, (58, 42, 66))
    for x, s in ((330, 1.0), (440, 0.72)):
        top = (x + 26 * s, 800 - 210 * s)
        c.line([(x, 850), (x + 6 * s, 850 - 120 * s), top], (22, 16, 30), 13 * s)
        for a in (-2.9, -2.3, -1.7, -1.1, -0.4, 0.2, 3.5):
            frond = [(top[0] + math.cos(a) * 115 * s * t / 6,
                      top[1] + math.sin(a) * 90 * s * t / 6 + 62 * s * (t / 6) ** 2) for t in range(7)]
            c.line(frond, (22, 16, 30), 7 * s)
    c.hill(920, 50, 1.0, 5.0, (36, 26, 46))
    c.hill(1010, 35, 1.6, 1.5, (22, 16, 32))


SETS = {
    "kids": [("07-toy-train", toy_train, [(0, (96, 170, 232)), (1, (190, 226, 244))]),
             ("08-kite-day", kite_day, [(0, (80, 160, 225)), (1, (200, 232, 240))]),
             ("09-butterfly-meadow", butterfly_meadow, [(0, (90, 110, 190)), (0.7, (240, 170, 170)), (1, (250, 200, 160))]),
             ("10-hot-air-balloons", hot_air, [(0, (54, 74, 160)), (0.7, (180, 120, 180)), (1, (250, 170, 140))]),
             ("11-snowy-village", snowy_village, [(0, (14, 20, 60)), (1, (80, 100, 165))]),
             ("12-mushroom-forest", mushroom_forest, [(0, (12, 24, 52)), (1, (30, 90, 100))])],
    "serene": [("11-mountain-lake", mountain_lake, [(0, (16, 24, 48)), (0.45, (90, 82, 118)), (0.65, (190, 130, 120)), (1, (30, 36, 60))]),
               ("12-quiet-reeds", reeds, [(0, (14, 30, 40)), (0.6, (80, 110, 108)), (1, (30, 54, 60))]),
               ("13-lantern-water", lanterns_water, [(0, (6, 10, 30)), (0.65, (40, 40, 76)), (1, (10, 20, 40))]),
               ("14-blossom-branch", blossom, [(0, (30, 34, 62)), (1, (110, 86, 116))]),
               ("15-morning-hills", morning_hills, [(0, (60, 92, 118)), (0.55, (190, 180, 160)), (1, (90, 110, 105))]),
               ("16-moonlit-sea", moon_waves, [(0, (6, 12, 30)), (0.6, (40, 62, 100)), (1, (8, 18, 36))])],
    "homelab": [("07-isometric-racks", iso_racks, [(0, (4, 8, 16)), (1, (10, 22, 34))]),
                ("08-network-rings", topology, [(0, (4, 12, 20)), (1, (8, 24, 32))]),
                ("09-data-rain", data_rain, [(0, (2, 8, 8)), (1, (4, 18, 16))]),
                ("10-fibre-strands", fibre, [(0, (6, 6, 18)), (1, (12, 10, 30))]),
                ("11-chip-die", chip, [(0, (4, 8, 18)), (1, (10, 18, 34))]),
                ("12-hex-status", hexes, [(0, (6, 12, 22)), (1, (8, 20, 30))])],
    "islamic": [("01-grand-mosque", kaaba, [(0, (10, 14, 40)), (0.55, (56, 52, 96)), (0.75, (168, 112, 110)), (1, (50, 44, 60))]),
                ("02-prophets-mosque", prophets_mosque, [(0, (16, 26, 58)), (0.55, (80, 78, 120)), (0.75, (206, 134, 112)), (1, (60, 50, 62))]),
                ("03-ramadan-lanterns", ramadan_night, [(0, (10, 10, 36)), (0.7, (36, 30, 76)), (1, (80, 52, 92))]),
                ("04-star-tiles", tiles, [(0, (10, 30, 44)), (1, (12, 24, 40))]),
                ("05-desert-crescent", desert_night, [(0, (6, 8, 28)), (0.65, (58, 44, 88)), (1, (130, 84, 92))]),
                ],
}


def lattice_arch(c, rng):
    """A lit pointed archway in a wall of star lattice."""
    for row in range(8):
        for col in range(14):
            x, y = col * 150 + 40, row * 150 + 20
            star8(c, x, y, 62, outline=(160, 130, 90, 70), width=2)
            star8(c, x + 75, y + 75, 20, fill=(160, 130, 90, 60))
    def arch(half, apex, spring):
        n = 24
        left = [(960 - half * math.cos(i / n * math.pi / 2) ** 0.8, spring - (spring - apex) * math.sin(i / n * math.pi / 2))
                for i in range(n + 1)]
        return [(960 - half, H)] + left + [(1920 - x, y) for x, y in reversed(left)] + [(960 + half, H)]
    c.poly(arch(430, 90, 540), (176, 138, 82))
    c.poly(arch(400, 130, 540), (16, 22, 52))
    c.crescent(960, 350, 70)
    c.stars(random.Random(61), 0, 1)
    for _ in range(90):
        c.circle(rng.uniform(640, 1280), rng.uniform(430, 800), rng.uniform(1, 2.2), (255, 244, 210, rng.randint(60, 170)))
    for x in (790, 1130):
        minaret(c, x, 900, 250, 30, (38, 40, 76))
    dome(c, 960, 860, 130, 140, (38, 40, 76))
    c.rect(560, 860, 1360, H, (38, 40, 76))


SETS["islamic"].append(("06-lit-archway", lattice_arch, [(0, (30, 26, 44)), (1, (56, 40, 56))]))


def main():
    names = sys.argv[1:] or list(SETS)
    for folder in names:
        out = HERE / folder
        out.mkdir(exist_ok=True)
        for name, draw, stops in SETS[folder]:
            rng = random.Random(f"{folder}/{name}")
            canvas = Canvas(stops)
            draw(canvas, rng)
            canvas.done().save(out / f"{name}.jpg", quality=88, optimize=True)
            print(f"{folder}/{name}")


if __name__ == "__main__":
    main()
