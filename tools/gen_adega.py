"""Recursos da adega (sala selada, estante, climatizadores, passagens, porta).
Chamado por gen_resources.py. Texturas que ja existem NAO sao sobrescritas."""
import os, random
from PIL import Image

ROT = {"north": 0, "east": 90, "south": 180, "west": 270}


def run(c):
    w, tex, A, D, R, MOD = c["w"], c["tex"], c["A"], c["D"], c["R"], c["MOD"]

    # ------------------------------------------------------------------ texturas
    def tex_item(name, fn):
        path = f"{A}/textures/item/{name}.png"
        if os.path.exists(path):
            return
        img = Image.new("RGBA", (16, 16))
        px = img.load()
        for y in range(16):
            for x in range(16):
                px[x, y] = fn(x, y)
        os.makedirs(os.path.dirname(path), exist_ok=True)
        img.save(path)

    def shade(col, d):
        return tuple(max(0, min(255, v + d)) for v in col[:3]) + (255,)

    def noise(x, y, k=0):
        return random.Random(x * 31 + y * 17 + k * 101).randint(-12, 12)

    BASE, MORTAR = (176, 102, 66), (112, 62, 42)

    def sealed(x, y):
        row = y // 5
        cx = (x + (row % 2) * 4) % 8
        if y % 5 == 0 or cx == 0:
            return shade(MORTAR, noise(x, y) // 2)
        return shade(BASE, noise(x, y))

    tex("sealed_block", sealed)

    def conduit(kind):
        def f(x, y):
            base = sealed(x, y)
            edge = x in (0, 15) or y in (0, 15)
            if 4 <= x <= 11 and 4 <= y <= 11:
                if edge:
                    return base
                if kind == "energy":
                    if (x, y) in [(8, 5), (7, 6), (7, 7), (8, 8), (7, 9), (8, 10), (9, 8), (8, 7)]:
                        return (255, 215, 60, 255)
                    return (58, 58, 68, 255)
                dx, dy = x - 7.5, y - 7.5
                if dx * dx + dy * dy <= 12:
                    return (70, 140, 230, 255)
                return (58, 58, 68, 255)
            return base
        return f
    tex("energy_conduit", conduit("energy"))
    tex("fluid_conduit", conduit("fluid"))

    def wood(x, y):
        base = (162, 130, 78)
        if y % 4 == 3:
            return shade((110, 82, 44), noise(x, y) // 3)
        return shade(base, noise(x, y, 1) // 2)
    tex("shelf_wood", wood)

    METAL, METAL_D, DARK = (150, 156, 166), (96, 102, 112), (58, 62, 72)

    def clim_side(x, y):
        if x in (0, 15) or y in (0, 15):
            return shade(METAL_D, 0) + ()
        return shade(METAL, noise(x, y, 2) // 3)
    def clim_top(x, y):
        if x in (0, 15) or y in (0, 15):
            return shade(METAL_D, 0)
        if y % 3 == 1 and 2 <= x <= 13:
            return shade(DARK, 0)
        return shade(METAL, noise(x, y, 3) // 3)

    def clim_front(kind, on):
        def f(x, y):
            if x in (0, 15) or y in (0, 15):
                return shade(METAL_D, 0)
            if 3 <= x <= 12 and 3 <= y <= 12:
                if kind == "energy":
                    bolt = [(8, 4), (7, 5), (7, 6), (6, 7), (8, 7), (7, 8), (7, 9), (6, 10), (8, 9)]
                    if (x, y) in bolt:
                        return (255, 220, 70, 255) if on else (140, 60, 50, 255)
                else:
                    dx, dy = x - 7.5, y - 8.5
                    if dx * dx + dy * dy * 0.7 <= 7:
                        return (110, 225, 255, 255) if on else (50, 90, 150, 255)
                return shade(DARK, 0)
            return shade(METAL, noise(x, y, 4) // 3)
        return f
    def clim_bottom(kind):
        def f(x, y):
            if x in (0, 15) or y in (0, 15):
                return shade(METAL_D, -20)
            if kind == "energy":
                if (x, y) in [(2, 2), (13, 2), (2, 13), (13, 13)]:
                    return (230, 190, 70, 255)                    # parafusos dourados
                if (x + y) % 4 == 0 and 3 <= x <= 12 and 3 <= y <= 12:
                    return shade(DARK, 0)                         # listras de aviso
                return shade((84, 88, 98), noise(x, y, 9) // 3)
            dx, dy = x - 7.5, y - 7.5
            if dx * dx + dy * dy <= 10:
                return shade((36, 56, 90), 0) if dx * dx + dy * dy > 3 else (20, 30, 52, 255)   # ralo
            return shade((74, 88, 112), noise(x, y, 10) // 3)
        return f

    for kind in ("energy", "water"):
        tex(f"climatizer_{kind}_bottom", clim_bottom(kind))
        tex(f"climatizer_{kind}_top", clim_top)
        tex(f"climatizer_{kind}_side", clim_side)
        tex(f"climatizer_{kind}_front", clim_front(kind, False))
        tex(f"climatizer_{kind}_front_on", clim_front(kind, True))

    def door_tex(half, base=BASE, border=MORTAR):
        def f(x, y):
            if x in (0, 15) or (half == "top" and y == 0) or (half == "bottom" and y == 15):
                return shade(border, 0)
            if 3 <= x <= 12 and ((half == "top" and 3 <= y <= 14) or (half == "bottom" and 1 <= y <= 12)):
                edge = x in (3, 12) or y in ((3, 14) if half == "top" else (1, 12))
                return shade(base, -26 if edge else noise(x, y, 5))
            if half == "bottom" and x in (13, 14) and y in (6, 7):
                return (50, 36, 30, 255)
            return shade(base, noise(x, y, 6))
        return f
    tex("sealed_door_top", door_tex("top"))
    tex("sealed_door_bottom", door_tex("bottom"))
    RAW, RAW_D = (190, 165, 130), (128, 110, 86)
    tex("coated_door_top", door_tex("top", RAW, RAW_D))
    tex("coated_door_bottom", door_tex("bottom", RAW, RAW_D))

    def raw_cobble(x, y):
        r = random.Random(x * 13 + y * 7)
        if r.random() < 0.38:
            return shade((184, 160, 126), r.randint(-10, 10))     # argila crua
        return shade((124, 124, 124), r.randint(-14, 14))          # pedra
    tex("coated_cobblestone", raw_cobble)

    def door_item(col, handle):
        def f(x, y):
            if 4 <= x <= 11 and 1 <= y <= 14:
                if x in (4, 11) or y in (1, 14) or y == 7:
                    return shade(col, -36)
                if handle and x == 9 and y in (8, 9):
                    return (50, 36, 30, 255)
                return shade(col, noise(x, y, 7) // 2)
            return (0, 0, 0, 0)
        return f
    tex_item("coated_door", door_item((190, 165, 130), False))
    tex_item("sealed_door", door_item(BASE, True))

    # termometro de parede: arte em x 5..10, y 1..14 (o resto e moldura)
    FRAME = (70, 74, 84)
    def thermo(hot):
        liquid = (222, 52, 40) if hot else (62, 132, 232)
        def f(x, y):
            if not (5 <= x <= 10 and 1 <= y <= 14):
                return shade(FRAME, 0)
            if x in (5, 10) or y in (1, 14):
                return (110, 116, 126, 255)                       # borda da placa
            if x in (7, 8) and 2 <= y <= 9:                       # tubo de vidro
                top = 3 if hot else 7                             # quente = coluna alta, frio = baixa
                return liquid + (255,) if y >= top else (236, 241, 246, 255)
            if 6 <= x <= 9 and 10 <= y <= 13 and not (x in (6, 9) and y in (10, 13)):
                return liquid + (255,)                            # bulbo
            if x == 6 and y in (3, 5, 7):
                return (80, 80, 92, 255)                          # marcas de escala
            return (212, 216, 222, 255)
        return f
    tex("thermometer_hot", thermo(True))
    tex("thermometer_cold", thermo(False))

    def thermo_icon(x, y):
        if x in (7, 8) and 1 <= y <= 9:
            return (62, 132, 232, 255) if y >= 4 else (236, 241, 246, 255)
        if 5 <= x <= 10 and 9 <= y <= 14 and not (x in (5, 10) and y in (9, 14)):
            return (62, 132, 232, 255)
        if x in (6, 9) and 0 <= y <= 9:
            return (90, 96, 108, 255)
        if y == 0 and x in (7, 8):
            return (90, 96, 108, 255)
        if x in (4, 11) and 10 <= y <= 13:
            return (90, 96, 108, 255)
        if y == 15 and x in (6, 7, 8, 9):
            return (90, 96, 108, 255)
        return (0, 0, 0, 0)
    tex_item("thermometer", thermo_icon)

    def upgrade_icon(x, y):
        if 2 <= x <= 13 and 3 <= y <= 12:
            if x in (2, 13) or y in (3, 12):
                return (24, 90, 50, 255)
            if 5 <= x <= 10 and 5 <= y <= 10:
                return (40, 44, 52, 255) if (x, y) != (7, 7) else (120, 230, 150, 255)
            return shade((46, 150, 86), noise(x, y, 8) // 3)
        if y in (4, 6, 9, 11) and x in (0, 1, 14, 15):
            return (230, 190, 70, 255)                            # pinos dourados
        return (0, 0, 0, 0)
    tex_item("efficiency_upgrade", upgrade_icon)

    # ------------------------------------------------------------------ modelos / blockstates
    def cube_all(name, texname):
        w(f"{A}/models/block/{name}.json", {"parent": "minecraft:block/cube_all",
                                            "textures": {"all": f"{MOD}:block/{texname}"}})

    def simple_state(name, model):
        w(f"{A}/blockstates/{name}.json", {"variants": {"": {"model": f"{MOD}:block/{model}"}}})

    def item_parent(name, parent):
        w(f"{A}/models/item/{name}.json", {"parent": parent})

    def item_generated(name):
        w(f"{A}/models/item/{name}.json", {"parent": "minecraft:item/generated",
                                           "textures": {"layer0": f"{MOD}:item/{name}"}})

    T = f"{MOD}:block/sealed_block"

    # bloco selado
    cube_all("sealed_block", "sealed_block")
    simple_state("sealed_block", "sealed_block")
    item_parent("sealed_block", f"{MOD}:block/sealed_block")

    # passagens: como um tronco. "end" (frente e tras) = arte da passagem; as 4 laterais = bloco selado
    for n in ("energy_conduit", "fluid_conduit"):
        w(f"{A}/models/block/{n}.json", {"parent": "minecraft:block/cube_column",
                                         "textures": {"end": f"{MOD}:block/{n}", "side": T}})
        w(f"{A}/blockstates/{n}.json", {"variants": {
            "axis=y": {"model": f"{MOD}:block/{n}"},
            "axis=z": {"model": f"{MOD}:block/{n}", "x": 90},
            "axis=x": {"model": f"{MOD}:block/{n}", "x": 90, "y": 90}}})
        item_parent(n, f"{MOD}:block/{n}")

    # escada
    for m, parent in (("sealed_stairs", "stairs"), ("sealed_stairs_inner", "inner_stairs"), ("sealed_stairs_outer", "outer_stairs")):
        w(f"{A}/models/block/{m}.json", {"parent": f"minecraft:block/{parent}",
                                         "textures": {"bottom": T, "top": T, "side": T}})
    base_rot = {"east": 0, "south": 90, "west": 180, "north": 270}
    variants = {}
    for facing, base in base_rot.items():
        for half in ("bottom", "top"):
            for shape in ("straight", "inner_left", "inner_right", "outer_left", "outer_right"):
                model = {"straight": "sealed_stairs", "inner": "sealed_stairs_inner", "outer": "sealed_stairs_outer"}[shape.split("_")[0]]
                left = shape.endswith("left")
                right = shape.endswith("right")
                if half == "bottom":
                    y = base - 90 if left else base
                    x = 0
                else:
                    y = base + 90 if right else base
                    x = 180
                y %= 360
                v = {"model": f"{MOD}:block/{model}"}
                if x: v["x"] = x
                if y: v["y"] = y
                if x or y: v["uvlock"] = True
                variants[f"facing={facing},half={half},shape={shape}"] = v
    w(f"{A}/blockstates/sealed_stairs.json", {"variants": variants})
    item_parent("sealed_stairs", f"{MOD}:block/sealed_stairs")

    # laje
    w(f"{A}/models/block/sealed_slab.json", {"parent": "minecraft:block/slab", "textures": {"bottom": T, "top": T, "side": T}})
    w(f"{A}/models/block/sealed_slab_top.json", {"parent": "minecraft:block/slab_top", "textures": {"bottom": T, "top": T, "side": T}})
    w(f"{A}/blockstates/sealed_slab.json", {"variants": {
        "type=bottom": {"model": f"{MOD}:block/sealed_slab"},
        "type=top": {"model": f"{MOD}:block/sealed_slab_top"},
        "type=double": {"model": f"{MOD}:block/sealed_block"}}})
    item_parent("sealed_slab", f"{MOD}:block/sealed_slab")

    # muro
    w(f"{A}/models/block/sealed_wall_post.json", {"parent": "minecraft:block/template_wall_post", "textures": {"wall": T}})
    w(f"{A}/models/block/sealed_wall_side.json", {"parent": "minecraft:block/template_wall_side", "textures": {"wall": T}})
    w(f"{A}/models/block/sealed_wall_side_tall.json", {"parent": "minecraft:block/template_wall_side_tall", "textures": {"wall": T}})
    w(f"{A}/models/block/sealed_wall_inventory.json", {"parent": "minecraft:block/wall_inventory", "textures": {"wall": T}})
    multipart = [{"when": {"up": "true"}, "apply": {"model": f"{MOD}:block/sealed_wall_post"}}]
    for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for height, model in (("low", "sealed_wall_side"), ("tall", "sealed_wall_side_tall")):
            apply = {"model": f"{MOD}:block/{model}", "uvlock": True}
            if y: apply["y"] = y
            multipart.append({"when": {side: height}, "apply": apply})
    w(f"{A}/blockstates/sealed_wall.json", {"multipart": multipart})
    item_parent("sealed_wall", f"{MOD}:block/sealed_wall_inventory")

    # bloco de pedregulho cru (colocavel, nao sela)
    cube_all("coated_cobblestone", "coated_cobblestone")
    simple_state("coated_cobblestone", "coated_cobblestone")
    item_parent("coated_cobblestone", f"{MOD}:block/coated_cobblestone")

    # portas (selada e crua usam o mesmo conjunto de modelos/estados)
    def door_assets(name):
        for hname in ("bottom", "top"):
            for hinge in ("left", "right"):
                for op in (False, True):
                    suffix = f"{hname}_{hinge}" + ("_open" if op else "")
                    w(f"{A}/models/block/{name}_{suffix}.json", {
                        "parent": f"minecraft:block/door_{suffix}",
                        "textures": {"bottom": f"{MOD}:block/{name}_bottom", "top": f"{MOD}:block/{name}_top"}})
        variants = {}
        for facing, base in base_rot.items():
            for half, hname in (("lower", "bottom"), ("upper", "top")):
                for hinge in ("left", "right"):
                    for op in (False, True):
                        y = base if not op else (base + 90 if hinge == "left" else base - 90)
                        y %= 360
                        suffix = f"{hname}_{hinge}" + ("_open" if op else "")
                        v = {"model": f"{MOD}:block/{name}_{suffix}"}
                        if y: v["y"] = y
                        variants[f"facing={facing},half={half},hinge={hinge},open={'true' if op else 'false'}"] = v
        w(f"{A}/blockstates/{name}.json", {"variants": variants})
        item_generated(name)
    door_assets("sealed_door")
    door_assets("coated_door")

    # estante (modelo com elementos: frente aberta no norte)
    def box(f, t):
        return {"from": f, "to": t, "faces": {d: {"texture": "#wood"} for d in ("north", "south", "east", "west", "up", "down")}}
    w(f"{A}/models/block/shelf.json", {
        "parent": "minecraft:block/block",
        "textures": {"wood": f"{MOD}:block/shelf_wood", "particle": f"{MOD}:block/shelf_wood"},
        "elements": [
            box([0, 0, 14], [16, 16, 16]),   # fundo
            box([0, 0, 8], [2, 16, 14]),     # lateral esquerda
            box([14, 0, 8], [16, 16, 14]),   # lateral direita
            box([2, 0, 8], [14, 2, 14]),     # base
            box([2, 7, 8], [14, 9, 14]),     # prateleira do meio
            box([2, 14, 8], [14, 16, 14]),   # topo
        ]})
    w(f"{A}/blockstates/shelf.json", {"variants": {
        f"facing={f}": ({"model": f"{MOD}:block/shelf", "y": y} if y else {"model": f"{MOD}:block/shelf"})
        for f, y in ROT.items()}})
    item_parent("shelf", f"{MOD}:block/shelf")

    # climatizadores
    for kind in ("energy", "water"):
        for on in (False, True):
            w(f"{A}/models/block/climatizer_{kind}{'_on' if on else ''}.json", {
                "parent": "minecraft:block/orientable_with_bottom",
                "textures": {"top": f"{MOD}:block/climatizer_{kind}_top",
                             "bottom": f"{MOD}:block/climatizer_{kind}_bottom",
                             "front": f"{MOD}:block/climatizer_{kind}_front" + ("_on" if on else ""),
                             "side": f"{MOD}:block/climatizer_{kind}_side"}})
        variants = {}
        for on in (False, True):
            for facing, y in ROT.items():
                v = {"model": f"{MOD}:block/climatizer_{kind}" + ("_on" if on else "")}
                if y: v["y"] = y
                variants[f"active={'true' if on else 'false'},facing={facing}"] = v
        w(f"{A}/blockstates/climatizer_{kind}.json", {"variants": variants})
        item_parent(f"climatizer_{kind}", f"{MOD}:block/climatizer_{kind}")

    # termometro: placa fina (6x14x2) presa na parede; a frente (norte) mostra a arte da textura
    def thermo_model(name, texname):
        t = f"{MOD}:block/{texname}"
        side = {"uv": [0, 0, 2, 2], "texture": "#t"}
        w(f"{A}/models/block/{name}.json", {
            "textures": {"t": t, "particle": t},
            "elements": [{"from": [5, 1, 14], "to": [11, 15, 16], "faces": {
                "north": {"uv": [5, 1, 11, 15], "texture": "#t"},
                "south": side, "east": side, "west": side, "up": side, "down": side}}]})
    thermo_model("thermometer_hot", "thermometer_hot")
    thermo_model("thermometer_cold", "thermometer_cold")
    variants = {}
    for sealed in (False, True):
        for facing, y in ROT.items():
            v = {"model": f"{MOD}:block/thermometer_" + ("cold" if sealed else "hot")}
            if y: v["y"] = y
            variants[f"facing={facing},sealed={'true' if sealed else 'false'}"] = v
    w(f"{A}/blockstates/thermometer.json", {"variants": variants})
    item_generated("thermometer")
    item_generated("efficiency_upgrade")

    # ------------------------------------------------------------------ loot tables
    def self_drop(name):
        w(f"{D}/loot_tables/blocks/{name}.json", {
            "type": "minecraft:block",
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                       "entries": [{"type": "minecraft:item", "name": f"{MOD}:{name}"}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    for n in ("sealed_block", "sealed_stairs", "sealed_wall", "energy_conduit", "fluid_conduit",
              "shelf", "climatizer_energy", "climatizer_water", "coated_cobblestone", "thermometer"):
        self_drop(n)
    w(f"{D}/loot_tables/blocks/sealed_slab.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{
            "type": "minecraft:item", "name": f"{MOD}:sealed_slab",
            "functions": [
                {"function": "minecraft:set_count", "count": 2.0, "add": False,
                 "conditions": [{"condition": "minecraft:block_state_property", "block": f"{MOD}:sealed_slab",
                                 "properties": {"type": "double"}}]},
                {"function": "minecraft:explosion_decay"}]}]}]})
    for dn in ("sealed_door", "coated_door"):
        w(f"{D}/loot_tables/blocks/{dn}.json", {
            "type": "minecraft:block",
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                       "entries": [{"type": "minecraft:item", "name": f"{MOD}:{dn}",
                                    "conditions": [{"condition": "minecraft:block_state_property",
                                                    "block": f"{MOD}:{dn}", "properties": {"half": "lower"}}]}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

    # ------------------------------------------------------------------ receitas (RASCUNHOS: serao revisadas)
    def i(x): return {"item": x}
    def t(x): return {"tag": x}

    def shapeless(name, ingredients, result, count=1):
        w(f"{D}/recipes/{name}.json", {"type": "minecraft:crafting_shapeless", "category": "misc",
                                       "ingredients": ingredients, "result": {"item": result, "count": count}})

    def shaped(name, pattern, key, result, count=1):
        w(f"{D}/recipes/{name}.json", {"type": "minecraft:crafting_shaped", "category": "building",
                                       "pattern": pattern, "key": key, "result": {"item": result, "count": count}})

    def smelting(name, ing, result, xp=0.1, time=200):
        w(f"{D}/recipes/{name}.json", {"type": "minecraft:smelting", "category": "blocks",
                                       "ingredient": i(ing), "result": result, "experience": xp, "cookingtime": time})

    def stonecut(name, result, count):
        w(f"{D}/recipes/{name}.json", {"type": "minecraft:stonecutting", "ingredient": i(f"{MOD}:sealed_block"),
                                       "result": result, "count": count})

    S = f"{MOD}:sealed_block"
    # 2 pedregulhos + 2 argilas em diagonal (2x2) -> 4 pedregulhos revestidos
    shaped("coated_cobblestone", ["CL", "LC"], {"C": i("minecraft:cobblestone"), "L": i("minecraft:clay_ball")},
           f"{MOD}:coated_cobblestone", 4)
    smelting("sealed_block_from_smelting", f"{MOD}:coated_cobblestone", S)
    # porta de madeira cercada por 8 argilas
    shaped("coated_door", ["LLL", "LDL", "LLL"], {"L": i("minecraft:clay_ball"), "D": t("minecraft:wooden_doors")},
           f"{MOD}:coated_door")
    smelting("sealed_door_from_smelting", f"{MOD}:coated_door", f"{MOD}:sealed_door")
    # coluna do meio: redstone (ou balde vazio) / bloco selado / funil
    shaped("energy_conduit", ["R", "S", "H"], {"R": i("minecraft:redstone"), "S": i(S), "H": i("minecraft:hopper")},
           f"{MOD}:energy_conduit")
    shaped("fluid_conduit", ["B", "S", "H"], {"B": i("minecraft:bucket"), "S": i(S), "H": i("minecraft:hopper")},
           f"{MOD}:fluid_conduit")
    shaped("sealed_stairs", ["S  ", "SS ", "SSS"], {"S": i(S)}, f"{MOD}:sealed_stairs", 4)
    shaped("sealed_slab", ["SSS"], {"S": i(S)}, f"{MOD}:sealed_slab", 6)
    shaped("sealed_wall", ["SSS", "SSS"], {"S": i(S)}, f"{MOD}:sealed_wall", 6)
    stonecut("sealed_stairs_from_stonecutting", f"{MOD}:sealed_stairs", 1)
    stonecut("sealed_slab_from_stonecutting", f"{MOD}:sealed_slab", 2)
    stonecut("sealed_wall_from_stonecutting", f"{MOD}:sealed_wall", 1)
    shaped("shelf", ["PPP", "C C", "PPP"], {"P": t("minecraft:planks"), "C": i("minecraft:clay_ball")}, f"{MOD}:shelf")
    shaped("climatizer_energy", ["ISI", "SRS", "ISI"],
           {"I": i("minecraft:iron_ingot"), "S": i(S), "R": i("minecraft:redstone_block")}, f"{MOD}:climatizer_energy")
    shaped("climatizer_water", ["ISI", "SCS", "ISI"],
           {"I": i("minecraft:iron_ingot"), "S": i(S), "C": i("minecraft:cauldron")}, f"{MOD}:climatizer_water")

    shaped("thermometer", ["G", "R", "I"],
           {"G": i("minecraft:glass_pane"), "R": i("minecraft:redstone"), "I": i("minecraft:iron_ingot")},
           f"{MOD}:thermometer")
    shaped("efficiency_upgrade", ["RIR", "IGI", "RIR"],
           {"R": i("minecraft:redstone"), "I": i("minecraft:iron_ingot"), "G": i("minecraft:gold_ingot")},
           f"{MOD}:efficiency_upgrade")

    # ------------------------------------------------------------------ estantes por madeira (textura = tabuas do vanilla)
    WOODS = [("oak", "Oak", "Carvalho"), ("spruce", "Spruce", "Pinheiro"), ("birch", "Birch", "Bétula"),
             ("jungle", "Jungle", "Selva"), ("acacia", "Acacia", "Acácia"), ("dark_oak", "Dark Oak", "Carvalho-escuro"),
             ("mangrove", "Mangrove", "Mangue"), ("cherry", "Cherry", "Cerejeira"), ("bamboo", "Bamboo", "Bambu"),
             ("crimson", "Crimson", "Carmesim"), ("warped", "Warped", "Distorcido")]
    for wood, en_name, pt_name in WOODS:
        name = f"shelf_{wood}"
        planks = f"minecraft:block/{wood}_planks"
        def wbox(f, t):
            return {"from": f, "to": t, "faces": {d: {"texture": "#wood"} for d in ("north", "south", "east", "west", "up", "down")}}
        w(f"{A}/models/block/{name}.json", {
            "parent": "minecraft:block/block",
            "textures": {"wood": planks, "particle": planks},
            "elements": [
                wbox([0, 0, 14], [16, 16, 16]), wbox([0, 0, 8], [2, 16, 14]), wbox([14, 0, 8], [16, 16, 14]),
                wbox([2, 0, 8], [14, 2, 14]), wbox([2, 7, 8], [14, 9, 14]), wbox([2, 14, 8], [14, 16, 14])]})
        w(f"{A}/blockstates/{name}.json", {"variants": {
            f"facing={f}": ({"model": f"{MOD}:block/{name}", "y": y} if y else {"model": f"{MOD}:block/{name}"})
            for f, y in ROT.items()}})
        item_parent(name, f"{MOD}:block/{name}")
        self_drop(name)
        shaped(name, ["PPP", "C C", "PPP"], {"P": i(f"minecraft:{wood}_planks"), "C": i("minecraft:clay_ball")}, f"{MOD}:{name}")
        c["lang_en"][f"block.{MOD}.{name}"] = f"Cellar Shelf ({en_name})"
        c["lang_pt"][f"block.{MOD}.{name}"] = f"Estante de Adega ({pt_name})"

    # ------------------------------------------------------------------ tags
    w(f"{R}/data/minecraft/tags/blocks/mineable/axe.json", {"replace": False,
                                                              "values": [f"{MOD}:shelf"] + [f"{MOD}:shelf_{wd}" for wd, _, _ in WOODS]})
    w(f"{R}/data/minecraft/tags/blocks/stairs.json", {"replace": False, "values": [f"{MOD}:sealed_stairs"]})
    w(f"{R}/data/minecraft/tags/blocks/slabs.json", {"replace": False, "values": [f"{MOD}:sealed_slab"]})
    w(f"{R}/data/minecraft/tags/blocks/walls.json", {"replace": False, "values": [f"{MOD}:sealed_wall"]})
    w(f"{R}/data/minecraft/tags/blocks/doors.json", {"replace": False, "values": [f"{MOD}:sealed_door", f"{MOD}:coated_door"]})
    w(f"{D}/tags/items/shelf_food.json", {"replace": False, "values": ["minecraft:cake"]})
    c["pickaxe"].extend([f"{MOD}:sealed_block", f"{MOD}:sealed_stairs", f"{MOD}:sealed_slab", f"{MOD}:sealed_wall",
                         f"{MOD}:sealed_door", f"{MOD}:energy_conduit", f"{MOD}:fluid_conduit",
                         f"{MOD}:coated_cobblestone", f"{MOD}:coated_door",
                         f"{MOD}:climatizer_energy", f"{MOD}:climatizer_water"])

    # ------------------------------------------------------------------ lang
    c["lang_en"].update({
        f"block.{MOD}.sealed_block": "Sealed Block",
        f"block.{MOD}.sealed_stairs": "Sealed Stairs",
        f"block.{MOD}.sealed_slab": "Sealed Slab",
        f"block.{MOD}.sealed_wall": "Sealed Wall",
        f"block.{MOD}.sealed_door": "Sealed Door",
        f"block.{MOD}.energy_conduit": "Energy Passthrough",
        f"block.{MOD}.fluid_conduit": "Fluid Passthrough",
        f"block.{MOD}.shelf": "Cellar Shelf",
        f"block.{MOD}.climatizer_energy": "Electric Climatizer",
        f"block.{MOD}.climatizer_water": "Water Climatizer",
        f"block.{MOD}.coated_cobblestone": "Clay-Coated Cobblestone",
        f"block.{MOD}.coated_door": "Clay-Coated Door",
        f"message.{MOD}.room.ok": "Sealed room",
        f"message.{MOD}.room.unloaded": "Room extends into unloaded chunks",
        f"message.{MOD}.room.door_open": "A sealed door is open",
        f"message.{MOD}.room.leak": "Wall is not sealed at %s %s %s",
        f"message.{MOD}.room.too_big": "Room is too big or not closed",
        f"message.{MOD}.shelf.only_food": "Only food goes on the shelf",
        f"message.{MOD}.shelf.slot_busy": "That spot already holds something else",
        f"block.{MOD}.thermometer": "Cellar Thermometer",
        f"item.{MOD}.efficiency_upgrade": "Efficiency Upgrade",
        f"message.{MOD}.thermometer.sealed": "Cooled room - food spoils at %s%% of normal speed",
        f"message.{MOD}.thermometer.cooling": " | Cooling for %s more (%s)",
        f"message.{MOD}.thermometer.warm": "Sealed room, but no climatizer running - food spoils at %s%% of normal speed",
        f"message.{MOD}.thermometer.unsealed": "Room NOT sealed: %s",
        f"gui.{MOD}.climatizer_on": "On",
        f"gui.{MOD}.climatizer_off": "Off",
        f"gui.{MOD}.upgrades": "Efficiency upgrades",
        f"gui.{MOD}.consumption_fe": "Draw: %s FE/t",
        f"gui.{MOD}.consumption_mb": "Draw: ~%s mB/s",
        f"gui.{MOD}.water_amount": "%s / %s mB",
        f"gui.{MOD}.bucket": "Bucket",
    })
    c["lang_pt"].update({
        f"block.{MOD}.sealed_block": "Bloco Selado",
        f"block.{MOD}.sealed_stairs": "Escada Selada",
        f"block.{MOD}.sealed_slab": "Laje Selada",
        f"block.{MOD}.sealed_wall": "Muro Selado",
        f"block.{MOD}.sealed_door": "Porta Selada",
        f"block.{MOD}.energy_conduit": "Passagem de Energia",
        f"block.{MOD}.fluid_conduit": "Passagem de Fluido",
        f"block.{MOD}.shelf": "Estante de Adega",
        f"block.{MOD}.climatizer_energy": "Climatizador Elétrico",
        f"block.{MOD}.climatizer_water": "Climatizador a Água",
        f"block.{MOD}.coated_cobblestone": "Pedregulho Revestido de Argila",
        f"block.{MOD}.coated_door": "Porta Revestida de Argila",
        f"message.{MOD}.room.ok": "Sala selada",
        f"message.{MOD}.room.unloaded": "A sala se estende por chunks não carregados",
        f"message.{MOD}.room.door_open": "Uma porta selada está aberta",
        f"message.{MOD}.room.leak": "Parede não selada em %s %s %s",
        f"message.{MOD}.room.too_big": "A sala é grande demais ou não está fechada",
        f"message.{MOD}.shelf.only_food": "Só comida vai na estante",
        f"message.{MOD}.shelf.slot_busy": "Esse vão já tem outro item",
        f"block.{MOD}.thermometer": "Termômetro de Adega",
        f"item.{MOD}.efficiency_upgrade": "Melhoria de Eficiência",
        f"message.{MOD}.thermometer.sealed": "Sala selada e gelada - a comida apodrece a %s%% da velocidade normal",
        f"message.{MOD}.thermometer.cooling": " | Gelando por mais %s (%s)",
        f"message.{MOD}.thermometer.warm": "Sala selada, mas sem climatizador ligado - a comida apodrece a %s%% da velocidade normal",
        f"message.{MOD}.thermometer.unsealed": "Sala NÃO selada: %s",
        f"gui.{MOD}.climatizer_on": "Ligado",
        f"gui.{MOD}.climatizer_off": "Desligado",
        f"gui.{MOD}.upgrades": "Melhorias de eficiência",
        f"gui.{MOD}.consumption_fe": "Consumo: %s FE/t",
        f"gui.{MOD}.consumption_mb": "Consumo: ~%s mB/s",
        f"gui.{MOD}.water_amount": "%s / %s mB",
        f"gui.{MOD}.bucket": "Balde",
    })
