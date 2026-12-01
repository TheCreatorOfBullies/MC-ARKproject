#!/usr/bin/env python3
"""
Deterministic generator for all ARKCraft 1.20.1 Forge Mod resources:
- Pixel-art item & block PNG textures
- UV-mapped Micro-Voxel Dinosaur skin variants (3 color morphs per species!)
- First-person Survivor Hand & Specimen Implant textures
- Blockstates, Block Models (including 3D Mortar, Terminal, Supply Crate), Item Models
- Loot tables, Smelting/Cooking recipes, Block tags, Worldgen & Forge Biome Modifiers
- Full Russian (ru_ru.json) and English (en_us.json) language files
"""

import json
import math
import os
import random
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "src" / "main" / "resources"
ASSETS = RES / "assets" / "arkcraft"
DATA = RES / "data" / "arkcraft"


def ensure_parent(path: Path):
    path.parent.mkdir(parents=True, exist_ok=True)


def write_json(path: Path, obj):
    ensure_parent(path)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)


def clamp_byte(v):
    return max(0, min(255, int(round(v))))


def shade(rgb, factor):
    return (clamp_byte(rgb[0] * factor), clamp_byte(rgb[1] * factor), clamp_byte(rgb[2] * factor), 255)


def noisy_fill(img: Image.Image, box, base_rgb, variance=14, scale_grid=2, seed=42):
    rng = random.Random(seed)
    x0, y0, x1, y1 = box
    px = img.load()
    for y in range(max(0, y0), min(img.height, y1)):
        for x in range(max(0, x0), min(img.width, x1)):
            gx, gy = x // max(1, scale_grid), y // max(1, scale_grid)
            rng.seed(seed + gx * 7919 + gy * 65537)
            delta = rng.randint(-variance, variance)
            px[x, y] = (
                clamp_byte(base_rgb[0] + delta),
                clamp_byte(base_rgb[1] + delta),
                clamp_byte(base_rgb[2] + delta),
                255,
            )


def generate_logo():
    img = Image.new("RGBA", (128, 128), (16, 22, 30, 255))
    d = ImageDraw.Draw(img)
    # Beveled Minecraft frame + glowing ARK Obelisk 'A' diamond
    d.rectangle([2, 2, 125, 125], outline=(44, 232, 245, 255), width=3)
    d.polygon([(64, 14), (108, 108), (88, 108), (64, 52), (40, 108), (20, 108)], fill=(58, 72, 86, 255), outline=(210, 230, 245, 255))
    # Glowing 3 ARK Obelisk accents (Green left, Blue top, Red right)
    d.polygon([(64, 22), (72, 38), (64, 54), (56, 38)], fill=(44, 232, 245, 255))
    d.rectangle([26, 86, 36, 104], fill=(56, 242, 123, 255))
    d.rectangle([92, 86, 102, 104], fill=(255, 66, 82, 255))
    img.save(RES / "arkcraft_logo.png")


def generate_entity_textures():
    ent_dir = ASSETS / "textures" / "entity"
    ent_dir.mkdir(parents=True, exist_ok=True)

    # 1) Realistic shaded Survivor Hand base (neutral light greyscale-peach for RGB skin-tone multiplication)
    hand = Image.new("RGBA", (64, 64), (232, 226, 220, 255))
    noisy_fill(hand, (0, 0, 64, 64), (235, 230, 226), variance=9, scale_grid=1, seed=101)
    hd = ImageDraw.Draw(hand)
    # Wrist wrap leather band at texOffs(24, 14)
    hd.rectangle([24, 14, 52, 24], fill=(112, 84, 58, 255))
    # Subtle knuckle & fingernail highlights at (16..38, 36..44)
    hd.rectangle([24, 39, 36, 42], fill=(250, 246, 244, 255))
    hand.save(ent_dir / "survivor_hand.png")

    # 2) Glowing Specimen Implant Diamond texture
    imp = Image.new("RGBA", (64, 64), (255, 255, 255, 255))
    idraw = ImageDraw.Draw(imp)
    idraw.rectangle([0, 0, 16, 16], fill=(215, 250, 255, 255), outline=(120, 180, 200, 255))
    idraw.rectangle([3, 3, 12, 12], fill=(255, 255, 255, 255))
    imp.save(ent_dir / "specimen_implant_glow.png")

    # 3) Dodo (128x64) - 3 variants
    dodo_palettes = [
        ((178, 154, 118), (94, 134, 112), (228, 192, 92)),
        ((146, 112, 94), (186, 98, 72), (224, 184, 88)),
        ((212, 206, 196), (92, 142, 168), (232, 198, 96)),
    ]
    for i, (plumage, head_tint, beak_col) in enumerate(dodo_palettes):
        img = Image.new("RGBA", (128, 64), (0, 0, 0, 255))
        noisy_fill(img, (0, 0, 128, 64), plumage, variance=14, scale_grid=2, seed=200 + i)
        noisy_fill(img, (0, 44, 38, 64), head_tint, variance=10, scale_grid=1, seed=210 + i)
        noisy_fill(img, (38, 44, 64, 60), beak_col, variance=8, scale_grid=1, seed=220 + i)
        noisy_fill(img, (52, 45, 64, 58), (58, 52, 46), variance=6, scale_grid=1, seed=225 + i) # Dark hooked tip!
        noisy_fill(img, (100, 0, 128, 24), (214, 168, 78), variance=10, scale_grid=1, seed=230 + i) # Scaly yellow legs
        img.save(ent_dir / f"dodo_{i}.png")

    # 4) Utahraptor (128x128) - 3 variants + Saddle at (0, 96)
    raptor_palettes = [
        ((66, 102, 58), (178, 88, 44), (196, 62, 42)),   # Classic ARK Jungle Green & Orange Feather Crest
        ((62, 64, 72), (168, 46, 46), (212, 74, 52)),    # Obsidian Pack Alpha
        ((156, 124, 76), (88, 64, 44), (72, 138, 124)),  # Badlands Sand Hunter
    ]
    for i, (hide_col, stripe_col, feather_col) in enumerate(raptor_palettes):
        img = Image.new("RGBA", (128, 128), (0, 0, 0, 255))
        noisy_fill(img, (0, 0, 128, 95), hide_col, variance=15, scale_grid=2, seed=300 + i)
        # Tiger stripes across torso & tail
        d = ImageDraw.Draw(img)
        for sx in range(4, 120, 9):
            d.rectangle([sx, 2, sx + 3, 34], fill=shade(stripe_col, 0.9))
        # Feather crest & tail frond
        noisy_fill(img, (98, 38, 128, 60), feather_col, variance=12, scale_grid=1, seed=310 + i)
        noisy_fill(img, (72, 74, 128, 92), feather_col, variance=12, scale_grid=1, seed=315 + i)
        # White teeth & dark sickle claws
        noisy_fill(img, (76, 39, 98, 46), (242, 240, 230), variance=5, scale_grid=1, seed=320)
        noisy_fill(img, (56, 72, 72, 86), (38, 36, 34), variance=5, scale_grid=1, seed=321)
        # Stitched Leather Raptor Saddle at y=96..127
        noisy_fill(img, (0, 96, 128, 128), (118, 74, 42), variance=10, scale_grid=2, seed=330)
        d.rectangle([38, 96, 76, 112], fill=(78, 48, 28, 255))
        img.save(ent_dir / f"raptor_{i}.png")

    # 5) Triceratops (256x128) - 3 variants + Saddle at (0, 100)
    trike_palettes = [
        ((114, 104, 86), (178, 134, 78)),
        ((82, 98, 78), (146, 168, 96)),
        ((126, 78, 68), (204, 152, 92)),
    ]
    for i, (body_col, frill_pattern) in enumerate(trike_palettes):
        img = Image.new("RGBA", (256, 128), (0, 0, 0, 255))
        noisy_fill(img, (0, 0, 256, 99), body_col, variance=14, scale_grid=2, seed=400 + i)
        # Frill war-paint pattern & ivory horns at (88..126, 58..92)
        noisy_fill(img, (0, 76, 92, 98), frill_pattern, variance=14, scale_grid=2, seed=410 + i)
        noisy_fill(img, (86, 58, 126, 92), (232, 222, 194), variance=8, scale_grid=1, seed=420 + i)
        # Trike Leather Saddle at y=100..127
        noisy_fill(img, (0, 100, 128, 128), (124, 78, 44), variance=10, scale_grid=2, seed=430)
        img.save(ent_dir / f"triceratops_{i}.png")

    # 6) Pteranodon (128x128) - 3 variants + Saddle at (0, 100)
    ptero_palettes = [
        ((124, 94, 78), (218, 102, 64), (168, 134, 112)),
        ((74, 112, 126), (56, 204, 188), (122, 158, 168)),
        ((96, 82, 108), (224, 174, 68), (144, 126, 152)),
    ]
    for i, (body_col, crest_col, wing_col) in enumerate(ptero_palettes):
        img = Image.new("RGBA", (128, 128), (0, 0, 0, 255))
        noisy_fill(img, (0, 0, 128, 49), body_col, variance=12, scale_grid=2, seed=500 + i)
        noisy_fill(img, (78, 20, 128, 40), crest_col, variance=10, scale_grid=1, seed=510 + i)
        noisy_fill(img, (20, 20, 78, 44), (214, 178, 112), variance=9, scale_grid=1, seed=515 + i)
        noisy_fill(img, (0, 50, 128, 99), wing_col, variance=11, scale_grid=2, seed=520 + i)
        noisy_fill(img, (0, 100, 128, 128), (112, 70, 40), variance=9, scale_grid=2, seed=530)
        img.save(ent_dir / f"pteranodon_{i}.png")

    # 7) Tyrannosaurus Rex (256x256) - 3 Apex variants + Saddle at (0, 176)
    rex_palettes = [
        ((68, 64, 58), (42, 38, 34)),     # Classic ARK Charcoal & Ash Apex Rex
        ((76, 92, 64), (44, 56, 38)),     # Jungle Tyrant Green
        ((98, 48, 42), (48, 28, 26)),     # Volcanic Alpha Crimson
    ]
    for i, (hide_col, back_col) in enumerate(rex_palettes):
        img = Image.new("RGBA", (256, 256), (0, 0, 0, 255))
        noisy_fill(img, (0, 0, 256, 175), hide_col, variance=16, scale_grid=2, seed=600 + i)
        noisy_fill(img, (0, 32, 120, 60), back_col, variance=12, scale_grid=2, seed=610 + i)
        # Underbelly lighter counter-shading
        noisy_fill(img, (118, 26, 200, 54), shade(hide_col, 1.32)[:3], variance=10, scale_grid=2, seed=615 + i)
        # Ivory serrated teeth strips at (154..204, 84..102) and (78..124, 104..118)
        noisy_fill(img, (154, 84, 210, 104), (245, 242, 228), variance=6, scale_grid=1, seed=620)
        noisy_fill(img, (78, 104, 130, 120), (245, 242, 228), variance=6, scale_grid=1, seed=621)
        # Talons
        noisy_fill(img, (98, 146, 132, 168), (34, 32, 30), variance=5, scale_grid=1, seed=622)
        # Armored Metal-Reinforced Rex Saddle at y=176..255
        noisy_fill(img, (0, 176, 256, 256), (108, 66, 38), variance=10, scale_grid=2, seed=630)
        noisy_fill(img, (60, 176, 120, 205), (148, 156, 168), variance=9, scale_grid=1, seed=631)
        img.save(ent_dir / f"trex_{i}.png")

    # 8) Projectile ArrowRenderer UV sheets (32x32)
    for name, shaft_col, tip_col, plume_col in [
        ("thrown_spear", (152, 112, 62, 255), (128, 132, 138, 255), (196, 178, 132, 255)),
        ("tranq_arrow", (138, 102, 58, 255), (68, 224, 96, 255), (52, 198, 112, 255)),
    ]:
        arr = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
        ad = ImageDraw.Draw(arr)
        ad.rectangle([0, 0, 16, 5], fill=shaft_col)
        ad.rectangle([0, 0, 4, 5], fill=tip_col)
        ad.rectangle([12, 0, 16, 5], fill=plume_col)
        ad.rectangle([0, 5, 16, 10], fill=shaft_col)
        ad.rectangle([0, 10, 5, 15], fill=plume_col)
        arr.save(ent_dir / f"{name}.png")


def generate_blocks_and_worldgen():
    blk_tex = ASSETS / "textures" / "block"
    blk_tex.mkdir(parents=True, exist_ok=True)

    # 1) Rich Metal Node (golden-bronze ARK ore veins)
    metal = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    noisy_fill(metal, (0, 0, 16, 16), (108, 98, 86), variance=14, scale_grid=1, seed=701)
    md = ImageDraw.Draw(metal)
    for x, y in [(2, 3), (3, 4), (4, 3), (9, 2), (10, 3), (11, 4), (5, 10), (6, 11), (7, 10), (12, 11), (13, 12)]:
        md.point((x, y), fill=(238, 188, 76, 255))
        md.point((x, min(15, y + 1)), fill=(192, 138, 44, 255))
    metal.save(blk_tex / "rich_metal_node.png")

    # 2) ARK Crystal Cluster (cross cutout)
    cryst = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    cd = ImageDraw.Draw(cryst)
    cd.polygon([(8, 1), (11, 15), (5, 15)], fill=(176, 246, 255, 235), outline=(235, 255, 255, 255))
    cd.polygon([(3, 5), (7, 15), (2, 15)], fill=(124, 224, 248, 225), outline=(210, 252, 255, 255))
    cd.polygon([(13, 4), (14, 15), (9, 15)], fill=(138, 232, 252, 225), outline=(220, 252, 255, 255))
    cryst.save(blk_tex / "ark_crystal_cluster.png")

    # 3) ARK Obsidian Deposit
    obs = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    noisy_fill(obs, (0, 0, 16, 16), (26, 22, 36), variance=10, scale_grid=1, seed=703)
    od = ImageDraw.Draw(obs)
    for x, y in [(3, 4), (4, 5), (10, 3), (11, 4), (7, 11), (8, 12)]:
        od.point((x, y), fill=(96, 68, 138, 255))
    obs.save(blk_tex / "ark_obsidian_deposit.png")

    # 4) River Flint Rock
    flint_blk = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    noisy_fill(flint_blk, (0, 0, 16, 16), (138, 134, 124), variance=12, scale_grid=1, seed=704)
    fd = ImageDraw.Draw(flint_blk)
    for x, y in [(4, 4), (5, 4), (10, 9), (11, 9), (6, 12)]:
        fd.point((x, y), fill=(52, 50, 48, 255))
    flint_blk.save(blk_tex / "river_flint_rock.png")

    # 5) ARK Berry Bush (stages 0..3)
    for stage in range(4):
        bush = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        bd = ImageDraw.Draw(bush)
        rng = random.Random(710 + stage)
        top_y = 6 if stage < 2 else 2
        for y in range(top_y, 16):
            half_w = 5 if stage < 2 else 7
            for x in range(8 - half_w, 8 + half_w):
                if rng.random() < 0.78:
                    g_val = rng.randint(105, 162)
                    bd.point((x, y), fill=(42, g_val, 44, 255))
        if stage >= 2:
            berry_cols = [(235, 56, 68, 255), (164, 72, 238, 255), (58, 52, 68, 255), (242, 214, 68, 255)]
            for _ in range(5 if stage == 2 else 11):
                bx = rng.randint(3, 12)
                by = rng.randint(4, 13)
                bd.point((bx, by), fill=rng.choice(berry_cols))
        bush.save(blk_tex / f"ark_berry_bush_stage{stage}.png")

    # 6) Mortar, Smithy, Obelisk Cores, Terminal, Supply Crate textures
    mortar = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    noisy_fill(mortar, (0, 0, 16, 16), (124, 122, 118), variance=12, scale_grid=1, seed=720)
    mortar.save(blk_tex / "mortar_and_pestle.png")

    smithy = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    noisy_fill(smithy, (0, 0, 16, 6), (82, 88, 96), variance=9, scale_grid=1, seed=721)
    noisy_fill(smithy, (0, 6, 16, 16), (118, 82, 48), variance=10, scale_grid=1, seed=722)
    smithy.save(blk_tex / "smithy_table.png")

    for name, glow_rgb in [
        ("green_obelisk_core", (56, 242, 123)),
        ("blue_obelisk_core", (61, 155, 255)),
        ("red_obelisk_core", (255, 66, 82)),
        ("obelisk_terminal", (44, 232, 245)),
        ("supply_crate", (255, 214, 72)),
    ]:
        core = Image.new("RGBA", (16, 16), (22, 28, 36, 255))
        cd = ImageDraw.Draw(core)
        cd.rectangle([0, 0, 15, 15], outline=(58, 68, 82, 255))
        cd.rectangle([2, 2, 13, 13], outline=glow_rgb + (255,))
        cd.rectangle([5, 5, 10, 10], fill=glow_rgb + (255,))
        core.save(blk_tex / f"{name}.png")

    # Standard cube_all blocks
    cube_blocks = [
        "rich_metal_node",
        "ark_obsidian_deposit",
        "river_flint_rock",
        "smithy_table",
        "green_obelisk_core",
        "blue_obelisk_core",
        "red_obelisk_core",
    ]
    for b in cube_blocks:
        write_json(ASSETS / "blockstates" / f"{b}.json", {
            "variants": {"": {"model": f"arkcraft:block/{b}"}}
        })
        write_json(ASSETS / "models" / "block" / f"{b}.json", {
            "parent": "minecraft:block/cube_all",
            "textures": {"all": f"arkcraft:block/{b}"}
        })
        write_json(ASSETS / "models" / "item" / f"{b}.json", {
            "parent": f"arkcraft:block/{b}"
        })

    # Crystal Cluster (cutout cross)
    write_json(ASSETS / "blockstates" / "ark_crystal_cluster.json", {
        "variants": {"": {"model": "arkcraft:block/ark_crystal_cluster"}}
    })
    write_json(ASSETS / "models" / "block" / "ark_crystal_cluster.json", {
        "parent": "minecraft:block/cross",
        "render_type": "minecraft:cutout",
        "textures": {"cross": "arkcraft:block/ark_crystal_cluster"}
    })
    write_json(ASSETS / "models" / "item" / "ark_crystal_cluster.json", {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": "arkcraft:block/ark_crystal_cluster"}
    })

    # ARK Berry Bush (stages 0..3)
    bush_variants = {}
    for s in range(4):
        bush_variants[f"age={s}"] = {"model": f"arkcraft:block/ark_berry_bush_stage{s}"}
        write_json(ASSETS / "models" / "block" / f"ark_berry_bush_stage{s}.json", {
            "parent": "minecraft:block/cross",
            "render_type": "minecraft:cutout",
            "textures": {"cross": f"arkcraft:block/ark_berry_bush_stage{s}"}
        })
    write_json(ASSETS / "blockstates" / "ark_berry_bush.json", {"variants": bush_variants})
    write_json(ASSETS / "models" / "item" / "ark_berry_bush.json", {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": "arkcraft:block/ark_berry_bush_stage3"}
    })

    # Custom 3D Voxel Block Model: Mortar and Pestle!
    write_json(ASSETS / "blockstates" / "mortar_and_pestle.json", {
        "variants": {"": {"model": "arkcraft:block/mortar_and_pestle"}}
    })
    write_json(ASSETS / "models" / "block" / "mortar_and_pestle.json", {
        "parent": "minecraft:block/block",
        "textures": {
            "stone": "arkcraft:block/mortar_and_pestle",
            "particle": "arkcraft:block/mortar_and_pestle"
        },
        "elements": [
            {"from": [3, 0, 3], "to": [13, 6, 13], "faces": {
                "up": {"texture": "#stone"}, "down": {"texture": "#stone"},
                "north": {"texture": "#stone"}, "south": {"texture": "#stone"},
                "west": {"texture": "#stone"}, "east": {"texture": "#stone"}
            }},
            {"from": [7, 4, 7], "to": [10, 10, 10], "faces": {
                "up": {"texture": "#stone"}, "down": {"texture": "#stone"},
                "north": {"texture": "#stone"}, "south": {"texture": "#stone"},
                "west": {"texture": "#stone"}, "east": {"texture": "#stone"}
            }}
        ]
    })
    write_json(ASSETS / "models" / "item" / "mortar_and_pestle.json", {"parent": "arkcraft:block/mortar_and_pestle"})

    # Custom 3D Block Models: Obelisk Terminal & Supply Crate
    for special in ["obelisk_terminal", "supply_crate"]:
        write_json(ASSETS / "blockstates" / f"{special}.json", {
            "variants": {"": {"model": f"arkcraft:block/{special}"}}
        })
        write_json(ASSETS / "models" / "block" / f"{special}.json", {
            "parent": "minecraft:block/block",
            "textures": {
                "tex": f"arkcraft:block/{special}",
                "particle": f"arkcraft:block/{special}"
            },
            "elements": [
                {"from": [2, 0, 2], "to": [14, 15, 14], "faces": {
                    "up": {"texture": "#tex"}, "down": {"texture": "#tex"},
                    "north": {"texture": "#tex"}, "south": {"texture": "#tex"},
                    "west": {"texture": "#tex"}, "east": {"texture": "#tex"}
                }}
            ]
        })
        write_json(ASSETS / "models" / "item" / f"{special}.json", {"parent": f"arkcraft:block/{special}"})


def draw_pixel_icon(path: Path, kind: str, col1, col2=(120, 90, 55)):
    ensure_parent(path)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    if kind == "implant":
        d.polygon([(8, 1), (14, 8), (8, 15), (2, 8)], fill=(44, 232, 245, 255), outline=(220, 255, 255, 255))
        d.polygon([(8, 4), (11, 8), (8, 12), (5, 8)], fill=(255, 255, 255, 255))
    elif kind == "berry":
        for cx, cy in [(6, 9), (10, 9), (8, 6), (8, 11)]:
            d.ellipse([cx - 2, cy - 2, cx + 2, cy + 2], fill=col1 + (255,), outline=shade(col1, 0.55))
        d.rectangle([7, 2, 9, 4], fill=(62, 168, 64, 255))
    elif kind == "jar":
        d.rectangle([5, 2, 10, 4], fill=(168, 124, 74, 255))
        d.rectangle([4, 4, 11, 13], fill=(210, 235, 245, 220), outline=(90, 110, 125, 255))
        d.rectangle([5, 6, 10, 12], fill=col1 + (255,))
    elif kind == "meat":
        d.ellipse([2, 4, 13, 13], fill=col1 + (255,), outline=shade(col1, 0.6))
        d.ellipse([4, 6, 7, 9], fill=(245, 235, 220, 255))
    elif kind == "pick":
        d.line([(2, 13), (12, 3)], fill=col2 + (255,), width=2)
        d.line([(6, 2), (13, 3)], fill=col1 + (255,), width=2)
        d.line([(13, 3), (14, 9)], fill=col1 + (255,), width=2)
    elif kind == "hatchet":
        d.line([(2, 13), (12, 3)], fill=col2 + (255,), width=2)
        d.polygon([(8, 2), (14, 5), (11, 9), (7, 6)], fill=col1 + (255,), outline=shade(col1, 0.65))
    elif kind == "club":
        d.line([(2, 14), (7, 9)], fill=col2 + (255,), width=2)
        d.polygon([(6, 8), (12, 2), (14, 4), (8, 10)], fill=col1 + (255,), outline=shade(col1, 0.65))
    elif kind == "spear":
        d.line([(1, 14), (12, 3)], fill=col2 + (255,), width=2)
        d.polygon([(11, 4), (15, 1), (12, 5)], fill=col1 + (255,))
    elif kind == "bow":
        d.arc([2, 1, 13, 14], start=240, end=120, fill=col1 + (255,), width=2)
        d.line([(5, 2), (5, 13)], fill=(220, 230, 220, 255), width=1)
    elif kind == "arrow":
        d.line([(2, 13), (13, 2)], fill=col2 + (255,), width=1)
        d.polygon([(11, 2), (14, 1), (13, 4)], fill=col1 + (255,))
        d.rectangle([2, 12, 4, 14], fill=col1 + (255,))
    elif kind == "rifle":
        d.line([(1, 13), (6, 9)], fill=col2 + (255,), width=3)
        d.line([(5, 9), (14, 2)], fill=col1 + (255,), width=2)
    elif kind == "bola":
        d.arc([3, 3, 12, 12], start=0, end=360, fill=col2 + (255,), width=1)
        for bx, by in [(3, 7), (12, 7), (8, 13)]:
            d.ellipse([bx - 2, by - 2, bx + 2, by + 2], fill=col1 + (255,))
    elif kind == "saddle":
        d.polygon([(2, 10), (5, 5), (11, 5), (14, 10), (12, 13), (4, 13)], fill=col1 + (255,), outline=shade(col1, 0.6))
        d.rectangle([6, 7, 10, 12], fill=col2 + (255,))
    elif kind == "ingot":
        d.polygon([(2, 10), (5, 5), (13, 5), (10, 10)], fill=col1 + (255,), outline=shade(col1, 0.65))
        d.polygon([(2, 10), (10, 10), (13, 8), (13, 11), (10, 13), (2, 13)], fill=shade(col1, 0.8))
    else:
        d.ellipse([3, 3, 12, 12], fill=col1 + (255,), outline=shade(col1, 0.6))
        d.ellipse([5, 5, 8, 8], fill=shade(col1, 1.25))

    img.save(path)


def generate_items():
    item_tex = ASSETS / "textures" / "item"
    item_models = ASSETS / "models" / "item"

    specs = [
        ("specimen_implant", "implant", (44, 232, 245), (255, 255, 255), "generated"),
        ("thatch", "bundle", (214, 188, 96), (168, 138, 62), "generated"),
        ("fiber", "bundle", (128, 168, 86), (86, 122, 54), "generated"),
        ("flint", "bundle", (72, 70, 68), (142, 138, 132), "generated"),
        ("hide", "saddle", (156, 104, 64), (118, 76, 44), "generated"),
        ("chitin", "bundle", (188, 174, 148), (132, 118, 96), "generated"),
        ("raw_metal", "bundle", (204, 156, 72), (112, 104, 96), "generated"),
        ("metal_ingot", "ingot", (196, 206, 218), (124, 136, 148), "generated"),
        ("crystal", "implant", (182, 246, 255), (255, 255, 255), "generated"),
        ("organic_polymer", "bundle", (168, 212, 224), (92, 128, 142), "generated"),

        ("narcoberry", "berry", (56, 44, 72), (0, 0, 0), "generated"),
        ("mejoberry", "berry", (168, 68, 232), (0, 0, 0), "generated"),
        ("tintoberry", "berry", (228, 52, 62), (0, 0, 0), "generated"),
        ("stimberry", "berry", (238, 236, 226), (0, 0, 0), "generated"),
        ("narcotic", "jar", (64, 218, 88), (0, 0, 0), "generated"),
        ("stimulant", "jar", (242, 224, 92), (0, 0, 0), "generated"),

        ("raw_dino_meat", "meat", (204, 62, 62), (0, 0, 0), "generated"),
        ("cooked_dino_meat", "meat", (138, 78, 46), (0, 0, 0), "generated"),
        ("raw_prime_meat", "meat", (238, 42, 78), (0, 0, 0), "generated"),
        ("cooked_prime_meat", "meat", (168, 88, 42), (0, 0, 0), "generated"),
        ("waterskin", "jar", (148, 102, 62), (0, 0, 0), "generated"),

        ("ark_stone_pick", "pick", (136, 136, 136), (132, 96, 56), "handheld"),
        ("ark_stone_hatchet", "hatchet", (136, 136, 136), (132, 96, 56), "handheld"),
        ("ark_metal_pick", "pick", (202, 212, 224), (122, 86, 48), "handheld"),
        ("ark_metal_hatchet", "hatchet", (202, 212, 224), (122, 86, 48), "handheld"),

        ("wooden_club", "club", (148, 106, 62), (108, 74, 42), "handheld"),
        ("slingshot", "bow", (146, 104, 58), (212, 196, 152), "handheld"),
        ("wooden_spear", "spear", (148, 148, 152), (154, 114, 64), "handheld"),
        ("metal_pike", "spear", (214, 224, 236), (112, 82, 52), "handheld"),
        ("bola", "bola", (128, 128, 132), (168, 134, 82), "generated"),
        ("tranq_bow", "bow", (136, 98, 54), (72, 224, 96), "handheld"),
        ("tranq_arrow", "arrow", (72, 228, 98), (146, 108, 62), "generated"),
        ("longneck_rifle", "rifle", (86, 94, 104), (134, 86, 48), "handheld"),
        ("tranq_dart", "arrow", (204, 72, 238), (192, 202, 212), "generated"),
        ("ark_spyglass", "club", (214, 178, 76), (176, 242, 255), "handheld"),

        ("raptor_saddle", "saddle", (138, 84, 46), (198, 86, 48), "generated"),
        ("trike_saddle", "saddle", (128, 78, 44), (186, 152, 84), "generated"),
        ("pteranodon_saddle", "saddle", (142, 88, 52), (72, 188, 204), "generated"),
        ("rex_saddle", "saddle", (96, 58, 36), (176, 186, 198), "generated"),
    ]

    for name, kind, c1, c2, parent_type in specs:
        draw_pixel_icon(item_tex / f"{name}.png", kind, c1, c2)
        write_json(item_models / f"{name}.json", {
            "parent": f"minecraft:item/{parent_type}",
            "textures": {"layer0": f"arkcraft:item/{name}"}
        })

    # Spawn egg item models
    for egg in ["dodo_spawn_egg", "raptor_spawn_egg", "triceratops_spawn_egg", "pteranodon_spawn_egg", "trex_spawn_egg"]:
        write_json(item_models / f"{egg}.json", {
            "parent": "minecraft:item/template_spawn_egg"
        })


def generate_data_files():
    # 1) Mineable with Pickaxe tag
    write_json(RES / "data" / "minecraft" / "tags" / "blocks" / "mineable" / "pickaxe.json", {
        "replace": False,
        "values": [
            "arkcraft:rich_metal_node",
            "arkcraft:ark_crystal_cluster",
            "arkcraft:ark_obsidian_deposit",
            "arkcraft:river_flint_rock",
            "arkcraft:mortar_and_pestle",
            "arkcraft:smithy_table"
        ]
    })

    # 2) Block Loot Tables
    block_drops = {
        "rich_metal_node": ("arkcraft:raw_metal", 2),
        "ark_crystal_cluster": ("arkcraft:crystal", 2),
        "ark_obsidian_deposit": ("minecraft:obsidian", 1),
        "river_flint_rock": ("arkcraft:flint", 2),
        "ark_berry_bush": ("arkcraft:fiber", 2),
        "mortar_and_pestle": ("arkcraft:mortar_and_pestle", 1),
        "smithy_table": ("arkcraft:smithy_table", 1),
        "supply_crate": ("arkcraft:narcotic", 3),
    }
    for blk, (drop_item, cnt) in block_drops.items():
        write_json(DATA / "loot_tables" / "blocks" / f"{blk}.json", {
            "type": "minecraft:block",
            "pools": [{
                "rolls": 1.0,
                "entries": [{
                    "type": "minecraft:item",
                    "name": drop_item,
                    "functions": [{"function": "minecraft:set_count", "count": cnt}]
                }]
            }]
        })

    # 3) Smelting & Campfire Recipes
    write_json(DATA / "recipes" / "smelt_raw_metal.json", {
        "type": "minecraft:smelting",
        "ingredient": {"item": "arkcraft:raw_metal"},
        "result": "arkcraft:metal_ingot",
        "experience": 0.7,
        "cookingtime": 200
    })
    write_json(DATA / "recipes" / "blast_raw_metal.json", {
        "type": "minecraft:blasting",
        "ingredient": {"item": "arkcraft:raw_metal"},
        "result": "arkcraft:metal_ingot",
        "experience": 0.7,
        "cookingtime": 100
    })
    for raw_id, cooked_id in [("raw_dino_meat", "cooked_dino_meat"), ("raw_prime_meat", "cooked_prime_meat")]:
        write_json(DATA / "recipes" / f"cook_{raw_id}.json", {
            "type": "minecraft:smelting",
            "ingredient": {"item": f"arkcraft:{raw_id}"},
            "result": f"arkcraft:{cooked_id}",
            "experience": 0.35,
            "cookingtime": 200
        })
        write_json(DATA / "recipes" / f"campfire_{raw_id}.json", {
            "type": "minecraft:campfire_cooking",
            "ingredient": {"item": f"arkcraft:{raw_id}"},
            "result": f"arkcraft:{cooked_id}",
            "experience": 0.35,
            "cookingtime": 400
        })

    # 4) Worldgen Configured Features, Placed Features & Forge Biome Modifiers!
    # 4a) Rich Metal Nodes (ore veins near surface & hills)
    write_json(DATA / "worldgen" / "configured_feature" / "ark_metal_nodes.json", {
        "type": "minecraft:ore",
        "config": {
            "size": 7,
            "discard_chance_on_air_exposure": 0.0,
            "targets": [
                {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"},
                 "state": {"Name": "arkcraft:rich_metal_node"}}
            ]
        }
    })
    write_json(DATA / "worldgen" / "placed_feature" / "ark_metal_nodes.json", {
        "feature": "arkcraft:ark_metal_nodes",
        "placement": [
            {"type": "minecraft:count", "count": 10},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:height_range", "height": {
                "type": "minecraft:uniform",
                "min_inclusive": {"absolute": 52},
                "max_inclusive": {"absolute": 180}
            }},
            {"type": "minecraft:biome"}
        ]
    })

    # 4b) ARK Obsidian Deposits
    write_json(DATA / "worldgen" / "configured_feature" / "ark_obsidian_deposits.json", {
        "type": "minecraft:ore",
        "config": {
            "size": 5,
            "discard_chance_on_air_exposure": 0.0,
            "targets": [
                {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"},
                 "state": {"Name": "arkcraft:ark_obsidian_deposit"}}
            ]
        }
    })
    write_json(DATA / "worldgen" / "placed_feature" / "ark_obsidian_deposits.json", {
        "feature": "arkcraft:ark_obsidian_deposits",
        "placement": [
            {"type": "minecraft:count", "count": 5},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:height_range", "height": {
                "type": "minecraft:uniform",
                "min_inclusive": {"absolute": 75},
                "max_inclusive": {"absolute": 220}
            }},
            {"type": "minecraft:biome"}
        ]
    })

    # 4c) Wild ARK Berry Bushes (surface vegetation patches!)
    write_json(DATA / "worldgen" / "configured_feature" / "ark_berry_patch.json", {
        "type": "minecraft:random_patch",
        "config": {
            "tries": 24,
            "xz_spread": 6,
            "y_spread": 2,
            "feature": {
                "feature": {
                    "type": "minecraft:simple_block",
                    "config": {
                        "to_place": {
                            "type": "minecraft:simple_state_provider",
                            "state": {"Name": "arkcraft:ark_berry_bush", "Properties": {"age": "3"}}
                        }
                    }
                },
                "placement": [
                    {"type": "minecraft:block_predicate_filter", "predicate": {
                        "type": "minecraft:matching_blocks",
                        "blocks": "minecraft:air"
                    }}
                ]
            }
        }
    })
    write_json(DATA / "worldgen" / "placed_feature" / "ark_berry_patch.json", {
        "feature": "arkcraft:ark_berry_patch",
        "placement": [
            {"type": "minecraft:rarity_filter", "chance": 3},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
            {"type": "minecraft:biome"}
        ]
    })

    # 4d) ARK Crystal Clusters on Mountain / Hill Surfaces
    write_json(DATA / "worldgen" / "configured_feature" / "ark_crystal_patch.json", {
        "type": "minecraft:random_patch",
        "config": {
            "tries": 14,
            "xz_spread": 4,
            "y_spread": 2,
            "feature": {
                "feature": {
                    "type": "minecraft:simple_block",
                    "config": {
                        "to_place": {
                            "type": "minecraft:simple_state_provider",
                            "state": {"Name": "arkcraft:ark_crystal_cluster"}
                        }
                    }
                },
                "placement": [
                    {"type": "minecraft:block_predicate_filter", "predicate": {
                        "type": "minecraft:matching_blocks",
                        "blocks": "minecraft:air"
                    }}
                ]
            }
        }
    })
    write_json(DATA / "worldgen" / "placed_feature" / "ark_crystal_patch.json", {
        "feature": "arkcraft:ark_crystal_patch",
        "placement": [
            {"type": "minecraft:rarity_filter", "chance": 4},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
            {"type": "minecraft:biome"}
        ]
    })

    # 4e) Forge Biome Modifiers for Worldgen Features & Wild Dinosaurs!
    write_json(DATA / "forge" / "biome_modifier" / "add_ark_ores.json", {
        "type": "forge:add_features",
        "biomes": "#minecraft:is_overworld",
        "features": [
            "arkcraft:ark_metal_nodes",
            "arkcraft:ark_obsidian_deposits"
        ],
        "step": "underground_ores"
    })
    write_json(DATA / "forge" / "biome_modifier" / "add_ark_berries.json", {
        "type": "forge:add_features",
        "biomes": "#minecraft:is_overworld",
        "features": [
            "arkcraft:ark_berry_patch"
        ],
        "step": "vegetal_decoration"
    })
    write_json(DATA / "forge" / "biome_modifier" / "add_ark_crystals.json", {
        "type": "forge:add_features",
        "biomes": "#minecraft:is_mountain",
        "features": [
            "arkcraft:ark_crystal_patch"
        ],
        "step": "vegetal_decoration"
    })

    # Dinosaur Natural Biome Spawns across Overworld!
    write_json(DATA / "forge" / "biome_modifier" / "spawn_beach_dinos.json", {
        "type": "forge:add_spawns",
        "biomes": "#minecraft:is_beach",
        "spawners": [
            {"type": "arkcraft:dodo", "weight": 35, "minCount": 2, "maxCount": 5},
            {"type": "arkcraft:pteranodon", "weight": 16, "minCount": 1, "maxCount": 3},
            {"type": "arkcraft:triceratops", "weight": 10, "minCount": 1, "maxCount": 2}
        ]
    })
    write_json(DATA / "forge" / "biome_modifier" / "spawn_jungle_forest_dinos.json", {
        "type": "forge:add_spawns",
        "biomes": "#minecraft:is_overworld",
        "spawners": [
            {"type": "arkcraft:dodo", "weight": 14, "minCount": 2, "maxCount": 4},
            {"type": "arkcraft:triceratops", "weight": 12, "minCount": 1, "maxCount": 3},
            {"type": "arkcraft:pteranodon", "weight": 10, "minCount": 1, "maxCount": 2},
            {"type": "arkcraft:raptor", "weight": 10, "minCount": 1, "maxCount": 3},
            {"type": "arkcraft:trex", "weight": 3, "minCount": 1, "maxCount": 1}
        ]
    })


def generate_langs():
    ru = {
        "itemGroup.arkcraft": "ARKCraft: Survival Evolved",

        "block.arkcraft.rich_metal_node": "Богатая жила металла ARK",
        "block.arkcraft.ark_crystal_cluster": "Друза кристалла ARK",
        "block.arkcraft.ark_obsidian_deposit": "Вулканическая залежь обсидиана ARK",
        "block.arkcraft.river_flint_rock": "Речной кремневый валун",
        "block.arkcraft.ark_berry_bush": "Дикий ягодный куст ARK",
        "block.arkcraft.mortar_and_pestle": "Ступка и пестик ARK",
        "block.arkcraft.smithy_table": "Верстак кузнеца ARK",
        "block.arkcraft.green_obelisk_core": "Энергоядро Зелёного Обелиска",
        "block.arkcraft.blue_obelisk_core": "Энергоядро Синего Обелиска",
        "block.arkcraft.red_obelisk_core": "Энергоядро Красного Обелиска",
        "block.arkcraft.obelisk_terminal": "Терминал Обелиска ARK",
        "block.arkcraft.supply_crate": "Луч снабжения ARK (Лук-дроп)",

        "item.arkcraft.specimen_implant": "Имплант образца выжившего",
        "item.arkcraft.thatch": "Солома",
        "item.arkcraft.fiber": "Волокно",
        "item.arkcraft.flint": "Кремень",
        "item.arkcraft.hide": "Шкура динозавра",
        "item.arkcraft.chitin": "Хитин / Кератин",
        "item.arkcraft.raw_metal": "Сырой металл ARK",
        "item.arkcraft.metal_ingot": "Слиток металла ARK",
        "item.arkcraft.crystal": "Кристалл ARK",
        "item.arkcraft.organic_polymer": "Органический полимер",

        "item.arkcraft.narcoberry": "Наркоберри",
        "item.arkcraft.mejoberry": "Межоберри",
        "item.arkcraft.tintoberry": "Тинтоберри",
        "item.arkcraft.stimberry": "Стимберри",
        "item.arkcraft.narcotic": "Наркотик",
        "item.arkcraft.stimulant": "Стимулятор",
        "item.arkcraft.raw_dino_meat": "Сырое мясо динозавра",
        "item.arkcraft.cooked_dino_meat": "Жареное мясо динозавра",
        "item.arkcraft.raw_prime_meat": "Сырое первосортное мясо",
        "item.arkcraft.cooked_prime_meat": "Жареное первосортное мясо",
        "item.arkcraft.waterskin": "Бурдюк для воды",

        "item.arkcraft.ark_stone_pick": "Каменная кирка ARK",
        "item.arkcraft.ark_stone_hatchet": "Каменный топор ARK",
        "item.arkcraft.ark_metal_pick": "Металлическая кирка ARK",
        "item.arkcraft.ark_metal_hatchet": "Металлический топор ARK",
        "item.arkcraft.wooden_club": "Деревянная дубинка (Оглушение)",
        "item.arkcraft.slingshot": "Рогатка ARK",
        "item.arkcraft.wooden_spear": "Деревянное метательное копьё",
        "item.arkcraft.metal_pike": "Металлическая пика",
        "item.arkcraft.bola": "Болас",
        "item.arkcraft.tranq_bow": "Лук охотника ARK",
        "item.arkcraft.tranq_arrow": "Транквилизаторная стрела",
        "item.arkcraft.longneck_rifle": "Примитивная винтовка (Longneck)",
        "item.arkcraft.tranq_dart": "Дротик с транквилизатором",
        "item.arkcraft.ark_spyglass": "Подзорная труба ARK",

        "item.arkcraft.raptor_saddle": "Седло на Раптора",
        "item.arkcraft.trike_saddle": "Седло на Трицератопса",
        "item.arkcraft.pteranodon_saddle": "Седло на Птеранодона",
        "item.arkcraft.rex_saddle": "Седло на Тираннозавра",

        "item.arkcraft.dodo_spawn_egg": "Яйцо призыва Додо",
        "item.arkcraft.raptor_spawn_egg": "Яйцо призыва Раптора",
        "item.arkcraft.triceratops_spawn_egg": "Яйцо призыва Трицератопса",
        "item.arkcraft.pteranodon_spawn_egg": "Яйцо призыва Птеранодона",
        "item.arkcraft.trex_spawn_egg": "Яйцо призыва Тираннозавра",

        "entity.arkcraft.dodo": "Додо",
        "entity.arkcraft.raptor": "Ютараптор",
        "entity.arkcraft.triceratops": "Трицератопс",
        "entity.arkcraft.pteranodon": "Птеранодон",
        "entity.arkcraft.trex": "Тираннозавр",
        "entity.arkcraft.thrown_spear": "Метательное копьё",
        "entity.arkcraft.thrown_bola": "Болас",
        "entity.arkcraft.tranq_arrow": "Транквилизаторная стрела",
        "entity.arkcraft.tranq_dart": "Дротик с транквилизатором",
        "entity.arkcraft.dino_title": "%s [Ур. %s]",

        "ing.arkcraft.stone": "Камень",
        "ing.arkcraft.wood": "Дерево",
        "ing.arkcraft.metal_ingot": "Слиток металла",
        "ing.arkcraft.spoiled_or_raw": "Сырое/тухлое мясо",

        "key.categories.arkcraft": "ARKCraft: Выживание и Динозавры",
        "key.arkcraft.survivor_gui": "Планшет выжившего ARK (Статы/Энграммы)",
        "key.arkcraft.dino_primary": "Атака / Бочка / Сбор динозавра",
        "key.arkcraft.dino_secondary": "Полёт / Рёв / Вторая способность",
        "key.arkcraft.toggle_prone": "Лечь ползком (Скрытность ARK)",
        "key.arkcraft.whistle_cycle": "Свист динозаврам (Приказы)",
        "key.arkcraft.inspect_implant": "Осмотреть имплант на руке",

        "screen.arkcraft.spawn_title": "Выбор точки спауна и Персонаж ARK",
        "screen.arkcraft.survivor_tablet": "Планшет выжившего ARK",

        "hud.arkcraft.over_encumbered": "⚠ ПЕРЕГРУЗКА ВЕСОМ! Выбросьте лишние предметы или прокачайте Вес [K]",
        "hud.arkcraft.prone_active": "Режим скрытности: ПОЛЗКОМ [V] (Динозавры хуже замечают вас)",

        "tooltip.arkcraft.implant_desc": "Личный био-имплант образца The Island",
        "tooltip.arkcraft.implant_use": "ПКМ или [K] — Открыть Статы, Энграммы, Персонажа и Езду",
        "tooltip.arkcraft.implant_survivor": "Выживший: %s (Уровень %s)",
        "tooltip.arkcraft.implant_xp": "Опыт: %s / %s XP",
        "tooltip.arkcraft.narcoberry": "+8.5 Оглушения (нужна для крафта Наркотика и сна динозавров)",
        "tooltip.arkcraft.mejoberry": "Любимая ягода травоядных динозавров при приручении!",
        "tooltip.arkcraft.tintoberry": "Утоляет жажду и слегка восстанавливает здоровье",
        "tooltip.arkcraft.stimberry": "Снимает оглушение и даёт выносливость, но усиливает жажду",
        "tooltip.arkcraft.narcotic": "+42 Оглушения! Удерживает динозавров во сне при приручении",
        "tooltip.arkcraft.stimulant": "Мгновенно бодрит (-42 Оглушения, +45 Выносливости)",
        "tooltip.arkcraft.raw_dino_meat": "Базовая еда для приручения плотоядных динозавров",
        "tooltip.arkcraft.cooked_dino_meat": "Сытный стейк выжившего",
        "tooltip.arkcraft.raw_prime_meat": "★ Ускоряет приручение хищников (Раптор, Птер, Т-Рекс) в 3 раза!",
        "tooltip.arkcraft.cooked_prime_meat": "Деликатес выжившего и отличная еда для хищников",
        "tooltip.arkcraft.waterskin": "Запас воды: %s%% (ПКМ по воде — наполнить)",
        "tooltip.arkcraft.pick_role": "Добывает больше Кремня, Сырого металла, Кристалла и Соломы",
        "tooltip.arkcraft.hatchet_role": "Добывает больше Камня, Древесины и Шкуры",
        "tooltip.arkcraft.club_torpor": "Оглушающий удар: +%s Торпора (масштабируется от Урона ближнего боя)",
        "tooltip.arkcraft.slingshot": "Стреляет камнем/кремнем, оглушая динозавров издалека",
        "tooltip.arkcraft.wooden_spear": "Ближний бой + Зажмите ПКМ для броска копья!",
        "tooltip.arkcraft.metal_pike": "Увеличенная дальность удара (+1.5 блока) и высокий пробивной урон",
        "tooltip.arkcraft.bola": "Зажмите ПКМ -> Связывает Додо, Раптора и Птеранодона на 15 секунд!",
        "tooltip.arkcraft.tranq_bow": "Автоматически выбирает Транквилизаторные стрелы при наличии",
        "tooltip.arkcraft.tranq_arrow": "Вводит сильное снотворное (мгновенно + в течение 4 сек.)",
        "tooltip.arkcraft.longneck_rifle": "Стреляет дротиками с транквилизатором (огромное оглушение без убийства!)",
        "tooltip.arkcraft.tranq_dart": "Боеприпас для винтовки Longneck (+210 Оглушения!)",
        "tooltip.arkcraft.spyglass": "Зажмите ПКМ для приближения и сканирования уровня/торпора динозавров",
        "tooltip.arkcraft.saddle_armor": "Броня седла: %s ед.",
        "tooltip.arkcraft.saddle_hint": "ПКМ по прирученному динозавру или в слот Седла (Shift+ПКМ)",

        "message.arkcraft.woke_up_beach": "Вы очнулись на берегах The Island, %s! Осмотрите имплант [H] или откройте Планшет [K].",
        "message.arkcraft.level_up": "★ НОВЫЙ УРОВЕНЬ ВЫЖИВШЕГО (%s)! Нажмите [K], чтобы прокачать статы и энграммы!",
        "message.arkcraft.dino_knocked_out": "✦ %s [Ур. %s] без сознания! Нажмите ПКМ, чтобы положить еду для приручения!",
        "message.arkcraft.dino_tamed": "★ ВЫ ПРИРУЧИЛИ ДИНОЗАВРА: %s [Ур. %s]!",
        "message.arkcraft.need_saddle": "Чтобы оседлать %s, скрафтите и наденьте подходящее Седло!",
        "message.arkcraft.bola_hit": "Болас опутал %s на 15 секунд!",
        "message.arkcraft.bola_too_large": "Это существо слишком огромное для обычного боласа!",
        "message.arkcraft.supply_locked": "Для открытия этого луча снабжения нужен %s уровень выжившего!",
        "message.arkcraft.supply_claimed": "✦ Вы забрали снаряжение из луча снабжения ARK (+35 XP)!",
        "message.arkcraft.supply_landed": "✦ Луч снабжения ARK опустился по координатам X:%s Z:%s!",
        "message.arkcraft.whistle_0": "Свист: ВСЯ СТАЯ ЗА МНОЙ (%s дино)",
        "message.arkcraft.whistle_1": "Свист: ВСЯ СТАЯ СТОЯТЬ НА МЕСТЕ (%s дино)",
        "message.arkcraft.whistle_2": "Свист: ПАССИВНЫЙ РЕЖИМ (%s дино)",
        "message.arkcraft.whistle_3": "Свист: РЕЖИМ ЗАЩИТЫ ХОЗЯИНА (%s дино)",
        "message.arkcraft.whistle_4": "Свист: АГРЕССИВНЫЙ РЕЖИМ (%s дино)"
    }

    en = {
        "itemGroup.arkcraft": "ARKCraft: Survival Evolved",

        "block.arkcraft.rich_metal_node": "Rich Metal Node",
        "block.arkcraft.ark_crystal_cluster": "ARK Crystal Cluster",
        "block.arkcraft.ark_obsidian_deposit": "ARK Obsidian Deposit",
        "block.arkcraft.river_flint_rock": "River Flint Rock",
        "block.arkcraft.ark_berry_bush": "Wild ARK Berry Bush",
        "block.arkcraft.mortar_and_pestle": "Mortar and Pestle",
        "block.arkcraft.smithy_table": "ARK Smithy",
        "block.arkcraft.green_obelisk_core": "Green Obelisk Energy Core",
        "block.arkcraft.blue_obelisk_core": "Blue Obelisk Energy Core",
        "block.arkcraft.red_obelisk_core": "Red Obelisk Energy Core",
        "block.arkcraft.obelisk_terminal": "ARK Obelisk Terminal",
        "block.arkcraft.supply_crate": "ARK Supply Crate",

        "item.arkcraft.specimen_implant": "Specimen Implant",
        "item.arkcraft.thatch": "Thatch",
        "item.arkcraft.fiber": "Fiber",
        "item.arkcraft.flint": "Flint",
        "item.arkcraft.hide": "Hide",
        "item.arkcraft.chitin": "Chitin / Keratin",
        "item.arkcraft.raw_metal": "Raw Metal",
        "item.arkcraft.metal_ingot": "ARK Metal Ingot",
        "item.arkcraft.crystal": "Crystal",
        "item.arkcraft.organic_polymer": "Organic Polymer",

        "item.arkcraft.narcoberry": "Narcoberry",
        "item.arkcraft.mejoberry": "Mejoberry",
        "item.arkcraft.tintoberry": "Tintoberry",
        "item.arkcraft.stimberry": "Stimberry",
        "item.arkcraft.narcotic": "Narcotic",
        "item.arkcraft.stimulant": "Stimulant",
        "item.arkcraft.raw_dino_meat": "Raw Dinosaur Meat",
        "item.arkcraft.cooked_dino_meat": "Cooked Dinosaur Meat",
        "item.arkcraft.raw_prime_meat": "Raw Prime Meat",
        "item.arkcraft.cooked_prime_meat": "Cooked Prime Meat",
        "item.arkcraft.waterskin": "Waterskin",

        "item.arkcraft.ark_stone_pick": "ARK Stone Pick",
        "item.arkcraft.ark_stone_hatchet": "ARK Stone Hatchet",
        "item.arkcraft.ark_metal_pick": "ARK Metal Pick",
        "item.arkcraft.ark_metal_hatchet": "ARK Metal Hatchet",
        "item.arkcraft.wooden_club": "Wooden Club",
        "item.arkcraft.slingshot": "Slingshot",
        "item.arkcraft.wooden_spear": "Wooden Spear",
        "item.arkcraft.metal_pike": "Metal Pike",
        "item.arkcraft.bola": "Bola",
        "item.arkcraft.tranq_bow": "ARK Hunter Bow",
        "item.arkcraft.tranq_arrow": "Tranquilizer Arrow",
        "item.arkcraft.longneck_rifle": "Longneck Rifle",
        "item.arkcraft.tranq_dart": "Tranquilizer Dart",
        "item.arkcraft.ark_spyglass": "ARK Spyglass",

        "item.arkcraft.raptor_saddle": "Raptor Saddle",
        "item.arkcraft.trike_saddle": "Triceratops Saddle",
        "item.arkcraft.pteranodon_saddle": "Pteranodon Saddle",
        "item.arkcraft.rex_saddle": "Rex Saddle",

        "item.arkcraft.dodo_spawn_egg": "Dodo Spawn Egg",
        "item.arkcraft.raptor_spawn_egg": "Utahraptor Spawn Egg",
        "item.arkcraft.triceratops_spawn_egg": "Triceratops Spawn Egg",
        "item.arkcraft.pteranodon_spawn_egg": "Pteranodon Spawn Egg",
        "item.arkcraft.trex_spawn_egg": "T-Rex Spawn Egg",

        "entity.arkcraft.dodo": "Dodo",
        "entity.arkcraft.raptor": "Utahraptor",
        "entity.arkcraft.triceratops": "Triceratops",
        "entity.arkcraft.pteranodon": "Pteranodon",
        "entity.arkcraft.trex": "Tyrannosaurus Rex",
        "entity.arkcraft.thrown_spear": "Thrown Spear",
        "entity.arkcraft.thrown_bola": "Thrown Bola",
        "entity.arkcraft.tranq_arrow": "Tranquilizer Arrow",
        "entity.arkcraft.tranq_dart": "Tranquilizer Dart",
        "entity.arkcraft.dino_title": "%s [Lv. %s]",

        "ing.arkcraft.stone": "Stone",
        "ing.arkcraft.wood": "Wood",
        "ing.arkcraft.metal_ingot": "Metal Ingot",
        "ing.arkcraft.spoiled_or_raw": "Raw/Spoiled Meat",

        "key.categories.arkcraft": "ARKCraft: Survival Evolved",
        "key.arkcraft.survivor_gui": "ARK Survivor Tablet (Stats/Engrams)",
        "key.arkcraft.dino_primary": "Dino Primary Attack / Barrel Roll",
        "key.arkcraft.dino_secondary": "Dino Secondary / Take-Off / Roar",
        "key.arkcraft.toggle_prone": "Toggle Prone Crawl",
        "key.arkcraft.whistle_cycle": "Cycle Dinosaur Whistle",
        "key.arkcraft.inspect_implant": "Inspect Specimen Implant",

        "screen.arkcraft.spawn_title": "ARK Spawn Region & Survivor Creator",
        "screen.arkcraft.survivor_tablet": "ARK Survivor Tablet",

        "hud.arkcraft.over_encumbered": "OVER-ENCUMBERED! Drop heavy items or upgrade Weight [K]",
        "hud.arkcraft.prone_active": "Stealth Mode: PRONE [V] (Reduced wild dinosaur aggro)",

        "tooltip.arkcraft.implant_desc": "The Island Specimen Bio-Implant",
        "tooltip.arkcraft.implant_use": "Right-Click or [K] — Open Stats, Engrams, Character & Riding",
        "tooltip.arkcraft.implant_survivor": "Survivor: %s (Level %s)",
        "tooltip.arkcraft.implant_xp": "Experience: %s / %s XP",
        "tooltip.arkcraft.narcoberry": "+8.5 Torpor (used for Narcotics & keeping dinos asleep)",
        "tooltip.arkcraft.mejoberry": "Preferred taming berry for herbivores!",
        "tooltip.arkcraft.tintoberry": "Restores thirst and slight health",
        "tooltip.arkcraft.stimberry": "Reduces torpor & boosts stamina, but drains water",
        "tooltip.arkcraft.narcotic": "+42 Torpor! Keeps unconscious dinos asleep while taming",
        "tooltip.arkcraft.stimulant": "Instantly reduces torpor (-42) and restores +45 Stamina",
        "tooltip.arkcraft.raw_dino_meat": "Standard carnivore taming meat",
        "tooltip.arkcraft.cooked_dino_meat": "Hearty cooked dino steak",
        "tooltip.arkcraft.raw_prime_meat": "3x faster carnivore taming (Raptor, Pteranodon, T-Rex)!",
        "tooltip.arkcraft.cooked_prime_meat": "Gourmet prime meat",
        "tooltip.arkcraft.waterskin": "Water stored: %s%% (Right-click water to refill)",
        "tooltip.arkcraft.pick_role": "Harvests more Flint, Raw Metal, Crystal & Thatch",
        "tooltip.arkcraft.hatchet_role": "Harvests more Stone, Wood & Hide",
        "tooltip.arkcraft.club_torpor": "Knockout strike: +%s Torpor (scales with Melee Damage)",
        "tooltip.arkcraft.slingshot": "Fires stones/flint to deal ranged Torpor",
        "tooltip.arkcraft.wooden_spear": "Melee thrust + Hold Right-Click to throw!",
        "tooltip.arkcraft.metal_pike": "Extended reach (+1.5 blocks) and heavy melee damage",
        "tooltip.arkcraft.bola": "Hold Right-Click -> Roots Dodo, Raptor & Pteranodon for 15s!",
        "tooltip.arkcraft.tranq_bow": "Prioritizes Tranquilizer Arrows automatically",
        "tooltip.arkcraft.tranq_arrow": "Injects potent narcotic torpor (instant + over 4s)",
        "tooltip.arkcraft.longneck_rifle": "Fires Tranquilizer Darts for massive safe Torpor",
        "tooltip.arkcraft.tranq_dart": "Ammo for Longneck Rifle (+210 Torpor!)",
        "tooltip.arkcraft.spyglass": "Hold Right-Click to zoom & scan distant dino stats/torpor",
        "tooltip.arkcraft.saddle_armor": "Saddle Armor: %s",
        "tooltip.arkcraft.saddle_hint": "Right-click tamed dino or place in Saddle Slot (Shift+Right-Click)",

        "message.arkcraft.woke_up_beach": "You woke up on The Island, %s! Press [H] to inspect your Implant or [K] for Stats & Engrams.",
        "message.arkcraft.level_up": "SURVIVOR LEVEL UP (%s)! Press [K] to upgrade Stats & learn Engrams!",
        "message.arkcraft.dino_knocked_out": "%s [Lv. %s] is UNCONSCIOUS! Right-click to place taming food inside!",
        "message.arkcraft.dino_tamed": "YOU TAMED A DINOSAUR: %s [Lv. %s]!",
        "message.arkcraft.need_saddle": "Equip a matching Saddle to ride %s!",
        "message.arkcraft.bola_hit": "Bola immobilized %s for 15 seconds!",
        "message.arkcraft.bola_too_large": "This creature is too massive for a regular Bola!",
        "message.arkcraft.supply_locked": "Requires Survivor Level %s to open this Supply Crate!",
        "message.arkcraft.supply_claimed": "Claimed ARK Supply Drop (+35 XP)!",
        "message.arkcraft.supply_landed": "An ARK Supply Crate has landed near X:%s Z:%s!",
        "message.arkcraft.whistle_0": "Whistle: ALL FOLLOW ME (%s dinos)",
        "message.arkcraft.whistle_1": "Whistle: ALL STOP (%s dinos)",
        "message.arkcraft.whistle_2": "Whistle: ALL PASSIVE (%s dinos)",
        "message.arkcraft.whistle_3": "Whistle: ALL NEUTRAL (%s dinos)",
        "message.arkcraft.whistle_4": "Whistle: ALL AGGRESSIVE (%s dinos)"
    }

    write_json(ASSETS / "lang" / "ru_ru.json", ru)
    write_json(ASSETS / "lang" / "en_us.json", en)


if __name__ == "__main__":
    generate_logo()
    generate_entity_textures()
    generate_blocks_and_worldgen()
    generate_items()
    generate_data_files()
    generate_langs()
    print("Generated all ARKCraft textures, models, worldgen, recipes, loot tables, and translations!")
