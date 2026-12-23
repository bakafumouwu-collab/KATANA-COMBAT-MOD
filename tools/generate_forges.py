"""Модели, текстуры, рецепты и лут четырёх кузниц + закалённая сталь. Запуск: python tools/generate_forges.py"""
import json, random, pathlib
from PIL import Image, ImageDraw

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / "src/main/resources"
A, D = RES / "assets/katana_combat", RES / "data/katana_combat"

def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2), encoding="utf-8")

# имя: (корпус, металл, свечение)
FORGES = {
    "basic_forge": ((122, 118, 112), (92, 96, 104), (255, 140, 40)),
    "demonic_forge": ((34, 22, 28), (74, 40, 46), (235, 30, 45)),
    "frost_forge": ((120, 165, 205), (205, 232, 245), (90, 225, 255)),
    "advanced_forge": ((44, 48, 60), (130, 138, 156), (150, 80, 255)),
}
def texture(color, seed, bricks=False, noise=10):
    r = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            d = r.randint(-noise, noise)
            if bricks and (y % 5 == 4 or (x + (y // 5) * 4) % 8 == 7):
                d -= 28
            img.putpixel((x, y), tuple(max(0, min(255, c + d)) for c in color) + (255,))
    return img

def el(a, b, tex):
    return {"from": a, "to": b, "faces": {f: {"texture": "#" + tex}
            for f in ("north", "south", "east", "west", "up", "down")}}
ELEMENTS = [
    el([1, 0, 1], [15, 5, 15], "body"),       # основание
    el([3, 5, 3], [13, 9, 13], "body"),       # горн
    el([5, 6, 2.8], [11, 8, 3], "glow"),      # топка спереди
    el([2, 9, 4], [14, 11, 12], "metal"),     # верх наковальни
    el([0, 9.5, 6], [2, 11, 10], "metal"),    # рог
    el([4, 11, 7.5], [12, 11.4, 8.5], "glow"),  # раскалённая заготовка
    el([1, 5, 1], [3, 8, 3], "metal"), el([13, 5, 1], [15, 8, 3], "metal"),
    el([1, 5, 13], [3, 8, 15], "metal"), el([13, 5, 13], [15, 8, 15], "metal"),
]

# уникальные детали
EXTRA = {
    "basic_forge": [el([11, 9, 12], [14, 16, 15], "body"), el([10.5, 16, 11.5], [14.5, 17, 15.5], "metal")],  # труба
    "demonic_forge": [el([1, 8, 1], [3, 13, 3], "metal"), el([13, 8, 1], [15, 13, 3], "metal"),       # рога
                      el([1.5, 13, 1.5], [2.5, 16, 2.5], "glow"), el([13.5, 13, 1.5], [14.5, 16, 2.5], "glow")],
    "frost_forge": [el([1, 8, 12], [4, 15, 15], "glow"), el([4, 5, 13], [6, 11, 15], "metal"),        # кристаллы
                    el([12, 8, 13], [14, 13, 15], "glow")],
    "advanced_forge": [el([2, 5, 13], [3, 17, 14], "metal"), el([13, 5, 13], [14, 17, 14], "metal"),   # арка с катушкой
                       el([2, 17, 13], [14, 18, 14], "metal"), el([6, 14, 12.5], [10, 17, 14.5], "glow")],
}
textures = {}
for i, (name, (body, metal, glow)) in enumerate(FORGES.items()):
    t = {"body": texture(body, i, bricks=True), "metal": texture(metal, i + 10, noise=6),
         "glow": texture(glow, i + 20, noise=22)}
    textures[name] = t
    (A / "textures/block").mkdir(parents=True, exist_ok=True)
    for key, img in t.items():
        img.save(A / f"textures/block/{name}_{key}.png")
    refs = {k: f"katana_combat:block/{name}_{k}" for k in t}
    refs["particle"] = refs["body"]
    write(A / f"models/block/{name}.json", {"parent": "minecraft:block/block", "textures": refs, "elements": ELEMENTS + EXTRA[name]})
    write(A / f"blockstates/{name}.json", {"variants": {"": {"model": f"katana_combat:block/{name}"}}})
    write(A / f"items/{name}.json", {"model": {"type": "minecraft:model", "model": f"katana_combat:block/{name}"}})
    write(D / f"loot_table/blocks/{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1,
          "entries": [{"type": "minecraft:item", "name": f"katana_combat:{name}"}],
          "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

write(RES / "data/minecraft/tags/block/mineable/pickaxe.json",
      {"values": [f"katana_combat:{n}" for n in FORGES]})

def shaped(name, pattern, key):
    write(D / f"recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "misc",
          "pattern": pattern, "key": {k: ("katana_combat:" if v.endswith("_forge") else "minecraft:") + v
                                      for k, v in key.items()},
          "result": {"id": f"katana_combat:{name}"}})
# ТЗ: 5 железа (всего 10 предметов) -> 4, чтобы влезло в сетку 3x3
shaped("basic_forge", ["III", "IAB", "BBF"], {"I": "iron_ingot", "A": "anvil", "B": "stone_bricks", "F": "furnace"})
shaped("demonic_forge", ["NCN", "RFE", "NCN"], {"N": "netherite_ingot", "C": "crying_obsidian",
       "R": "blaze_rod", "F": "basic_forge", "E": "echo_shard"})
shaped("frost_forge", ["ADA", "IFM", "ADA"], {"A": "blue_ice", "D": "diamond", "I": "iron_block",
       "F": "basic_forge", "M": "amethyst_shard"})
# ТЗ: всего 13 предметов -> редстоун 4 -> 1, железные блоки 2 -> 1
shaped("advanced_forge", ["NCN", "RFI", "NBN"], {"N": "netherite_ingot", "C": "comparator", "R": "redstone",
       "F": "basic_forge", "I": "iron_block", "B": "redstone_block"})

# закалённая сталь
steel = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
d = ImageDraw.Draw(steel)
d.polygon([(1, 9), (9, 4), (15, 7), (7, 13)], fill=(150, 165, 188, 255), outline=(52, 60, 78, 255))
d.line([(3, 9), (9, 5)], fill=(225, 236, 250, 255))
(A / "textures/item").mkdir(parents=True, exist_ok=True)
steel.save(A / "textures/item/tempered_steel.png")
write(A / "models/item/tempered_steel.json", {"parent": "minecraft:item/generated",
      "textures": {"layer0": "katana_combat:item/tempered_steel"}})
write(A / "items/tempered_steel.json", {"model": {"type": "minecraft:model", "model": "katana_combat:item/tempered_steel"}})

# превью кузниц (изометрия)
def iso(x, y, z, k=11):
    return ((x - z) * 0.866 * k, ((x + z) * 0.5 - y) * k)
canvas = Image.new("RGB", (1360, 420), (92, 104, 122))
d = ImageDraw.Draw(canvas)
for n, name in enumerate(FORGES):
    # разворачиваем топкой к зрителю: z -> 16 - z
    boxes = []
    for e in ELEMENTS + EXTRA[name]:
        a, b = e["from"], e["to"]
        boxes.append(([a[0], a[1], 16 - b[2]], [b[0], b[1], 16 - a[2]], e["faces"]["up"]["texture"][1:]))
    boxes.sort(key=lambda q: (q[0][1], q[0][0] + q[0][2]))
    for a, b, key in boxes:
        col = textures[name][key].getpixel((3, 2))[:3]
        x0, y0, z0 = a; x1, y1, z1 = b
        for quad, light in (([(x0,y1,z0),(x1,y1,z0),(x1,y1,z1),(x0,y1,z1)], 1.18),
                            ([(x0,y0,z1),(x1,y0,z1),(x1,y1,z1),(x0,y1,z1)], 0.95),
                            ([(x1,y0,z0),(x1,y0,z1),(x1,y1,z1),(x1,y1,z0)], 0.68)):
            pts = [iso(*p) for p in quad]
            d.polygon([(px + 180 + n * 330, py + 230) for px, py in pts],
                      fill=tuple(min(255, int(c * light)) for c in col))
canvas.save(ROOT / "docs/preview_forges.png")
