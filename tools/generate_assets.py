"""Генерирует модель, текстуру, анимации и превью самурайской катаны из одного описания.
Запуск из корня проекта:  python tools/generate_assets.py
ВНИМАНИЕ: перезаписывает файлы. После ручной правки в Blockbench не запускайте."""
import json, math, random, pathlib
from PIL import Image, ImageDraw

ROOT = pathlib.Path(__file__).resolve().parent.parent
A = ROOT / "src/main/resources/assets/katana_combat"

# name: сталь, кромка, обмотка (цвет, шнур), металл, акцент, лак ножен, перевязь, след, узор
STYLES = {
 "samurai": ((168,177,190),(226,232,240),((150,26,34),(26,24,28)),(196,158,72),(52,50,56),(24,20,24),(158,30,38),(245,248,255),None),
 "demonic": ((24,20,26),(70,30,36),((120,10,18),(16,10,14)),(92,20,26),(30,24,30),(20,12,16),(190,20,30),(235,40,50),(255,45,55)),
 "frost":   ((120,190,235),(215,245,255),((60,120,190),(225,238,248)),(190,220,238),(70,110,150),(200,228,245),(60,140,210),(170,230,255),(230,252,255)),
 "thunder": ((46,44,62),(150,100,235),((110,60,190),(30,28,40)),(120,110,140),(44,40,58),(32,28,46),(130,70,220),(180,120,255),(195,135,255)),
 "divine":  ((236,232,220),(255,248,214),((214,170,70),(244,240,228)),(232,190,78),(214,170,70),(240,236,224),(214,170,70),(255,232,150),(255,215,90)),
 "fallen":  ((150,156,170),(232,236,242),((190,36,50),(70,20,30)),(178,134,66),(36,30,38),(68,20,34),(190,36,50),(255,90,80),(255,45,45)),
 "fallen":  ((150,156,170),(232,236,242),((190,36,50),(70,20,30)),(178,134,66),(36,30,38),(68,20,34),(190,36,50),(255,90,80),(255,45,45)),
 "cyber":   ((58,66,84),(70,230,255),((40,46,62),(20,22,32)),(150,160,182),(34,38,52),(26,30,44),(160,80,255),(80,225,255),(80,235,255)),
}

def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2), encoding="utf-8")

def build(style):
    global tex
    (c_steel, c_edge, c_wrap, c_gold, c_iron, c_lac, c_cord, c_trail, c_glow) = STYLES[style]
    NAME = style + "_katana"
    # ---------- текстура 64x64: участки по 16x16 ----------
    REG = {"steel": (0, 0), "edge": (16, 0), "wrap": (32, 0), "gold": (48, 0),
           "iron": (0, 16), "lacquer": (16, 16), "cord": (32, 16), "trail": (48, 16), "glow": (0, 32)}
    rnd = random.Random(7)
    tex = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    def fill(name, fn):
        ox, oy = REG[name]
        for y in range(16):
            for x in range(16):
                tex.putpixel((ox + x, oy + y), fn(x, y))
    def shade(c, d):
        return tuple(max(0, min(255, v + d)) for v in c) + (255,)
    fill("steel", lambda x, y: shade(c_steel, rnd.randint(-5, 5) + (22 if x in (5, 6) else 0)))
    fill("edge", lambda x, y: shade(c_edge, rnd.randint(-4, 4) - (18 if (y // 2 + x // 3) % 2 else 0)))
    # ромбы обмотки (цукаито): чёрный шнур, красная кожа под ним
    fill("wrap", lambda x, y: shade(c_wrap[0], rnd.randint(-8, 8))
         if abs((x % 4) - 1.5) + abs((y % 4) - 1.5) <= 1 else shade(c_wrap[1], rnd.randint(-4, 6)))
    fill("gold", lambda x, y: shade(c_gold, rnd.randint(-14, 14)))
    fill("iron", lambda x, y: shade(c_iron, rnd.randint(-8, 8)))
    fill("lacquer", lambda x, y: shade(c_lac, rnd.randint(-2, 2) + (38 if x == 4 else 0)))
    fill("cord", lambda x, y: shade(c_cord, 20 if y % 2 else -14))
    fill("trail", lambda x, y: c_trail + (255,))
    fill("glow", lambda x, y: shade(c_glow or c_edge, rnd.randint(-10, 10)))
    (A / "textures/item").mkdir(parents=True, exist_ok=True)
    tex.save(A / f"textures/item/{NAME}.png")

    # ---------- кубы: (from, size, материал). Ось Y — вдоль клинка ----------
    def box(x, y, z, w, h, d, mat):
        return ((x, y, z), (w, h, d), mat)

    handle = [box(-0.75, 0.0, -0.6, 1.5, 0.7, 1.2, "iron"),
              box(-0.65, 0.7, -0.5, 1.3, 7.8, 1.0, "wrap"),
              box(-0.75, 8.5, -0.6, 1.5, 0.6, 1.2, "gold")]
    guard = [box(-2.0, 9.1, -1.4, 4.0, 0.5, 2.8, "iron"),
             box(-1.4, 9.1, -2.0, 2.8, 0.5, 4.0, "iron"),
             box(-0.9, 9.6, -0.5, 1.8, 1.2, 1.0, "gold")]
    # изогнутый клинок: сегменты со всё большим смещением по X (сори)
    SEGS, Y0, LEN = 10, 10.8, 2.0
    def curve(i):
        return round(1.5 * (i / (SEGS - 1)) ** 2, 3)
    blade, sheath = [], []
    for i in range(SEGS):
        x, y = curve(i), Y0 + i * LEN
        blade.append(box(x - 0.75, y, -0.25, 0.9, LEN, 0.5, "steel"))
        blade.append(box(x + 0.15, y, -0.125, 0.55, LEN, 0.25, "edge"))
        sheath.append(box(x - 1.0, y, -0.55, 2.0, LEN, 1.1, "lacquer"))
    tx, ty = curve(SEGS - 1), Y0 + SEGS * LEN
    blade += [box(tx - 0.55, ty, -0.2, 1.0, 0.7, 0.4, "steel"),
              box(tx - 0.2, ty + 0.7, -0.15, 0.6, 0.6, 0.3, "edge")]
    sheath += [box(tx - 1.1, ty, -0.65, 2.2, 1.6, 1.3, "gold"),
               box(-1.15, 10.8, -0.7, 2.3, 0.8, 1.4, "gold"),
               box(curve(2) - 1.15, 14.8, -0.7, 2.3, 1.2, 1.4, "cord")]
    def both(x, y, w, h, mat):   # узор на обеих плоскостях клинка
        for z in (-0.35, 0.2):
            blade.append(box(round(x, 3), round(y, 3), z, w, h, 0.15, mat))
    if style == "demonic":
        for i in range(1, 9):
            both(curve(i) - 0.5 + (i % 2) * 0.3, Y0 + i * LEN + 0.3, 0.3, 1.2, "glow")
            if i % 2: both(curve(i) - 0.55, Y0 + i * LEN + 0.7, 0.8, 0.25, "glow")
        for side in (-1, 1):
            guard.append(box(side * 2.3 - 0.35, 9.3, -0.35, 0.7, 1.7, 0.7, "iron"))
            guard.append(box(side * 2.3 - 0.2, 11.0, -0.2, 0.4, 0.8, 0.4, "glow"))
    elif style == "frost":
        for i in (1, 3, 5, 7):
            blade.append(box(round(curve(i) - 1.25, 3), Y0 + i * LEN, -0.2, 0.55, 1.1, 0.4, "glow"))
            blade.append(box(round(curve(i) - 1.6, 3), Y0 + i * LEN + 0.6, -0.15, 0.4, 0.7, 0.3, "edge"))
        for side in (-1, 1):
            guard.append(box(side * 2.2 - 0.3, 8.6, -0.3, 0.6, 2.2, 0.6, "glow"))
            guard.append(box(-0.3, 8.9, side * 2.2 - 0.3, 0.6, 1.6, 0.6, "edge"))
    elif style == "thunder":
        for i in range(1, 9):
            both(curve(i) - 0.65 + (i % 2) * 0.55, Y0 + i * LEN, 0.3, 1.1, "glow")
            both(curve(i) - 0.4, Y0 + i * LEN + 1.05 , 0.6, 0.25, "glow")
        for side in (-1, 1):
            guard.append(box(side * 2.4 - 0.4, 9.1 + 0.5 * side, -0.25, 0.8, 0.5, 0.5, "glow"))
    elif style == "divine":
        for i in range(1, 9, 2):
            both(curve(i) - 0.45, Y0 + i * LEN + 0.5, 0.35, 1.0, "glow")
            both(curve(i) - 0.65, Y0 + i * LEN + 0.85, 0.75, 0.3, "glow")
        for side in (-1, 1):   # крылья гарды
            for k in range(3):
                guard.append(box(side * (2.2 + k * 0.7) - 0.35, 9.3 + k * 0.6, -0.25, 0.7, 1.4 - k * 0.3, 0.5, "gold"))
    elif style == "cyber":
        for i in range(SEGS):
            both(curve(i) - 0.3, Y0 + i * LEN, 0.2, LEN - 0.35, "glow")
        guard[:] = [box(-2.6, 9.1, -0.8, 5.2, 0.5, 1.6, "iron"), box(-2.6, 9.6, -0.8, 0.8, 1.4, 1.6, "iron"),
                    box(1.8, 8.2, -0.8, 0.8, 0.9, 1.6, "iron"), box(-1.6, 9.25, -0.95, 3.2, 0.2, 1.9, "glow"),
                    box(-0.9, 9.6, -0.5, 1.8, 1.2, 1.0, "gold")]
        sheath += [box(round(curve(i) - 0.2, 3), Y0 + i * LEN, -0.7, 0.4, 1.4, 1.4, "glow") for i in (4, 6, 8)]
    if style == "divine" or style == "frost":
        sheath.append(box(round(curve(6) - 1.15, 3), Y0 + 6 * LEN, -0.7, 2.3, 0.8, 1.4, "gold"))
    elif style in ("demonic", "thunder"):
        for i in (4, 6):
            sheath.append(box(round(curve(i) - 0.25, 3), Y0 + i * LEN, -0.7, 0.5, 1.2, 1.4, "glow"))

    if style == "fallen":   # форма клинка и ножен из присланной модели fallen_katana / fallen_scabbard
        def take(file, bone, mat, flip=False):
            data = json.loads((ROOT / "tools/source" / file).read_text())
            out = []
            for b in data["minecraft:geometry"][0]["bones"]:
                if b["name"] != bone: continue
                for c in b["cubes"]:
                    (x, y, z), (w, h, d) = c["origin"], c["size"]
                    ny = 11 + (20 - (y + h)) if flip else (y + 2) * 1.5
                    out.append(box(x * 0.75, ny, z * 0.75, w * 0.75, h if flip else h * 1.5, d * 0.75, mat))
            return out
        handle[:] = take("fallen_katana.geo.json", "pommel", "gold") + take("fallen_katana.geo.json", "handle", "wrap")
        guard[:] = take("fallen_katana.geo.json", "guard", "gold")
        blade[:] = take("fallen_katana.geo.json", "blade", "steel")
        blade.append(box(-0.15, 9.0, -0.45, 0.3, 20.0, 0.9, "glow"))  # алый дол
        sheath[:] = (take("fallen_scabbard.geo.json", "saya", "lacquer", True)
                     + take("fallen_scabbard.geo.json", "mouth", "gold", True)
                     + take("fallen_scabbard.geo.json", "tip", "gold", True))

    # тонкий белый след: дуга позади клинка
    trail = []
    for i in range(14):
        t = i / 13
        w = 0.15 + 0.55 * math.sin(math.pi * t)
        a = math.radians(5 + 80 * t)
        trail.append(box(round(-20 * math.sin(a), 3), round(8 + 22 * math.cos(a), 3), -0.05,
                         round(1.9 - t, 3), round(w * 2, 3), 0.1, "trail"))

    FACES = ("north", "south", "east", "west", "up", "down")
    def face_px(face, s):
        w, h, d = s
        fw, fh = {"north": (w, h), "south": (w, h), "east": (d, h), "west": (d, h)}.get(face, (w, d))
        return max(1, min(16, round(fw * 2))), max(1, min(16, round(fh * 2)))

    # ---------- GeckoLib geo ----------
    def geo_cube(c):
        o, s, m = c
        uv = {f: {"uv": list(REG[m]), "uv_size": list(face_px(f, s))} for f in FACES}
        return {"origin": [round(-(o[0] + s[0]), 3), round(o[1], 3), round(o[2], 3)], "size": list(s), "uv": uv}
    def bone(name, parent=None, pivot=(0, 5, 0), cubes=None):
        b = {"name": name, "pivot": list(pivot)}
        if parent: b["parent"] = parent
        if cubes: b["cubes"] = [geo_cube(c) for c in cubes]
        return b
    write(A / f"geckolib/models/item/{NAME}.geo.json", {
        "format_version": "1.12.0",
        "minecraft:geometry": [{
            "description": {"identifier": f"geometry.{NAME}", "texture_width": 64, "texture_height": 64,
                            "visible_bounds_width": 6, "visible_bounds_height": 6,
                            "visible_bounds_offset": [0, 1, 0]},
            "bones": [bone("root"), bone("katana", "root"),
                      bone("handle", "katana", cubes=handle), bone("guard", "katana", cubes=guard),
                      bone("blade", "katana", cubes=blade),
                      bone("sheath", "root", cubes=sheath), bone("slash_trail", "root")]}]})

    # ---------- катана в ножнах (обычная модель Minecraft) и настройки показа в руке ----------
    def rot(deg, v):
        """Поворот как в ItemTransform: матрица Rx * Ry * Rz."""
        x, y, z = v
        a, b, c = (math.radians(d) for d in deg)
        x, y = x * math.cos(c) - y * math.sin(c), x * math.sin(c) + y * math.cos(c)
        x, z = x * math.cos(b) + z * math.sin(b), -x * math.sin(b) + z * math.cos(b)
        y, z = y * math.cos(a) - z * math.sin(a), y * math.sin(a) + z * math.cos(a)
        return x, y, z

    GRIP_Y = 4.5        # середина рукояти в координатах geo
    SHEATHED_DY = -9    # обычная модель допускает координаты только -16..32
    def display(dy):
        """translation = точка_в_кадре - поворот(масштаб * точка_модели).
        Точки для рук взяты из настроек ванильного меча (item/handheld)."""
        out = {}
        def put(name, rotation, scale, anchor_y, target, left=False):
            off = rot(rotation, (0, (anchor_y + dy - 8) * scale, 0))
            t = [round(target[i] - off[i], 2) for i in range(3)]
            out[name] = {"rotation": rotation, "translation": t, "scale": [scale] * 3}
            if left:  # игра сама зеркалит левую руку
                out[name.replace("right", "left")] = out[name]
        put("thirdperson_righthand", [-10, -90, 0], 0.85, GRIP_Y, (0, -1.9, 1.55), True)
        put("firstperson_righthand", [10, -90, 0], 0.5, GRIP_Y, (0.0, 1.2, -1.2), True)
        put("gui", [0, 0, -45], 0.48, 16, (0, 0, 0))
        put("fixed", [0, 0, -45], 0.55, 16, (0, 0, 0))
        put("ground", [0, 0, 90], 0.5, 16, (0, 2, 0))
        return out

    def vanilla_el(c):
        o, s, m = c
        ox, oy = REG[m]
        fr = [round(o[i] + (8, 8 + SHEATHED_DY, 8)[i], 3) for i in range(3)]
        faces = {}
        for f in FACES:
            w, h = face_px(f, s)
            faces[f] = {"uv": [ox / 4, oy / 4, (ox + w) / 4, (oy + h) / 4], "texture": "#t"}
        return {"from": fr, "to": [round(fr[i] + s[i], 3) for i in range(3)], "faces": faces}
    tref = f"katana_combat:item/{NAME}"
    write(A / f"models/item/{NAME}_sheathed.json", {
        "textures": {"t": tref, "particle": tref}, "display": display(8 + SHEATHED_DY),
        "elements": [vanilla_el(c) for c in handle + guard + sheath]})
    # для пояса игрока: пустые ножны (катана в руке) и катана в ножнах
    write(A / f"models/item/{NAME}_scabbard.json", {
        "textures": {"t": tref, "particle": tref}, "elements": [vanilla_el(c) for c in sheath]})
    for suffix, model in (("worn", "sheathed"), ("scabbard", "scabbard")):
        write(A / f"items/{NAME}_{suffix}.json", {"model": {
            "type": "minecraft:model", "model": f"katana_combat:item/{NAME}_{model}"}})
    write(A / f"models/item/{NAME}_base.json", {
        "textures": {"particle": tref}, "display": display(8)})
    write(A / f"items/{NAME}.json", {"model": {
        "type": "minecraft:condition", "property": "minecraft:has_component",
        "component": "katana_combat:drawn",
        "on_true": {"type": "minecraft:special", "base": f"katana_combat:item/{NAME}_base",
                    "model": {"type": "geckolib:geckolib"}},
        "on_false": {"type": "minecraft:model", "model": f"katana_combat:item/{NAME}_sheathed"}}})

    # ---------- анимации ----------
    def keys(*pairs):
        return {str(float(t)): {"vector": list(v)} for t, v in pairs}
    def hidden(n):  # кость невидима всю анимацию
        return {"scale": keys((0, (0, 0, 0)), (n, (0, 0, 0)))}
    def anim(length, loop, bones):
        d = {"animation_length": length, "bones": bones}
        if loop: d["loop"] = True
        return d
    R, P, S, Z, ONE = "rotation", "position", "scale", (0, 0, 0), (1, 1, 1)
    write(A / f"geckolib/animations/item/{NAME}.animation.json", {"format_version": "1.8.0", "animations": {
        "animation.katana.idle": anim(2.4, True, {
            "katana": {R: keys((0, (0, 0, -1)), (1.2, (1.5, 0, 1.5)), (2.4, (0, 0, -1))),
                       P: keys((0, Z), (1.2, (0, 0.25, 0)), (2.4, Z))},
            "sheath": hidden(2.4), "slash_trail": hidden(2.4)}),
        "animation.katana.run": anim(0.6, True, {
            "katana": {R: keys((0, (28, 0, 14)), (0.15, (34, 0, 18)), (0.3, (28, 0, 14)), (0.45, (22, 0, 10)), (0.6, (28, 0, 14))),
                       P: keys((0, (0, -1, 0)), (0.15, (0, -0.4, 0)), (0.3, (0, -1, 0)), (0.45, (0, -0.4, 0)), (0.6, (0, -1, 0)))},
            "sheath": hidden(0.6), "slash_trail": hidden(0.6)}),
        "animation.katana.draw": anim(0.55, False, {
            "katana": {P: keys((0, Z), (0.1, (0, -1.5, 0)), (0.34, (0, 3, 0)), (0.55, Z)),
                       R: keys((0, Z), (0.1, (0, 0, -14)), (0.34, (-12, 0, 24)), (0.55, Z))},
            "sheath": {P: keys((0, Z), (0.1, (0, -1.5, 0)), (0.34, (0, -20, 0)), (0.55, (0, -22, 0))),
                       S: keys((0, ONE), (0.34, ONE), (0.42, Z), (0.55, Z))},
            "slash_trail": hidden(0.55)}),
        "animation.katana.sheathe": anim(0.5, False, {
            "katana": {R: keys((0, Z), (0.14, (-10, 0, 20)), (0.34, (0, 0, -6)), (0.5, Z)),
                       P: keys((0, Z), (0.14, (0, 2, 0)), (0.5, Z))},
            "sheath": {P: keys((0, (0, -22, 0)), (0.14, (0, -20, 0)), (0.42, Z), (0.5, Z)),
                       S: keys((0, ONE), (0.5, ONE))},
            "slash_trail": hidden(0.5)}),
        "animation.katana.slash": anim(0.38, False, {
            "katana": {R: keys((0, (-20, 0, -55)), (0.08, (-6, 0, -30)), (0.18, (30, 0, 70)), (0.27, (18, 0, 45)), (0.38, Z)),
                       P: keys((0, (-1, 1, 0)), (0.18, (2, 0, 0)), (0.38, Z))},
            "slash_trail": {S: keys((0, Z), (0.08, Z), (0.13, ONE), (0.24, ONE), (0.34, Z), (0.38, Z)),
                            R: keys((0, (0, 0, 20)), (0.24, (0, 0, -55)), (0.38, (0, 0, -70)))},
            "sheath": hidden(0.38)})}})

    # ---------- превью (простая изометрия) ----------
    def render(cubes, angle=35, k=22):
        a = math.radians(angle); polys = []
        def proj(p):
            x, y, z = p
            xr = x * math.cos(a) + z * math.sin(a); zr = -x * math.sin(a) + z * math.cos(a)
            return (xr, -y + zr * 0.25), zr
        for (o, s, m) in cubes:
            x0, y0, z0 = o; x1, y1, z1 = (o[i] + s[i] for i in range(3))
            quads = [([(x0,y0,z1),(x1,y0,z1),(x1,y1,z1),(x0,y1,z1)], 1.0),
                     ([(x0,y0,z0),(x0,y0,z1),(x0,y1,z1),(x0,y1,z0)], 0.65),
                     ([(x0,y1,z0),(x1,y1,z0),(x1,y1,z1),(x0,y1,z1)], 1.15)]
            ox, oy = REG[m]
            base = tex.crop((ox, oy, ox + 16, oy + 16))
            for q, light in quads:
                pts = [proj(p) for p in q]
                # грани длиннее делим на полосы, чтобы был виден рисунок обмотки
                n = max(1, int((q[3][1] - q[0][1]) * 2)) if m == "wrap" else 1
                for j in range(n):
                    t0, t1 = j / n, (j + 1) / n
                    for c in range(3 if m == "wrap" else 1):
                        cn = 3 if m == "wrap" else 1
                        def at(u, v):
                            b = [pts[0][0][i] + (pts[1][0][i] - pts[0][0][i]) * u for i in (0, 1)]
                            t = [pts[3][0][i] + (pts[2][0][i] - pts[3][0][i]) * u for i in (0, 1)]
                            return (b[0] + (t[0] - b[0]) * v, b[1] + (t[1] - b[1]) * v)
                        col = base.getpixel(((c * 2 + 1) % 16, (j * 2 + 1) % 16) if m == "wrap" else (5, 5))
                        col = tuple(min(255, int(v * light)) for v in col[:3])
                        poly = [at(c / cn, t0), at((c + 1) / cn, t0), at((c + 1) / cn, t1), at(c / cn, t1)]
                        polys.append((sum(z for _, z in pts) / 4, poly, col))
        xs = [p[0] for _, pl, _ in polys for p in pl]; ys = [p[1] for _, pl, _ in polys for p in pl]
        img = Image.new("RGB", (int((max(xs)-min(xs))*k)+80, int((max(ys)-min(ys))*k)+80), (92, 104, 122))
        d = ImageDraw.Draw(img)
        for _, pl, col in sorted(polys, key=lambda t: t[0]):
            d.polygon([((x-min(xs))*k+40, (y-min(ys))*k+40) for x, y in pl], fill=col)
        return img
    return render(handle + guard + blade), render(handle + guard + sheath)

# ---------- превью всех шести: клинок и ножны ----------
rows = [build(style) for style in STYLES]
W = sum(a.width + b.width + 50 for a, b in rows) + 40
H = max(max(a.height, b.height) for a, b in rows)
canvas = Image.new("RGB", (W, H), (92, 104, 122))
x = 20
for a, b in rows:
    canvas.paste(a, (x, H - a.height)); x += a.width - 40
    canvas.paste(b, (x, H - b.height)); x += b.width + 90
(ROOT / "docs").mkdir(exist_ok=True)
canvas.crop((0, 0, x, H)).save(ROOT / "docs/preview_katanas.png")
