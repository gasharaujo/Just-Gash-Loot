"""Copy original art and generate versioned Minecraft resource definitions."""
from pathlib import Path
import json
import os
import shutil
import subprocess
import math
import struct
import zlib

ROOT = Path(__file__).resolve().parents[1]
COMMON = ROOT / "common/src/main/resources"
MODULES = ("neoforge-1.21.1", "neoforge-26.1.2")


def write_json(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")


def generate_recipes(module):
    modern = module == "neoforge-26.1.2"
    forge = module.startswith("forge-")
    data = ROOT / module / "src/main/resources/data/justgashloot"
    directory = data / ("recipes" if forge else "recipe")

    def ingredient(item):
        return item if modern else {"item": item}

    def enchanted(name):
        return {("neoforge:ingredient_type" if modern else "type"): "justgashloot:exact_enchantment",
                "enchantment": f"minecraft:{name}"}

    def recipe(name, pattern, key):
        write_json(directory / f"{name}.json", {
            "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
            "key": {letter: ingredient(value) if isinstance(value, str) else value for letter, value in key.items()},
            "result": {("item" if forge else "id"): f"justgashloot:{name}", "count": 1}})
        write_json(data / ("advancements" if forge else "advancement") / "recipes" / f"{name}.json", {
            "parent": "minecraft:recipes/root", "criteria": {
                "has_material": {"trigger": "minecraft:inventory_changed", "conditions": {
                    "items": [{"items": ["minecraft:iron_nugget"]}]}},
                "has_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipe": f"justgashloot:{name}"}}},
            "requirements": [["has_material", "has_recipe"]], "rewards": {"recipes": [f"justgashloot:{name}"]}})

    recipe("loot_tablet", ["nnn", "cac", "nnn"], {"n": "minecraft:iron_nugget", "c": "minecraft:cyan_stained_glass_pane", "a": "minecraft:light_blue_stained_glass_pane"})
    write_json(directory / "loot_generator.json", {"type": "justgashloot:loot_generator"})
    recipe("trial_simulator", ["KLK"], {"K": "#justgashloot:trial_keys" if modern else {"tag": "justgashloot:trial_keys"}, "L": "justgashloot:loot_generator"})
    recipe("upgrade_base", ["nMn", "MUM", "nMn"], {"n": "minecraft:iron_nugget", "M": "minecraft:polished_deepslate", "U": "minecraft:redstone_block"})
    metals = ["iron_block", "gold_block", "diamond_block", "emerald_block", "crying_obsidian"]
    for category, corner in (("energy", "minecraft:redstone_block"), ("speed", "minecraft:clock"),
                             ("quantity", enchanted("fortune")), ("quality", enchanted("looting"))):
        for tier, metal in enumerate(metals, 1):
            recipe(f"{category}_upgrade_{tier}", ["nMn", "MUM", "nMn"], {
                "n": corner, "M": f"minecraft:{metal}",
                "U": "justgashloot:upgrade_base" if tier == 1 else f"justgashloot:{category}_upgrade_{tier - 1}"})
    recipe("player_upgrade", ["nMn", "MUM", "nMn"], {"n": "minecraft:nether_star", "M": "minecraft:iron_block", "U": "justgashloot:upgrade_base"})


def generate_core(assets):
    """Draw a rotating pixel-art chest. Each frame shares a fixed isometric camera."""
    frames = 24
    size = 32
    pixels = bytearray()
    # The local front points toward the camera at the start of the animation.
    for frame in range(frames):
        angle = -frame * math.tau / frames
        sine, cosine = math.sin(angle), math.cos(angle)
        for row in range(size):
            pixels.append(0)  # PNG scanline filter.
            for col in range(size):
                sx = (col + 0.5 - size / 2) / (size * .29)
                sy = (row + 0.5 - size / 2) / (size * .29)
                # Trace from the viewer through each pixel, into the rotated box.
                color = (0, 0, 0, 0)
                for step in range(90):
                    depth = 1.8 - step * .04
                    x = sx * cosine - depth * sine
                    z = sx * sine + depth * cosine
                    y = -sy + depth * .48
                    if abs(x) > .84 or abs(z) > .68 or not -.67 <= y <= .64:
                        continue
                    if z > .60 and abs(x) < .14 and .00 < y < .38:
                        color = (255, 204, 92, 255)
                    elif abs(y - .20) < .065 or y < -.58:
                        color = (57, 30, 17, 255)
                    elif y > .55:
                        color = (235, 161, 73, 255)
                    elif abs(x) > .76 or abs(z) > .60:
                        color = (163, 88, 36, 255) if abs(x) > .76 else (198, 109, 46, 255)
                    else:
                        color = (130, 69, 29, 255)
                    break
                pixels.extend(color)
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))
    texture = assets / "textures/item/loot_core.png"
    texture.write_bytes(bytes.fromhex("89504e470d0a1a0a")
                        + chunk(b"IHDR", struct.pack(">IIBBBBB", size, size * frames, 8, 6, 0, 0, 0))
                        + chunk(b"IDAT", zlib.compress(pixels, 9)) + chunk(b"IEND", b""))
    write_json(texture.with_suffix(".png.mcmeta"), {"animation": {"frametime": 2}})


def main():
    assets = COMMON / "assets/justgashloot"
    textures = {
        "block/loot_generator_side": "Loot_Generator_side.png",
        "block/loot_generator_top": "lootGeneratorTop.png",
        "item/upgrade_base": "Upgrade_Base.png",
        "item/loot_tablet": "loot_tablet.png",
        "item/player_upgrade": "Player.png",
    }
    for category, source in (("energy", "Energy"), ("speed", "Speed"),
                             ("quantity", "Quantity"), ("quality", "Quallity")):
        for tier in range(1, 6):
            textures[f"item/{category}_upgrade_{tier}"] = f"{source}_{tier}.png"
    for name, original in textures.items():
        target = assets / f"textures/{name}.png"
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(ROOT / "assets" / original, target)
    # Minecraft shares its block/item atlas. Irregular dimensions disable mipmaps globally.
    java_home = os.environ.get("JAVA_HOME")
    java = str(Path(java_home) / "bin" / ("java.exe" if os.name == "nt" else "java")) if java_home else "java"
    subprocess.run([java, str(ROOT / "tools/PrepareTextures.java"), str(assets / "textures")], check=True)

    write_json(assets / "blockstates/loot_generator.json", {
        "variants": {"": {"model": "justgashloot:block/loot_generator"}}})
    write_json(assets / "models/block/loot_generator.json", {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {"side": "justgashloot:block/loot_generator_side",
                     "top": "justgashloot:block/loot_generator_top",
                     "bottom": "minecraft:block/smithing_table_top"}})
    write_json(assets / "models/item/loot_generator.json", {
        "parent": "justgashloot:block/loot_generator"})
    write_json(assets / "blockstates/trial_simulator.json", {"variants": {
        "operating=false": {"model": "justgashloot:block/trial_simulator"},
        "operating=true": {"model": "justgashloot:block/trial_simulator_operating"}}})
    for active in (False, True):
        name = "trial_simulator_operating" if active else "trial_simulator"
        suffix = "on_ominous" if active else "off"
        write_json(assets / f"models/block/{name}.json", {
            "parent": "minecraft:block/template_vault", "render_type": "minecraft:cutout",
            "textures": {"front": f"minecraft:block/vault_front_{suffix}", "side": f"minecraft:block/vault_side_{suffix}",
                         "top": "minecraft:block/smithing_table_top", "bottom": "minecraft:block/smithing_table_bottom"}})
    write_json(assets / "models/item/trial_simulator.json", {"parent": "justgashloot:block/trial_simulator"})
    generate_core(assets)
    items = ["loot_core", *(name.split("/")[1] for name in textures if name.startswith("item/"))]
    for name in items:
        write_json(assets / f"models/item/{name}.json", {
            "parent": "minecraft:item/generated", "textures": {"layer0": f"justgashloot:item/{name}"}})
    for name in ["loot_generator", "trial_simulator", *items]:
        write_json(ROOT / "neoforge-26.1.2/src/main/resources/assets/justgashloot/items" / f"{name}.json", {
            "model": {"type": "minecraft:model", "model": f"justgashloot:item/{name}"}})

    write_json(ROOT / "neoforge-26.3/src/main/resources/assets/justgashloot/items/loot_core.json", {
        "model": {"type": "minecraft:model", "model": "justgashloot:item/loot_core"}})
    for module in ("forge-1.20.1", *MODULES, "neoforge-26.3"):
        resource = ROOT / module / "src/main/resources/data"
        forge = module.startswith("forge-")
        tags = "tags/items" if forge else "tags/item"
        recipes = "recipes" if forge else "recipe"
        write_json(resource / "justgashloot" / recipes / "loot_generator.json", {"type": "justgashloot:loot_generator"})
        write_json(resource / "justgashloot" / tags / "lootgenerator_materials.json", {"replace": False, "values": [
            "justgashloot:loot_core", "minecraft:echo_shard", "minecraft:heart_of_the_sea", "minecraft:nether_star",
            "minecraft:totem_of_undying", "minecraft:turtle_egg", "minecraft:torchflower", "minecraft:pitcher_plant",
            "minecraft:sniffer_egg", "minecraft:netherite_upgrade_smithing_template", "minecraft:dragon_head"]})
        write_json(resource / "minecraft" / tags / "storage_blocks.json", {"replace": False, "values": [
            {"id": "#c:storage_blocks", "required": False}, {"id": "#forge:storage_blocks", "required": False}]})

    en = {"itemGroup.justgashloot": "Just Gash Loot",
          "block.justgashloot.loot_generator": "Loot Generator",
          "gui.justgashloot.upgrades": "Upgrades",
          "gui.justgashloot.count": "Stored: %s",
          "gui.justgashloot.more": "+%s item types (hold Shift for details)",
          "config.jade.plugin_justgashloot.bulk_items": "Loot Generator inventory",
          "item.justgashloot.upgrade_base": "Upgrade Base",
          "item.justgashloot.loot_tablet": "Loot Tablet",
          "item.justgashloot.player_upgrade": "Player Upgrade",
          "tooltip.justgashloot.upgrade_pending": "Initial structure: upgrade effects are not yet enabled.",
          "message.justgashloot.large_drop": "This machine will drop more than 300 stacks. Sneak (Shift) to confirm. Stored fuel and FE will be lost."}
    pt = {"itemGroup.justgashloot": "Just Gash Loot",
          "block.justgashloot.loot_generator": "Gerador de Loot",
          "gui.justgashloot.upgrades": "Upgrades",
          "gui.justgashloot.count": "Armazenado: %s",
          "gui.justgashloot.more": "+%s tipos de itens (segure Shift para detalhes)",
          "config.jade.plugin_justgashloot.bulk_items": "Inventário do Gerador de Loot",
          "item.justgashloot.upgrade_base": "Base de Upgrade",
          "item.justgashloot.loot_tablet": "Tablet de Loot",
          "item.justgashloot.player_upgrade": "Upgrade de Jogador",
          "tooltip.justgashloot.upgrade_pending": "Estrutura inicial: os efeitos dos upgrades ainda não estão ativos.",
          "message.justgashloot.large_drop": "Esta máquina derrubará mais de 300 pilhas. Agache (Shift) para confirmar. Combustível líquido e FE serão perdidos."}
    for category, english, portuguese in (("energy", "Energy", "Energia"), ("speed", "Speed", "Velocidade"),
                                          ("quantity", "Quantity", "Quantidade"), ("quality", "Quality", "Qualidade")):
        for tier in range(1, 6):
            key = f"item.justgashloot.{category}_upgrade_{tier}"
            en[key] = f"{english} Upgrade {tier}"
            pt[key] = f"Upgrade de {portuguese} {tier}"
    en.pop("tooltip.justgashloot.upgrade_pending", None)
    pt.pop("tooltip.justgashloot.upgrade_pending", None)
    translations = {
        "tooltip.justgashloot.active": ("Active loot table: %s", "Loot table ativa: %s"),
        "tooltip.justgashloot.none": ("None", "Nenhuma"),
        "gui.justgashloot.library": ("Loot Tablet — personal collection", "Loot Tablet — coleção pessoal"),
        "gui.justgashloot.search": ("Search loot table ID", "Buscar ID de loot table"),
        "gui.justgashloot.empty": ("No saved loot tables match this search.", "Nenhuma loot table salva corresponde à busca."),
        "gui.justgashloot.owner": ("Player context: %s", "Contexto de jogador: %s"),
        "message.justgashloot.no_table": ("This target has no real loot table to capture. Fixed Lootr contents cannot be copied.", "Este alvo não possui uma loot table real para capturar. Conteúdos fixos do Lootr não podem ser copiados."),
        "message.justgashloot.no_active": ("Select a saved, available loot table with Shift + right click first.", "Selecione uma loot table salva e disponível com Shift + botão direito primeiro."),
        "message.justgashloot.captured": ("Saved and selected: %s", "Salva e selecionada: %s"),
        "message.justgashloot.configured": ("Machine configured: %s", "Máquina configurada: %s"),
        "message.justgashloot.unbound_player": ("Reinstall the Player Upgrade to associate it with its installer.", "Reinstale o Player Upgrade para associá-lo ao jogador que o instalar."),
    }
    translations.update({
        "block.justgashloot.trial_simulator": ("Trial Simulator", "Simulador de Trial"),
        "gui.justgashloot.keys": ("Keys", "Chaves"),
        "gui.justgashloot.key_help": ("Consumes one matching key per cycle. Quantity adds rolls.", "Consome uma chave correspondente por ciclo. Quantity adiciona sorteios."),
        "message.justgashloot.capture_progress": ("Learning %s: %s / %s distinct sources", "Aprendendo %s: %s / %s fontes distintas"),
        "message.justgashloot.duplicate_source": ("Already recorded this source for %s: %s / %s", "Esta fonte de %s já foi registrada: %s / %s"),
        "message.justgashloot.needs_simulator": ("Vault loot tables require a Trial Simulator and matching keys.", "Loot tables de vault precisam de um Trial Simulator e das chaves correspondentes."),
        "gui.justgashloot.void.title": ("Void Filter", "Filtro Void"),
        "gui.justgashloot.void.input": ("Search item or #tag", "Buscar item ou #tag"),
        "gui.justgashloot.void.add": ("Add", "Adicionar"),
        "gui.justgashloot.void.remove": ("Click to remove", "Clique para remover"),
        "item.justgashloot.loot_core": ("Loot Core", "Núcleo de Loot"),
        "gui.justgashloot.jei.catalog": ("Loot Generator outputs", "Saídas do Gerador de Loot"),
        "gui.justgashloot.jei.outputs": ("Possible items", "Itens possíveis"),
        "gui.justgashloot.void.whitelist": ("Whitelist", "Permitir"),
        "gui.justgashloot.void.blacklist": ("Blacklist", "Bloquear"),
        "gui.justgashloot.void.allow_help": ("IDs, #tags or @enchantment=level.", "IDs, #tags ou @encantamento=nível."),
        "gui.justgashloot.void.help": ("IDs or #tags. Tab completes.", "IDs ou #tags. Tab completa."),
        "gui.justgashloot.void.inventory": ("Inventory (Shift-click adds)", "Inventário (Shift+clique)"),
        "gui.justgashloot.power.help": ("ON: running / OFF: paused. Click to toggle.", "ON: gerando / OFF: pausado. Clique para alternar."),
        "key.categories.justgashloot": ("Just Gash Loot", "Just Gash Loot"),
        "key.category.justgashloot.controls": ("Just Gash Loot", "Just Gash Loot"),
        "key.justgashloot.delete_output": ("Delete hovered loot", "Excluir loot sob o mouse"),
        "gui.justgashloot.delete_hint": ("%s: permanently delete all items in this slot", "%s: excluir permanentemente todo o estoque deste slot"),
        "gui.justgashloot.void.rules": ("Discard rules: %s / %s", "Regras de descarte: %s / %s"),
        "gui.justgashloot.void.empty": ("No items will be voided.", "Nenhum item sera descartado."),
        "gui.justgashloot.void.unknown": ("Unknown item or tag.", "Item ou tag desconhecido."),
        "gui.justgashloot.void.limit": ("Maximum of 64 rules.", "Limite de 64 regras."),
    })
    for key, (english, portuguese) in translations.items():
        en[key] = english
        pt[key] = portuguese
    write_json(assets / "lang/en_us.json", en)
    write_json(assets / "lang/pt_br.json", pt)
    for module in MODULES:
        generate_recipes(module)
        resource = ROOT / module / "src/main/resources"
        modern = module == "neoforge-26.1.2"
        write_json(resource / "data/justgashloot" / ("loot_tables" if module.startswith("forge-") else "loot_table") / "blocks/loot_generator.json", {
            "type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "justgashloot:loot_generator"}]}]})
        write_json(resource / "data/justgashloot/loot_table/blocks/trial_simulator.json", {
            "type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "justgashloot:trial_simulator"}]}]})
        write_json(resource / "data/justgashloot/tags/item/trial_keys.json", {
            "replace": False, "values": ["minecraft:trial_key", "minecraft:ominous_trial_key"]})
        if not modern:
            # The block can be collected with any pickaxe and also by hand in this initial version.
            write_json(resource / "data/minecraft/tags" / ("blocks" if module.startswith("forge-") else "block") / "mineable/pickaxe.json", {
                "replace": False, "values": ["justgashloot:loot_generator", "justgashloot:trial_simulator"]})


if __name__ == "__main__":
    main()
