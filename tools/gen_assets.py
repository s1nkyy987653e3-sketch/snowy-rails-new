#!/usr/bin/env python3
"""Generates every texture and JSON model for Snowy Rails (style per the 10 photos)."""
import os, json, math, random

random.seed(42)
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "snowyrails")

from PIL import Image, ImageDraw, ImageFilter

# ---- palette (ТЗ style lock) ----
WARM = (217, 130, 43)      # #d9822b tungsten
WOOD = (61, 38, 24)        # #3d2618
COLD = (27, 38, 50)        # #1b2632
ICE = (125, 160, 184)      # #7da0b8
RED = (255, 59, 48)


def ensure(*parts):
    p = os.path.join(ROOT, *parts)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    return p


def save(img, *parts):
    p = ensure(*parts)
    img.save(p)
    return p


def noise(img, amount=10):
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            n = random.randint(-amount, amount)
            px[x, y] = (max(0, min(255, r + n)), max(0, min(255, g + n)), max(0, min(255, b + n)), a)
    return img


def base(color, size=(16, 16)):
    img = Image.new("RGBA", size, color + (255,))
    return img


def rivets(img, pts, color=(90, 100, 112)):
    d = ImageDraw.Draw(img)
    for x, y in pts:
        d.point((x, y), fill=color + (255,))
        d.point((x + 1, y), fill=tuple(max(0, c - 30) for c in color) + (255,))


def tex_metal(color=(44, 50, 58)):
    img = base(color)
    d = ImageDraw.Draw(img)
    for y in (3, 7, 11, 15):
        d.line([(0, y), (15, y)], fill=(color[0] - 12, color[1] - 12, color[2] - 12, 255))
    rivets(img, [(1, 1), (14, 1), (1, 9), (14, 9)])
    return noise(img, 6)


def tex_wood(color=(88, 58, 34), warm_tint=False):
    img = base(color)
    d = ImageDraw.Draw(img)
    for y in range(0, 16, 4):
        d.line([(0, y), (15, y)], fill=(color[0] - 18, color[1] - 14, color[2] - 10, 255))
    for i in range(10):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        d.point((x, y), fill=(color[0] + 14, color[1] + 10, color[2] + 6, 255))
    if warm_tint:
        overlay = Image.new("RGBA", (16, 16), WARM + (28,))
        img = Image.alpha_composite(img, overlay)
    return noise(img, 5)


def tex_snow():
    img = base((228, 236, 244))
    d = ImageDraw.Draw(img)
    for i in range(40):
        x, y = random.randint(0, 15), random.randint(0, 15)
        v = random.randint(-14, 10)
        d.point((x, y), fill=(228 + v, 236 + v, 244 + v, 255))
    return img


def tex_window(pane=ICE, frame=(40, 46, 54)):
    img = base(frame)
    d = ImageDraw.Draw(img)
    d.rectangle([2, 2, 13, 13], fill=pane + (255,))
    for y in range(3, 13):
        for x in range(3, 13):
            if (x + y) % 7 == 0:
                d.point((x, y), fill=(235, 242, 248, 255))
    d.line([(8, 2), (8, 13)], fill=frame + (255,))
    d.line([(2, 8), (13, 8)], fill=frame + (255,))
    return img


def tex_frost_window():
    img = tex_window((188, 215, 234), (58, 66, 76))
    d = ImageDraw.Draw(img)
    for i in range(14):
        x, y = random.randint(3, 12), random.randint(3, 12)
        d.point((x, y), fill=(245, 250, 255, 255))
    return img


def tex_panel_dark():
    return tex_metal((36, 41, 48))


def tex_floor_metal():
    img = tex_metal((38, 43, 50))
    d = ImageDraw.Draw(img)
    for x in range(0, 16, 4):
        d.line([(x, 0), (x, 15)], fill=(30, 34, 40, 255))
    return img


def tex_floor_wood():
    return tex_wood((96, 64, 38), warm_tint=True)


def tex_ceiling(color=(32, 37, 44)):
    img = base(color)
    d = ImageDraw.Draw(img)
    for x in range(0, 16, 5):
        d.line([(x, 0), (x, 15)], fill=(color[0] - 10, color[1] - 10, color[2] - 10, 255))
    for y in range(0, 16, 5):
        d.line([(0, y), (15, y)], fill=(color[0] - 8, color[1] - 8, color[2] - 8, 255))
    return noise(img, 5)


def tex_lamp(warm=True):
    img = base((36, 40, 46))
    d = ImageDraw.Draw(img)
    d.rectangle([5, 1, 10, 6], fill=WARM if warm else ICE)
    d.rectangle([6, 2, 9, 5], fill=(255, 220, 160, 255) if warm else (220, 240, 255, 255))
    d.rectangle([6, 7, 9, 14], fill=(48, 52, 58, 255))
    return img


def tex_string_lights():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.line([(0, 14), (15, 14)], fill=(70, 60, 40, 255))
    for x in (2, 6, 10, 14):
        d.ellipse([x - 1, 10, x + 1, 13], fill=WARM + (255,))
        d.point((x, 11), fill=(255, 235, 190, 255))
    return img


def tex_rail():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], fill=(60, 64, 70, 255))
    d.rectangle([0, 3, 15, 6], fill=(120, 126, 134, 255))
    d.rectangle([0, 10, 15, 13], fill=(120, 126, 134, 255))
    d.line([(0, 4), (15, 4)], fill=(160, 168, 178, 255))
    d.line([(0, 11), (15, 11)], fill=(160, 168, 178, 255))
    return noise(img, 8)


def tex_sleeper():
    return tex_wood((74, 50, 30))


def tex_gravel():
    img = base((118, 122, 128))
    d = ImageDraw.Draw(img)
    for i in range(70):
        x, y = random.randint(0, 15), random.randint(0, 15)
        v = random.randint(-25, 25)
        d.ellipse([x, y, x, y], fill=(118 + v, 122 + v, 128 + v, 255))
    return img


def tex_engine():
    img = tex_metal((52, 42, 32))
    d = ImageDraw.Draw(img)
    d.rectangle([2, 2, 13, 13], fill=(64, 50, 36, 255))
    d.ellipse([4, 4, 11, 11], fill=(34, 28, 22, 255))
    d.ellipse([6, 6, 9, 9], fill=WARM + (255,))
    for i in range(4):
        d.line([(3 + i * 3, 12), (4 + i * 3, 14)], fill=(40, 32, 24, 255))
    rivets(img, [(1, 1), (14, 1), (1, 14), (14, 14)], (120, 100, 70))
    return noise(img, 6)


def tex_hatch():
    img = tex_metal((50, 56, 64))
    d = ImageDraw.Draw(img)
    d.rectangle([1, 1, 14, 14], outline=(30, 34, 40, 255))
    d.line([(1, 1), (14, 14)], fill=(60, 66, 76, 255))
    rivets(img, [(2, 2), (13, 2), (2, 13), (13, 13)])
    return img


def tex_gauge_face(kind):
    img = base((24, 28, 34))
    d = ImageDraw.Draw(img)
    d.ellipse([1, 1, 14, 14], fill=(30, 36, 44, 255), outline=(70, 78, 90, 255))
    color = WARM if kind == "fuel" else ICE
    for i in range(7):
        a = math.radians(210 - i * 40)
        x = 8 + 5.5 * math.cos(a)
        y = 8 + 5.5 * math.sin(a)
        d.point((x, y), fill=color + (255,))
    return img


def tex_crate():
    img = tex_wood((104, 72, 42))
    d = ImageDraw.Draw(img)
    d.rectangle([1, 1, 14, 14], outline=(70, 46, 26, 255))
    d.line([(1, 1), (14, 14)], fill=(80, 52, 30, 255))
    d.line([(14, 1), (1, 14)], fill=(80, 52, 30, 255))
    return img


def tex_aurora(stage=0):
    img = base((60, 90, 130))
    d = ImageDraw.Draw(img)
    d.rectangle([1, 1, 14, 14], fill=(90, 150, 210, 255))
    d.ellipse([3, 3, 12, 12], fill=(170, 220, 255, 255))
    d.ellipse([6, 6, 9, 9], fill=(240, 250, 255, 255))
    for i in range(stage):
        x0 = random.randint(2, 10)
        d.line([(x0, 2), (x0 + 4, 13)], fill=(20, 30, 45, 255))
    return img


def tex_sofa():
    img = base((92, 58, 34))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 6], fill=(104, 66, 38, 255))
    d.rectangle([0, 7, 15, 15], fill=(84, 52, 30, 255))
    for x in range(0, 16, 5):
        d.line([(x, 7), (x, 15)], fill=(70, 42, 24, 255))
    overlay = Image.new("RGBA", (16, 16), WARM + (22,))
    img = Image.alpha_composite(img, overlay)
    return noise(img, 5)


def tex_bed():
    img = base((70, 76, 86))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 5], fill=(220, 224, 230, 255))  # pillow
    d.rectangle([0, 6, 15, 15], fill=ICE + (255,))         # blanket
    d.line([(0, 6), (15, 6)], fill=(100, 130, 155, 255))
    return noise(img, 6)


def tex_sign():
    img = tex_wood((78, 52, 30))
    d = ImageDraw.Draw(img)
    d.rectangle([1, 4, 14, 11], fill=(210, 200, 180, 255))
    for x in range(3, 13, 2):
        d.line([(x, 6), (x, 9)], fill=(60, 50, 40, 255))
    return img


def tex_concrete(color=(138, 145, 154)):
    img = base(color)
    d = ImageDraw.Draw(img)
    for i in range(50):
        x, y = random.randint(0, 15), random.randint(0, 15)
        v = random.randint(-14, 12)
        d.point((x, y), fill=(color[0] + v, color[1] + v, color[2] + v, 255))
    d.line([(0, 8), (15, 8)], fill=(color[0] - 16, color[1] - 16, color[2] - 16, 255))
    return img


def tex_kh_window():
    return tex_window((150, 178, 200), (170, 176, 184))


def tex_depot_wood():
    return tex_wood((86, 64, 40))


def tex_gate():
    img = tex_wood((96, 72, 44))
    d = ImageDraw.Draw(img)
    for x in range(0, 16, 4):
        d.line([(x, 0), (x, 15)], fill=(66, 48, 28, 255))
    d.line([(0, 7), (15, 7)], fill=(60, 44, 26, 255))
    rivets(img, [(2, 3), (13, 3), (2, 12), (13, 12)], (140, 146, 152))
    return img


def tex_ice():
    img = base((170, 205, 228))
    d = ImageDraw.Draw(img)
    for i in range(6):
        x = random.randint(1, 14)
        d.line([(x, 0), (x + random.randint(-2, 2), 15)], fill=(210, 235, 250, 255))
    return noise(img, 8)


def tex_coal():
    img = base((24, 24, 26))
    d = ImageDraw.Draw(img)
    for i in range(40):
        x, y = random.randint(0, 15), random.randint(0, 15)
        v = random.randint(-6, 18)
        d.point((x, y), fill=(24 + v, 24 + v, 26 + v, 255))
    return img


def tex_damaged():
    img = tex_metal((70, 52, 38))
    d = ImageDraw.Draw(img)
    for i in range(5):
        x = random.randint(1, 12)
        d.line([(x, 1), (x + 2, 14)], fill=(40, 28, 20, 255))
    return img


def tex_radiator():
    img = base((196, 200, 205))
    d = ImageDraw.Draw(img)
    for x in range(1, 16, 3):
        d.line([(x, 1), (x, 14)], fill=(160, 166, 172, 255))
    return noise(img, 5)


def tex_poster():
    img = base((208, 198, 176))
    d = ImageDraw.Draw(img)
    d.rectangle([2, 2, 13, 13], outline=(90, 70, 50, 255))
    d.ellipse([5, 5, 10, 10], fill=WARM + (255,))
    d.line([(3, 12), (12, 6)], fill=(60, 80, 110, 255))
    return img


def tex_bench():
    img = tex_wood((92, 62, 36))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 5, 15, 9], fill=(104, 72, 42, 255))
    return img


def tex_shelf():
    img = tex_metal((54, 60, 68))
    d = ImageDraw.Draw(img)
    d.line([(0, 5), (15, 5)], fill=(78, 86, 96, 255))
    d.line([(0, 11), (15, 11)], fill=(78, 86, 96, 255))
    return img


def tex_kitchen():
    img = tex_wood((98, 68, 40))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 3], fill=(150, 156, 162, 255))
    return img


def tex_stove():
    img = tex_metal((48, 50, 54))
    d = ImageDraw.Draw(img)
    d.ellipse([2, 2, 7, 7], fill=(30, 32, 36, 255))
    d.ellipse([9, 2, 14, 7], fill=(30, 32, 36, 255))
    d.ellipse([4, 4, 5, 5], fill=WARM + (255,))
    return img


def tex_thermos():
    img = base((120, 126, 134))
    d = ImageDraw.Draw(img)
    d.rectangle([5, 1, 10, 14], fill=(140, 146, 154, 255))
    d.rectangle([5, 1, 10, 3], fill=WARM + (255,))
    return noise(img, 6)


def tex_bread():
    img = base((178, 140, 92))
    d = ImageDraw.Draw(img)
    for i in range(4):
        d.line([(2 + i * 4, 3), (3 + i * 4, 12)], fill=(150, 112, 70, 255))
    return img


def tex_nightstand():
    img = tex_wood((84, 56, 32))
    d = ImageDraw.Draw(img)
    d.rectangle([3, 4, 12, 11], outline=(60, 40, 22, 255))
    d.point((7, 7), fill=(180, 160, 120, 255))
    return img


def tex_bookshelf():
    img = tex_wood((88, 58, 34))
    d = ImageDraw.Draw(img)
    colors = [(150, 70, 60), (70, 100, 150), (90, 130, 80), (180, 150, 80)]
    for i, c in enumerate(colors):
        d.rectangle([1 + i * 4, 2, 3 + i * 4, 7], fill=c + (255,))
        d.rectangle([2 + i * 4, 9, 4 + i * 4, 14], fill=colors[(i + 2) % 4] + (255,))
    return img


def tex_pipe():
    img = base((86, 92, 100))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 3], fill=(104, 110, 118, 255))
    d.rectangle([0, 6, 15, 9], fill=(104, 110, 118, 255))
    d.rectangle([0, 12, 15, 15], fill=(104, 110, 118, 255))
    return noise(img, 6)


def tex_driver_seat():
    img = base((70, 46, 30))
    d = ImageDraw.Draw(img)
    d.rectangle([1, 1, 14, 9], fill=(84, 56, 36, 255))
    d.rectangle([1, 10, 14, 14], fill=(58, 38, 24, 255))
    overlay = Image.new("RGBA", (16, 16), WARM + (30,))
    img = Image.alpha_composite(img, overlay)
    return noise(img, 5)


def tex_lever(kind):
    img = tex_metal((58, 62, 70))
    d = ImageDraw.Draw(img)
    d.rectangle([6, 3, 9, 12], fill=(40, 44, 50, 255))
    color = (200, 70, 60) if kind == "throttle" else (70, 120, 200)
    d.rectangle([5, 1, 10, 5], fill=color + (255,))
    d.ellipse([6, 0, 9, 3], fill=tuple(min(255, c + 30) for c in color) + (255,))
    return img


def tex_hut(color=(96, 70, 44)):
    return tex_wood(color, warm_tint=True)


def tex_hut_roof():
    img = tex_snow()
    d = ImageDraw.Draw(img)
    for y in (0, 5, 10, 15):
        d.line([(0, y), (15, y)], fill=(200, 210, 222, 255))
    return img


def tex_station_sign():
    return tex_sign()


# name -> generator
BLOCK_TEX = {
    "metal_floor": tex_floor_metal,
    "metal_wall": lambda: tex_metal((46, 52, 60)),
    "metal_wall_window": lambda: tex_window(ICE, (46, 52, 60)),
    "metal_ceiling": tex_ceiling,
    "roof_snow": tex_snow,
    "train_door": lambda: (lambda im: _door_details(im)) (tex_metal((52, 58, 66))),
    "car_end": lambda: tex_metal((42, 48, 56)),
    "wood_floor": tex_floor_wood,
    "wood_wall": lambda: tex_wood((92, 62, 38), warm_tint=True),
    "wood_ceiling": lambda: tex_wood((78, 52, 32)),
    "frost_window": tex_frost_window,
    "pipe": tex_pipe,
    "wall_lamp": lambda: tex_lamp(True),
    "string_lights": tex_string_lights,
    "bookshelf": tex_bookshelf,
    "poster": tex_poster,
    "coat_rack": lambda: tex_wood((84, 56, 34)),
    "radiator": tex_radiator,
    "driver_seat": tex_driver_seat,
    "throttle_lever": lambda: tex_lever("throttle"),
    "brake_lever": lambda: tex_lever("brake"),
    "gauge_fuel": lambda: tex_gauge_face("fuel"),
    "gauge_wear": lambda: tex_gauge_face("wear"),
    "engine_block": tex_engine,
    "engine_hatch": tex_hatch,
    "cargo_crate": tex_crate,
    "aurora_cargo": lambda: tex_aurora(0),
    "cargo_shelf": tex_shelf,
    "sofa": tex_sofa,
    "kitchen_counter": tex_kitchen,
    "kitchen_stove": tex_stove,
    "table": lambda: tex_wood((100, 68, 40), warm_tint=True),
    "thermos": tex_thermos,
    "bread_board": tex_bread,
    "train_bed": tex_bed,
    "nightstand": tex_nightstand,
    "lamp_post": lambda: (lambda im: _lamp_post_details(im))(base((40, 46, 54))),
    "hut_wall": lambda: tex_hut(),
    "hut_roof": tex_hut_roof,
    "hut_floor": lambda: tex_wood((90, 62, 38)),
    "hut_window": lambda: tex_window((160, 190, 214), (86, 62, 38)),
    "hut_door": lambda: _door_details(tex_wood((84, 58, 34))),
    "kh_ceiling": lambda: tex_concrete((150, 156, 162)),
    "kh_door": lambda: _door_details(tex_concrete((120, 126, 134))),
    "kh_floor": lambda: tex_concrete((132, 138, 146)),
    "kh_roof": tex_snow,
    "kh_wall": lambda: tex_concrete((142, 148, 156)),
    "kh_wall_window": tex_kh_window,
    "depot_wall": tex_depot_wood,
    "depot_beam": lambda: tex_wood((70, 50, 30)),
    "depot_roof": lambda: tex_metal((74, 78, 84)),
    "depot_gate": tex_gate,
    "depot_lamp": lambda: tex_lamp(False),
    "station_sign": tex_sign,
    "ice_pillar": tex_ice,
    "coal_pile": tex_coal,
    "damaged_panel": tex_damaged,
    "waiting_bench": tex_bench,
    "rail": tex_rail,
    "sleeper": tex_sleeper,
}


def _door_details(img):
    d = ImageDraw.Draw(img)
    d.rectangle([1, 1, 14, 14], outline=(34, 38, 44, 255))
    d.ellipse([11, 7, 13, 9], fill=(200, 180, 120, 255))
    return img


def _lamp_post_details(img):
    d = ImageDraw.Draw(img)
    d.rectangle([6, 0, 9, 15], fill=(48, 54, 62, 255))
    d.rectangle([4, 0, 11, 4], fill=WARM + (255,))
    d.rectangle([5, 1, 10, 3], fill=(255, 230, 180, 255))
    d.rectangle([3, 13, 12, 15], fill=(56, 62, 70, 255))
    return img


# ---------------------------------------------------------------- blockstates / models
SPECIAL_STATE = {
    "throttle_lever": "lever", "brake_lever": "lever",
    "gauge_fuel": "lit", "gauge_wear": "lit",
    "wall_lamp": "lit", "string_lights": "lit",
}

CUSTOM_MODEL = {"rail": "rail", "string_lights": "string_lights"}

ITEM_ICON_ONLY = {"gauge_fuel", "gauge_wear"}


def write_json(path, doc):
    p = ensure(*path)
    with open(p, "w") as f:
        json.dump(doc, f, indent=2)


def gen_block_jsons(blocks):
    for name in blocks:
        # texture
        gen = BLOCK_TEX.get(name, tex_panel_dark)
        save(gen(), "textures", "block", name + ".png")

        # model
        if name == "rail":
            model = {
                "parent": "minecraft:block/orientable",
                "textures": {"top": "snowyrails:block/rail", "front": "snowyrails:block/rail", "side": "snowyrails:block/rail"},
            }
            # actually build a thin slab via elements:
            model = {
                "textures": {"0": "snowyrails:block/rail", "particle": "snowyrails:block/rail"},
                "elements": [
                    {"from": [0, 13, 0], "to": [16, 16, 16], "faces": {
                        "north": {"texture": "#0"}, "south": {"texture": "#0"},
                        "east": {"texture": "#0"}, "west": {"texture": "#0"},
                        "up": {"texture": "#0"}, "down": {"texture": "#0"}}}
                ],
            }
        elif name == "string_lights":
            model = {
                "textures": {"0": "snowyrails:block/string_lights", "particle": "snowyrails:block/string_lights"},
                "elements": [
                    {"from": [0, 14, 0], "to": [16, 16, 16], "faces": {
                        "north": {"texture": "#0"}, "south": {"texture": "#0"},
                        "east": {"texture": "#0"}, "west": {"texture": "#0"},
                        "up": {"texture": "#0"}, "down": {"texture": "#0"}}}
                ],
            }
        else:
            model = {
                "parent": "minecraft:block/cube_all",
                "textures": {"0": "snowyrails:block/" + name, "particle": "snowyrails:block/" + name},
            }
        write_json(("models", "block", name + ".json"), model)

        # blockstate
        kind = SPECIAL_STATE.get(name)
        if kind == "lever":
            variants = {}
            for facing in ("north", "south", "east", "west"):
                for powered in ("true", "false"):
                    variants[f"facing={facing},powered={powered}"] = {
                        "model": "snowyrails:block/" + name,
                        "y": {"north": 180, "south": 0, "east": 270, "west": 90}[facing],
                    }
            write_json(("blockstates", name + ".json"), {"variants": variants})
        elif kind == "lit":
            write_json(("blockstates", name + ".json"), {"variants": {
                "lit=false": {"model": "snowyrails:block/" + name},
                "lit=true": {"model": "snowyrails:block/" + name},
            }})
        else:
            write_json(("blockstates", name + ".json"), {"variants": {
                "": {"model": "snowyrails:block/" + name}}})

        # item model
        if name in ITEM_ICON_ONLY:
            write_json(("models", "item", name + ".json"), {
                "parent": "minecraft:item/generated",
                "textures": {"layer0": "snowyrails:block/" + name},
            })
        else:
            write_json(("models", "item", name + ".json"), {"parent": "snowyrails:block/" + name})


# ---------------------------------------------------------------- items
ITEM_TEX = {}


def item_coat(tier):
    img = base((70, 50, 34) if tier == 1 else ((74, 78, 92) if tier == 2 else (54, 66, 84)))
    d = ImageDraw.Draw(img)
    d.polygon([(3, 2), (12, 2), (14, 14), (1, 14)], fill=img.getpixel((0, 0)))
    d.line([(8, 3), (8, 14)], fill=(40, 32, 24, 255))
    if tier >= 2:
        d.line([(2, 6), (14, 6)], fill=(120, 126, 140, 255))
    if tier == 3:
        for x in range(3, 13, 3):
            d.point((x, 10), fill=WARM + (255,))
    overlay = Image.new("RGBA", (16, 16), WARM + (18,))
    return noise(Image.alpha_composite(img, overlay), 5)


def item_ushanka():
    img = base((84, 58, 36))
    d = ImageDraw.Draw(img)
    d.rectangle([2, 4, 13, 10], fill=(96, 66, 40, 255))
    d.rectangle([2, 10, 5, 14], fill=(96, 66, 40, 255))
    d.rectangle([11, 10, 14, 14], fill=(96, 66, 40, 255))
    d.rectangle([4, 2, 11, 5], fill=(110, 76, 46, 255))
    overlay = Image.new("RGBA", (16, 16), WARM + (24,))
    return noise(Image.alpha_composite(img, overlay), 5)


def item_pistol():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([3, 5, 13, 8], fill=(52, 56, 62, 255))
    d.rectangle([11, 6, 14, 7], fill=(70, 76, 84, 255))
    d.rectangle([4, 8, 7, 13], fill=(74, 50, 32, 255))
    d.rectangle([5, 9, 6, 12], fill=(60, 40, 26, 255))
    d.point((4, 6), fill=WARM + (255,))
    return img


def item_rifle():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([1, 6, 14, 8], fill=(56, 60, 66, 255))
    d.rectangle([12, 5, 15, 6], fill=(74, 80, 88, 255))
    d.rectangle([2, 8, 6, 12], fill=(78, 52, 32, 255))
    d.rectangle([7, 8, 9, 10], fill=(46, 50, 56, 255))
    d.line([(1, 6), (6, 4)], fill=(66, 70, 78, 255))
    return img


def item_ammo():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    for i, x in enumerate((3, 7, 11)):
        d.rectangle([x, 5, x + 2, 12], fill=(176, 140, 66, 255))
        d.rectangle([x, 4, x + 2, 6], fill=(200, 170, 90, 255))
        d.rectangle([x, 10, x + 2, 12], fill=(120, 96, 48, 255))
    return img


def item_medkit():
    img = base((214, 218, 222))
    d = ImageDraw.Draw(img)
    d.rectangle([2, 4, 13, 13], fill=(226, 228, 232, 255))
    d.rectangle([6, 6, 9, 11], fill=(200, 60, 54, 255))
    d.rectangle([4, 8, 11, 9], fill=(200, 60, 54, 255))
    d.rectangle([5, 2, 10, 4], fill=(140, 144, 150, 255))
    return noise(img, 4)


def item_canned():
    img = base((150, 156, 162))
    d = ImageDraw.Draw(img)
    d.rectangle([4, 2, 11, 13], fill=(166, 172, 178, 255))
    d.rectangle([4, 5, 11, 10], fill=WARM + (255,))
    d.line([(4, 2), (11, 2)], fill=(200, 206, 212, 255))
    d.line([(4, 13), (11, 13)], fill=(120, 126, 132, 255))
    return noise(img, 5)


def gen_items():
    gens = {
        "coat_t1": lambda: item_coat(1),
        "coat_t2": lambda: item_coat(2),
        "coat_t3": lambda: item_coat(3),
        "ushanka": item_ushanka,
        "pistol": item_pistol,
        "rifle": item_rifle,
        "ammo": item_ammo,
        "medkit": item_medkit,
        "canned_food": item_canned,
    }
    for name, gen in gens.items():
        save(gen(), "textures", "item", name + ".png")
        write_json(("models", "item", name + ".json"), {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": "snowyrails:item/" + name},
        })


# ---------------------------------------------------------------- armor
def gen_armor():
    for layer in (1, 2):
        img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        cloth = (96, 66, 40)
        cloth2 = (110, 76, 46)
        if layer == 1:
            # helmet area
            d.rectangle([8, 8, 16, 16], fill=cloth2 + (255,))
            d.rectangle([8, 8, 16, 11], fill=cloth + (255,))
            # chest
            d.rectangle([20, 20, 28, 32], fill=cloth + (255,))
            d.rectangle([32, 20, 40, 32], fill=cloth + (255,))
            # arms
            d.rectangle([40, 20, 48, 32], fill=cloth2 + (255,))
            d.rectangle([48, 20, 56, 32], fill=cloth2 + (255,))
        else:
            d.rectangle([0, 16, 16, 32], fill=cloth + (255,))
            d.rectangle([16, 16, 32, 32], fill=cloth + (255,))
        overlay = Image.new("RGBA", (64, 32), WARM + (20,))
        save(Image.alpha_composite(img, overlay), "textures", "models", "armor", f"cloth_layer_{layer}.png")


# ---------------------------------------------------------------- entity textures
def gen_entities():
    # black cat 128x32 (uniform dark fur + faint stripes, eyes on head front)
    img = base((20, 20, 24), (128, 32))
    d = ImageDraw.Draw(img)
    for x in range(0, 128, 6):
        d.line([(x, 0), (x, 31)], fill=(26, 26, 32, 255))
    # head front region for texOffs(40,0), box 6x6x6 -> front at (46,6) 6x6
    d.rectangle([46, 6, 51, 11], fill=(24, 24, 28, 255))
    d.point((47, 8), fill=(180, 220, 120, 255))
    d.point((50, 8), fill=(180, 220, 120, 255))
    d.point((48, 10), fill=(200, 140, 150, 255))
    save(noise(img, 4), "textures", "entity", "black_cat.png")

    def humanoid(face_color, coat, pants, hair, hat=None):
        img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        # head
        d.rectangle([0, 0, 16, 8], fill=hair + (255,))
        d.rectangle([8, 8, 16, 16], fill=face_color + (255,))  # front
        d.point((10, 11), fill=(30, 24, 20, 255))
        d.point((14, 11), fill=(30, 24, 20, 255))
        d.line([(11, 14), (13, 14)], fill=(120, 70, 60, 255))
        if hat:
            d.rectangle([8, 8, 16, 10], fill=hat + (255,))
        # body front (16,16)+(8,12)
        d.rectangle([20, 20, 28, 32], fill=coat + (255,))
        d.line([(24, 20), (24, 32)], fill=tuple(max(0, c - 20) for c in coat) + (255,))
        # arms
        d.rectangle([40, 20, 44, 32], fill=coat + (255,))
        d.rectangle([44, 20, 48, 32], fill=tuple(min(255, c + 12) for c in coat) + (255,))
        # legs
        d.rectangle([0, 20, 4, 32], fill=pants + (255,))
        d.rectangle([4, 20, 8, 32], fill=pants + (255,))
        return noise(img, 5)

    save(humanoid((196, 156, 124), (64, 52, 44), (44, 42, 48), (36, 30, 26), hat=(40, 36, 40)),
         "textures", "entity", "bandit.png")
    save(humanoid((204, 166, 132), (110, 106, 96), (70, 66, 60), (150, 120, 70)),
         "textures", "entity", "survivor.png")

    # yeti 128x128
    img = base((232, 238, 246), (128, 128))
    d = ImageDraw.Draw(img)
    for i in range(400):
        x, y = random.randint(0, 127), random.randint(0, 127)
        v = random.randint(-12, 8)
        d.point((x, y), fill=(232 + v, 238 + v, 246 + v, 255))
    # head front: texOffs(0,0) box10x10x10 -> front (10,10) 10x10
    d.rectangle([10, 10, 19, 19], fill=(226, 232, 240, 255))
    d.point((13, 14), fill=(30, 40, 60, 255))
    d.point((17, 14), fill=(30, 40, 60, 255))
    d.rectangle([13, 17, 17, 18], fill=(60, 70, 90, 255))
    d.rectangle([13, 18, 14, 20], fill=(245, 248, 252, 255))  # tusk
    d.rectangle([16, 18, 17, 20], fill=(245, 248, 252, 255))
    # body shading
    d.rectangle([0, 22, 43, 47], fill=(222, 230, 240, 255))
    save(img, "textures", "entity", "yeti.png")

    # boulder 32x32
    img = base((120, 124, 130), (32, 32))
    d = ImageDraw.Draw(img)
    for i in range(300):
        x, y = random.randint(0, 31), random.randint(0, 31)
        v = random.randint(-24, 20)
        d.point((x, y), fill=(120 + v, 124 + v, 130 + v, 255))
    d.line([(4, 6), (14, 18)], fill=(90, 94, 100, 255))
    d.line([(18, 4), (26, 16)], fill=(96, 100, 106, 255))
    save(img, "textures", "entity", "boulder.png")


# ---------------------------------------------------------------- GUI
def gen_gui():
    # crosshairs (6)
    for kind in range(6):
        img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        c = (240, 244, 248, 230)
        outline = (20, 24, 30, 200)
        if kind == 0:
            d.line([(16, 4), (16, 12)], fill=c)
            d.line([(16, 20), (16, 28)], fill=c)
            d.line([(4, 16), (12, 16)], fill=c)
            d.line([(20, 16), (28, 16)], fill=c)
        elif kind == 1:
            d.ellipse([8, 8, 23, 23], outline=c)
            d.point((16, 16), fill=c)
        elif kind == 2:
            d.ellipse([14, 14, 17, 17], fill=c)
            for a in range(0, 360, 90):
                rad = math.radians(a)
                x0 = 16 + 8 * math.cos(rad)
                y0 = 16 + 8 * math.sin(rad)
                x1 = 16 + 12 * math.cos(rad)
                y1 = 16 + 12 * math.sin(rad)
                d.line([(x0, y0), (x1, y1)], fill=c)
        elif kind == 3:
            d.line([(8, 10), (16, 18), (24, 10)], fill=c, width=2)
            d.line([(16, 20), (16, 26)], fill=c)
        elif kind == 4:
            d.line([(6, 10), (6, 6), (10, 6)], fill=c, width=2)
            d.line([(22, 6), (26, 6), (26, 10)], fill=c, width=2)
            d.line([(6, 22), (6, 26), (10, 26)], fill=c, width=2)
            d.line([(22, 26), (26, 26), (26, 22)], fill=c, width=2)
            d.point((16, 16), fill=c)
        else:
            pts = []
            for a in range(0, 360, 60):
                rad = math.radians(a - 90)
                pts.append((16 + 10 * math.cos(rad), 16 + 10 * math.sin(rad)))
            d.line(pts + [pts[0]], fill=c, width=2)
        # subtle outline for contrast
        save(img, "textures", "gui", f"crosshair_{kind}.png")

    # frost vignette 256x256 (radial white-blue, ADD blend in code)
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    px = img.load()
    for y in range(256):
        for x in range(256):
            dx = (x - 128) / 128.0
            dy = (y - 128) / 128.0
            r = math.sqrt(dx * dx + dy * dy)
            a = max(0.0, (r - 0.45) / 0.55)
            a = min(1.0, a) ** 1.6
            alpha = int(a * 255)
            # icy crystals near the rim
            if alpha > 40 and random.random() < 0.06:
                alpha = min(255, alpha + 60)
            px[x, y] = (214, 232, 248, alpha)
    save(img, "textures", "gui", "frost_vignette.png")

    # snowflake 24x24
    img = Image.new("RGBA", (24, 24), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    col = (230, 244, 255, 240)
    cx, cy = 12, 12
    for a in range(0, 360, 60):
        rad = math.radians(a)
        x1 = cx + 9 * math.cos(rad)
        y1 = cy + 9 * math.sin(rad)
        d.line([(cx, cy), (x1, y1)], fill=col)
        bx = cx + 6 * math.cos(rad)
        by = cy + 6 * math.sin(rad)
        for off in (-40, 40):
            rad2 = math.radians(a + off)
            d.line([(bx, by), (bx + 3 * math.cos(rad2), by + 3 * math.sin(rad2))], fill=col)
    save(img, "textures", "gui", "snowflake.png")

    # boss bar fill 182x16: red cracked fill + spikes
    img = Image.new("RGBA", (182, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    # spikes along the top
    for x in range(0, 182, 10):
        d.polygon([(x, 4), (x + 5, 0), (x + 10, 4)], fill=RED + (255,))
    # bar body
    d.rectangle([0, 4, 181, 14], fill=(120, 20, 16, 255))
    d.rectangle([0, 4, 181, 8], fill=RED + (255,))
    d.rectangle([0, 14, 181, 15], fill=(60, 10, 8, 255))
    # cracks
    for i in range(26):
        x = random.randint(2, 178)
        y0 = random.randint(5, 9)
        d.line([(x, y0), (x + random.randint(-3, 3), 14)], fill=(70, 12, 10, 255))
    # notches (boss bar segments)
    for x in range(0, 182, 16):
        d.line([(x, 4), (x, 14)], fill=(40, 8, 6, 255))
    save(img, "textures", "gui", "boss_bar_fill.png")

    # gauges: 21 frames each, 48x48 -> strip 1008x48
    for kind in ("fuel", "wear"):
        strip = Image.new("RGBA", (21 * 48, 48), (0, 0, 0, 0))
        accent = WARM if kind == "fuel" else ICE
        for frame in range(21):
            cell = Image.new("RGBA", (48, 48), (0, 0, 0, 0))
            d = ImageDraw.Draw(cell)
            # glass housing
            d.ellipse([2, 2, 45, 45], fill=(34, 40, 48, 235), outline=(90, 100, 114, 255), width=2)
            d.ellipse([6, 6, 41, 41], fill=(24, 28, 34, 240), outline=(70, 78, 90, 255))
            # scale arc: sweep 210deg -> -30deg (90 = up)
            frac = frame / 20.0
            for i in range(25):
                t = i / 24.0
                ang = math.radians(210 - 240 * t)
                r0 = 15
                r1 = 18 if t <= frac else 17
                col = accent if t <= frac else (70, 76, 86, 255)
                x0 = 24 + r0 * math.cos(ang)
                y0 = 24 - r0 * math.sin(ang)
                x1 = 24 + r1 * math.cos(ang)
                y1 = 24 - r1 * math.sin(ang)
                d.line([(x0, y0), (x1, y1)], fill=col if isinstance(col, tuple) and len(col) == 4 else tuple(col) + (255,))
            # ticks
            for i in range(6):
                ang = math.radians(210 - i * 48)
                x0 = 24 + 12 * math.cos(ang)
                y0 = 24 - 12 * math.sin(ang)
                x1 = 24 + 14.5 * math.cos(ang)
                y1 = 24 - 14.5 * math.sin(ang)
                d.line([(x0, y0), (x1, y1)], fill=(150, 158, 170, 255))
            # needle
            ang = math.radians(210 - 240 * frac)
            x1 = 24 + 16 * math.cos(ang)
            y1 = 24 - 16 * math.sin(ang)
            d.line([(24, 24), (x1, y1)], fill=accent + (255,), width=2)
            d.ellipse([21, 21, 27, 27], fill=(200, 206, 214, 255))
            # glass highlight
            d.arc([6, 6, 41, 41], 200, 320, fill=(160, 180, 200, 120))
            strip.paste(cell, (frame * 48, 0), cell)
        save(strip, "textures", "gui", f"gauge_{kind}.png")

    # frosted panels 256x256
    for kind in ("lever", "engine"):
        img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        # outer metal frame
        d.rounded_rectangle([4, 4, 251, 251], radius=18, fill=(58, 66, 76, 245), outline=(34, 40, 48, 255), width=4)
        # frosted glass inner
        d.rounded_rectangle([16, 16, 239, 239], radius=14, fill=(206, 226, 240, 215), outline=(150, 176, 198, 255), width=3)
        # frost crystals
        for i in range(160):
            x = random.randint(20, 235)
            y = random.randint(20, 235)
            d.point((x, y), fill=(240, 250, 255, random.randint(80, 180)))
        # rivets
        for rx, ry in ((26, 26), (229, 26), (26, 229), (229, 229)):
            d.ellipse([rx - 6, ry - 6, rx + 6, ry + 6], fill=(120, 130, 142, 255), outline=(40, 46, 54, 255))
            d.point((rx - 2, ry - 2), fill=(180, 190, 202, 255))
        if kind == "lever":
            # lever slot
            d.rounded_rectangle([108, 70, 148, 190], radius=10, fill=(40, 46, 56, 240), outline=(90, 100, 114, 255), width=3)
            d.line([(128, 84), (128, 176)], fill=(30, 34, 42, 255), width=6)
        else:
            # dials + cracks (engine panel damage)
            d.ellipse([40, 60, 110, 130], outline=(70, 84, 98, 255), width=5, fill=(180, 204, 222, 220))
            d.ellipse([146, 60, 216, 130], outline=(70, 84, 98, 255), width=5, fill=(180, 204, 222, 220))
            for i in range(6):
                x = random.randint(30, 220)
                y = random.randint(140, 230)
                d.line([(x, y), (x + random.randint(-30, 30), y + random.randint(10, 40))],
                       fill=(90, 110, 130, 220), width=2)
        # warm tungsten glow edge (photo 9 style)
        glow = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
        gd = ImageDraw.Draw(glow)
        gd.rounded_rectangle([4, 4, 251, 251], radius=18, outline=WARM + (70,), width=5)
        img = Image.alpha_composite(img, glow)
        save(img, "textures", "gui", f"panel_{kind}.png")

    # aurora glow 16x16
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r = math.sqrt(dx * dx + dy * dy) / 7.5
            a = max(0.0, 1.0 - r)
            px[x, y] = (140, 210, 255, int(a * 230))
    save(img, "textures", "block", "aurora_glow.png")


def main():
    blocks_path = "/tmp/blocks.txt"
    blocks = open(blocks_path).read().split()
    # rail + sleeper come from the world registry too
    for extra in ("rail", "sleeper"):
        if extra not in blocks:
            blocks.append(extra)
    gen_block_jsons(blocks)
    gen_items()
    gen_armor()
    gen_entities()
    gen_gui()
    print("assets generated:", len(blocks), "blocks")


if __name__ == "__main__":
    main()
