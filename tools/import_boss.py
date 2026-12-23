"""Переносит Падшего самурая из tools/source в ресурсы мода. Запуск: python tools/import_boss.py
В исходной модели координаты кубов заданы относительно точки вращения, причём у рук ось Y
направлена вниз, а голова и шлем смещены на 4 пикселя. Здесь всё переводится в абсолютные координаты."""
import json, shutil, pathlib
ROOT = pathlib.Path(__file__).resolve().parent.parent
SRC, A = ROOT / "tools/source", ROOT / "src/main/resources/assets/katana_combat"

def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2), encoding="utf-8")

ARMS = {"right_arm", "left_arm", "right_shoulder", "left_shoulder"}
LIFT = {"head": 4, "helmet": 4, "helmet_crest": 3, "helmet_horn_left": 4, "helmet_horn_right": 4}
geo = json.loads((SRC / "fallen_samurai.geo.json").read_text())
bones = geo["minecraft:geometry"][0]["bones"]
for b in bones:
    px, py, pz = b["pivot"]
    for c in b.get("cubes", []):
        x, y, z = c["origin"]
        h = c["size"][1]
        ay = py - (y + h) if b["name"] in ARMS else py + y + LIFT.get(b["name"], 0)
        c["origin"] = [round(px + x, 3), round(ay, 3), round(pz + z, 3)]

# оружие прямо в модели: в руке катана остриём вперёд, на поясе ножны (цвета из атласа самурая)
def cube(x, y, z, w, h, d, uv):
    return {"origin": [x, y, z], "size": [w, h, d], "uv": uv}
STEEL, GOLD, RED, DARK = [128, 128], [192, 0], [128, 0], [0, 128]
for b in bones:
    if b["name"] == "sword_hand_anchor":
        b["cubes"] = [cube(-6.5, 12.5, -2, 1, 1, 6, RED), cube(-7.5, 11.5, -3, 3, 3, 1, GOLD),
                      cube(-6.5, 12, -20, 1, 2, 17, [128, 64])]
    if b["name"] == "scabbard_anchor":
        b["cubes"] = [cube(4.6, 13, -4, 1, 2, 17, [64, 0]), cube(4.4, 12.7, -4.5, 2, 3, 1, GOLD)]
write(A / "geckolib/models/entity/fallen_samurai.geo.json", geo)
(A / "geckolib/animations/entity").mkdir(parents=True, exist_ok=True)
shutil.copy(SRC / "fallen_samurai.animation.json", A / "geckolib/animations/entity/fallen_samurai.animation.json")
(A / "textures/entity").mkdir(parents=True, exist_ok=True)
shutil.copy(SRC / "fallen_samurai.png", A / "textures/entity/fallen_samurai.png")

# яйцо призыва
from PIL import Image, ImageDraw
egg = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
d = ImageDraw.Draw(egg)
d.ellipse([3, 1, 12, 14], fill=(34, 30, 38, 255), outline=(12, 10, 14, 255))
for p in [(6, 5), (9, 8), (6, 11), (10, 4)]:
    d.rectangle([p, (p[0] + 1, p[1] + 1)], fill=(190, 36, 50, 255))
egg.save(A / "textures/item/fallen_samurai_spawn_egg.png")
write(A / "models/item/fallen_samurai_spawn_egg.json", {"parent": "minecraft:item/generated",
      "textures": {"layer0": "katana_combat:item/fallen_samurai_spawn_egg"}})
write(A / "items/fallen_samurai_spawn_egg.json", {"model": {"type": "minecraft:model",
      "model": "katana_combat:item/fallen_samurai_spawn_egg"}})

# добыча: уникальная катана с шансом 10% и немного закалённой стали
write(ROOT / "src/main/resources/data/katana_combat/loot_table/entities/fallen_samurai.json", {
    "type": "minecraft:entity", "pools": [
        {"rolls": 1, "conditions": [{"condition": "minecraft:killed_by_player"},
                                    {"condition": "minecraft:random_chance", "chance": 0.1}],
         "entries": [{"type": "minecraft:item", "name": "katana_combat:fallen_katana"}]},
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "katana_combat:tempered_steel",
            "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 4}}]}]}]})
