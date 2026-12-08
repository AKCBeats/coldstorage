#!/usr/bin/env python3
"""Gera texturas 16x16, blockstates, modelos, lang, receitas, loot tables e tags.
Rode na raiz do projeto:  python3 tools/gen_resources.py   (precisa de Pillow)."""
import json, os
from PIL import Image

MOD = "coldstorage"
R = "src/main/resources"
A = f"{R}/assets/{MOD}"
D = f"{R}/data/{MOD}"

def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        if isinstance(obj, str): f.write(obj)
        else: json.dump(obj, f, indent=2, ensure_ascii=False)

# ---------------- texturas ----------------
def tex(name, fn):
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = fn(x, y)
    os.makedirs(f"{A}/textures/block", exist_ok=True)
    img.save(f"{A}/textures/block/{name}.png")

def border(x, y): return x in (0, 15) or y in (0, 15)

# Cooler box: azul com tampa branca
BLUE, BLUE_D, WHITE, GRAY = (66,133,214,255), (40,92,170,255), (240,244,248,255), (180,190,200,255)
def cooler_side(x, y):
    if border(x, y): return BLUE_D
    if y <= 4: return WHITE            # tampa
    if y == 5: return GRAY
    return BLUE
def cooler_top(x, y):
    if border(x, y): return GRAY
    if 5 <= x <= 10 and 6 <= y <= 9: return BLUE_D   # alca
    return WHITE
def cooler_front(on):
    def f(x, y):
        c = cooler_side(x, y)
        if 6 <= x <= 9 and 3 <= y <= 4: return (60,60,70,255)        # trava
        if on and 6 <= x <= 9 and 9 <= y <= 11: return (120,255,255,255)  # luz de frio
        if (not on) and 6 <= x <= 9 and 9 <= y <= 11: return (50,70,110,255)
        return c
    return f
tex("cooler_box_side", cooler_side)
tex("cooler_box_top", cooler_top)
tex("cooler_box_front", cooler_front(False))
tex("cooler_box_front_on", cooler_front(True))

# Geladeira: cinza claro, porta com puxador
FG, FG_D, FG_L = (214,218,224,255), (150,156,166,255), (240,242,246,255)
def fr_side(x, y):
    if border(x, y): return FG_D
    return FG
def fr_top(x, y):
    if border(x, y): return FG_D
    return FG_L
def fr_front(on):
    def f(x, y):
        if border(x, y): return FG_D
        if y == 5: return FG_D                     # divisoria freezer/porta
        if x in (12, 13) and (2 <= y <= 3 or 7 <= y <= 11): return (90,96,108,255)  # puxadores
        if x == 3 and y == 2: return (80,255,120,255) if on else (60,70,60,255)     # LED
        return FG_L if y < 5 else FG
    return f
tex("fridge_side", fr_side)
tex("fridge_top", fr_top)
tex("fridge_front", fr_front(False))
tex("fridge_front_on", fr_front(True))

# ---------------- modelos / blockstates ----------------
ROT = {"north": 0, "east": 90, "south": 180, "west": 270}
for blk in ("cooler_box", "fridge"):
    for on in (False, True):
        name = blk + ("_on" if on else "")
        w(f"{A}/models/block/{name}.json", {
            "parent": "minecraft:block/orientable",
            "textures": {
                "top": f"{MOD}:block/{blk}_top",
                "front": f"{MOD}:block/{blk}_front" + ("_on" if on else ""),
                "side": f"{MOD}:block/{blk}_side",
            }})
    variants = {}
    for on in (False, True):
        for facing, y in ROT.items():
            key = f"active={'true' if on else 'false'},facing={facing}"
            v = {"model": f"{MOD}:block/{blk}" + ("_on" if on else "")}
            if y: v["y"] = y
            variants[key] = v
    w(f"{A}/blockstates/{blk}.json", {"variants": variants})
    w(f"{A}/models/item/{blk}.json", {"parent": f"{MOD}:block/{blk}"})

# ---------------- lang ----------------
w(f"{A}/lang/en_us.json", {
    f"block.{MOD}.cooler_box": "Cooler Box",
    f"block.{MOD}.fridge": "Fridge",
    f"itemGroup.{MOD}": "Cold Storage",
    f"gui.{MOD}.cold_left": "Cold left: %s",
    f"gui.{MOD}.no_ice": "No ice - food is spoiling",
    f"gui.{MOD}.energy": "%s / %s FE",
    f"gui.{MOD}.fridge_on": "Cooling",
    f"gui.{MOD}.fridge_off": "No power",
})
w(f"{A}/lang/pt_br.json", {
    f"block.{MOD}.cooler_box": "Caixa Térmica",
    f"block.{MOD}.fridge": "Geladeira",
    f"itemGroup.{MOD}": "Armazenamento Frio",
    f"gui.{MOD}.cold_left": "Frio restante: %s",
    f"gui.{MOD}.no_ice": "Sem gelo - a comida está apodrecendo",
    f"gui.{MOD}.energy": "%s / %s FE",
    f"gui.{MOD}.fridge_on": "Resfriando",
    f"gui.{MOD}.fridge_off": "Sem energia",
})

# ---------------- receitas ----------------
w(f"{D}/recipes/cooler_box.json", {
    "type": "minecraft:crafting_shaped", "category": "misc",
    "pattern": ["PPP", "ICI", "PPP"],
    "key": {"P": {"tag": "minecraft:planks"}, "I": {"item": "minecraft:iron_ingot"}, "C": {"item": "minecraft:chest"}},
    "result": {"item": f"{MOD}:cooler_box"}})
w(f"{D}/recipes/fridge.json", {
    "type": "minecraft:crafting_shaped", "category": "misc",
    "pattern": ["III", "ICI", "IRI"],
    "key": {"I": {"item": "minecraft:iron_ingot"}, "C": {"item": "minecraft:chest"}, "R": {"item": "minecraft:redstone"}},
    "result": {"item": f"{MOD}:fridge"}})

# ---------------- loot tables ----------------
for blk in ("cooler_box", "fridge"):
    w(f"{D}/loot_tables/blocks/{blk}.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": f"{MOD}:{blk}"}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

# ---------------- tags ----------------
w(f"{D}/tags/items/coolants.json", {"replace": False,
    "values": ["minecraft:ice", "minecraft:packed_ice", "minecraft:blue_ice"]})
w(f"{R}/data/minecraft/tags/blocks/mineable/pickaxe.json", {"replace": False,
    "values": [f"{MOD}:cooler_box", f"{MOD}:fridge"]})
print("recursos gerados")
