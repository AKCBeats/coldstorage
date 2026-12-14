#!/usr/bin/env python3
"""Gera texturas 16x16 (placeholders), blockstates, modelos, lang, receitas, loot tables e tags.
Rode na raiz do projeto:  python3 tools/gen_resources.py   (precisa de Pillow).
Texturas que ja existem NAO sao sobrescritas (apague o PNG se quiser regenerar o padrao)."""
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
    if os.path.exists(f"{A}/textures/block/{name}.png"):
        return  # ja existe (pode ser uma textura editada por voce): nao sobrescreve
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = fn(x, y)
    os.makedirs(f"{A}/textures/block", exist_ok=True)
    img.save(f"{A}/textures/block/{name}.png")

def border(x, y): return x in (0, 15) or y in (0, 15)

# ---- Cooler box: azul com tampa branca ----
BLUE, BLUE_D, WHITE, GRAY = (66,133,214,255), (40,92,170,255), (240,244,248,255), (180,190,200,255)
def cooler_side(x, y):
    if border(x, y): return BLUE_D
    if y <= 4: return WHITE
    if y == 5: return GRAY
    return BLUE
def cooler_top(x, y):
    if border(x, y): return GRAY
    if 5 <= x <= 10 and 6 <= y <= 9: return BLUE_D
    return WHITE
def cooler_front(on):
    def f(x, y):
        c = cooler_side(x, y)
        if 6 <= x <= 9 and 3 <= y <= 4: return (60,60,70,255)
        if on and 6 <= x <= 9 and 9 <= y <= 11: return (120,255,255,255)
        if (not on) and 6 <= x <= 9 and 9 <= y <= 11: return (50,70,110,255)
        return c
    return f
tex("cooler_box_side", cooler_side)
tex("cooler_box_top", cooler_top)
tex("cooler_box_front", cooler_front(False))
tex("cooler_box_front_on", cooler_front(True))

# ---- Geladeira (2 blocos): metade de baixo = "lower", de cima = "upper" ----
FG, FG_D, FG_L = (214,218,224,255), (150,156,166,255), (240,242,246,255)
HANDLE = (90,96,108,255)

def edge(half):
    """Bordas: a metade de cima nao tem borda embaixo e a de baixo nao tem borda em cima,
    para as duas formarem uma peca continua de 16x32."""
    def is_edge(x, y):
        if x in (0, 15): return True
        return (y == 0) if half == "upper" else (y == 15)
    return is_edge

def fr_side(half):
    e = edge(half)
    return lambda x, y: FG_D if e(x, y) else FG
def fr_top(x, y):
    return FG_D if border(x, y) else FG_L
def fr_front(half, on):
    e = edge(half)
    def f(x, y):
        if e(x, y): return FG_D
        if half == "upper":
            if x == 3 and y == 3: return (80,255,120,255) if on else (60,70,60,255)   # LED
            if x in (12, 13) and 9 <= y <= 14: return HANDLE                           # puxador do freezer
            return FG_L
        else:
            if y == 0: return FG_D                                                     # divisoria das portas
            if x in (12, 13) and 2 <= y <= 7: return HANDLE                            # puxador da porta
            return FG
    return f

tex("fridge_top", fr_top)
for half in ("lower", "upper"):
    tex(f"fridge_side_{half}", fr_side(half))
    tex(f"fridge_front_{half}", fr_front(half, False))
    tex(f"fridge_front_{half}_on", fr_front(half, True))

# ---------------- modelos / blockstates ----------------
ROT = {"north": 0, "east": 90, "south": 180, "west": 270}

# Cooler box
for on in (False, True):
    name = "cooler_box" + ("_on" if on else "")
    w(f"{A}/models/block/{name}.json", {
        "parent": "minecraft:block/orientable",
        "textures": {
            "top": f"{MOD}:block/cooler_box_top",
            "front": f"{MOD}:block/cooler_box_front" + ("_on" if on else ""),
            "side": f"{MOD}:block/cooler_box_side",
        }})
variants = {}
for on in (False, True):
    for facing, y in ROT.items():
        v = {"model": f"{MOD}:block/cooler_box" + ("_on" if on else "")}
        if y: v["y"] = y
        variants[f"active={'true' if on else 'false'},facing={facing}"] = v
w(f"{A}/blockstates/cooler_box.json", {"variants": variants})
w(f"{A}/models/item/cooler_box.json", {"parent": f"{MOD}:block/cooler_box"})

# Geladeira (half = lower/upper)
for half in ("lower", "upper"):
    for on in (False, True):
        name = f"fridge_{half}" + ("_on" if on else "")
        w(f"{A}/models/block/{name}.json", {
            "parent": "minecraft:block/orientable",
            "textures": {
                "top": f"{MOD}:block/fridge_top",
                "front": f"{MOD}:block/fridge_front_{half}" + ("_on" if on else ""),
                "side": f"{MOD}:block/fridge_side_{half}",
            }})
variants = {}
for half in ("lower", "upper"):
    for on in (False, True):
        for facing, y in ROT.items():
            v = {"model": f"{MOD}:block/fridge_{half}" + ("_on" if on else "")}
            if y: v["y"] = y
            variants[f"active={'true' if on else 'false'},facing={facing},half={half}"] = v
w(f"{A}/blockstates/fridge.json", {"variants": variants})

# Item da geladeira: modelo proprio com os dois blocos empilhados (centralizado em y=8 para o icone ficar certo)
def face(t): return {"texture": t, "uv": [0, 0, 16, 16]}
def cube(y0, half):
    faces = {
        "north": face(f"#front_{half}"),
        "east": face(f"#side_{half}"),
        "south": face(f"#side_{half}"),
        "west": face(f"#side_{half}"),
    }
    if half == "upper": faces["up"] = face("#top")
    else: faces["down"] = face("#top")
    return {"from": [0, y0, 0], "to": [16, y0 + 16, 16], "faces": faces}
w(f"{A}/models/item/fridge.json", {
    "textures": {
        "particle": f"{MOD}:block/fridge_side_lower",
        "top": f"{MOD}:block/fridge_top",
        "side_lower": f"{MOD}:block/fridge_side_lower",
        "side_upper": f"{MOD}:block/fridge_side_upper",
        "front_lower": f"{MOD}:block/fridge_front_lower",
        "front_upper": f"{MOD}:block/fridge_front_upper",
    },
    "elements": [cube(-8, "lower"), cube(8, "upper")],
    "display": {
        "gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [0.36, 0.36, 0.36]},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.2, 0.2, 0.2]},
        "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.3, 0.3, 0.3]},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.25, 0.25, 0.25]},
        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.28, 0.28, 0.28]},
        "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 0, 0], "scale": [0.28, 0.28, 0.28]},
    }})

# ---------------- lang ----------------
lang_en = {
    f"block.{MOD}.cooler_box": "Cooler Box",
    f"block.{MOD}.fridge": "Fridge",
    f"itemGroup.{MOD}": "Cold Storage",
    f"gui.{MOD}.cold_left": "Cold left: %s",
    f"gui.{MOD}.no_ice": "No ice - food is spoiling",
    f"gui.{MOD}.energy": "%s / %s FE",
    f"gui.{MOD}.fridge_on": "Cooling",
    f"gui.{MOD}.fridge_off": "No power",
}
lang_pt = {
    f"block.{MOD}.cooler_box": "Caixa Térmica",
    f"block.{MOD}.fridge": "Geladeira",
    f"itemGroup.{MOD}": "Armazenamento Frio",
    f"gui.{MOD}.cold_left": "Frio restante: %s",
    f"gui.{MOD}.no_ice": "Sem gelo - a comida está apodrecendo",
    f"gui.{MOD}.energy": "%s / %s FE",
    f"gui.{MOD}.fridge_on": "Resfriando",
    f"gui.{MOD}.fridge_off": "Sem energia",
}

# ---------------- receitas ----------------
# Cooler box:   I I I      I = barra de ferro, B = balde de agua, C = bau, W = bloco de ferro
#               B C B      Os 2 baldes de agua voltam como baldes VAZIOS (resto de crafting do proprio balde).
#               W W W
w(f"{D}/recipes/cooler_box.json", {
    "type": "minecraft:crafting_shaped", "category": "misc",
    "pattern": ["III", "BCB", "WWW"],
    "key": {"I": {"item": "minecraft:iron_ingot"}, "B": {"item": "minecraft:water_bucket"},
            "C": {"item": "minecraft:chest"}, "W": {"item": "minecraft:iron_block"}},
    "result": {"item": f"{MOD}:cooler_box"}})
# Geladeira:    I K I      K = cooler box (x2, empilhados), R = bloco de redstone
#               I K I
#               I R I
w(f"{D}/recipes/fridge.json", {
    "type": "minecraft:crafting_shaped", "category": "misc",
    "pattern": ["IKI", "IKI", "IRI"],
    "key": {"I": {"item": "minecraft:iron_ingot"}, "K": {"item": f"{MOD}:cooler_box"},
            "R": {"item": "minecraft:redstone_block"}},
    "result": {"item": f"{MOD}:fridge"}})

# ---------------- loot tables ----------------
w(f"{D}/loot_tables/blocks/cooler_box.json", {
    "type": "minecraft:block",
    "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
               "entries": [{"type": "minecraft:item", "name": f"{MOD}:cooler_box"}],
               "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
# Geladeira: so a metade de baixo dropa o item (senao dropariam 2).
w(f"{D}/loot_tables/blocks/fridge.json", {
    "type": "minecraft:block",
    "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
               "entries": [{"type": "minecraft:item", "name": f"{MOD}:fridge",
                            "conditions": [{"condition": "minecraft:block_state_property",
                                            "block": f"{MOD}:fridge",
                                            "properties": {"half": "lower"}}]}],
               "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

# ---------------- tags ----------------
w(f"{D}/tags/items/coolants.json", {"replace": False,
    "values": ["minecraft:ice", "minecraft:packed_ice", "minecraft:blue_ice"]})
pickaxe = [f"{MOD}:cooler_box", f"{MOD}:fridge"]

# ---------------- adega (sala selada, estante, climatizadores...) ----------------
import sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_adega
gen_adega.run({"w": w, "tex": tex, "A": A, "D": D, "R": R, "MOD": MOD,
               "lang_en": lang_en, "lang_pt": lang_pt, "pickaxe": pickaxe})

w(f"{A}/lang/en_us.json", lang_en)
w(f"{A}/lang/pt_br.json", lang_pt)
w(f"{R}/data/minecraft/tags/blocks/mineable/pickaxe.json", {"replace": False, "values": pickaxe})
print("recursos gerados")
