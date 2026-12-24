#!/usr/bin/env python3
"""Spartan Weaponry 1.5.3 assets/data for the 1.21 port (spartanweaponry mod in the rlgen jar).

usage: port_spartan_assets.py <decompiled SpartanWeaponry-1.12.2-1.5.3 dir> <rlgen/src/main/resources>

Textures, item models (1.12 JSON as is), sounds, en_us.json (the 1.12 .lang keys as they are; tooltips are formatted in code like
1.12 I18n), recipes (1.12 JSON recipes, 1.12 ore dictionary names = spartanweaponry:oredict/<name> item tags holding what RLCraft had
under that name), RLCraft's Shiv.zs changes (arrow_wood: 4 from planks + stick + paper; weapon smelting back to ingots/nuggets/diamonds
where the output item exists), the code recipes (tipped projectiles, quiver upgrades), enchantments, damage types, item tags and the
village blacksmith loot injection.
"""
import json
import os
import re
import shutil
import sys

DEC, RES = sys.argv[1], sys.argv[2]
SRC = os.path.join(DEC, 'assets', 'spartanweaponry')
A = os.path.join(RES, 'assets', 'spartanweaponry')
D = os.path.join(RES, 'data', 'spartanweaponry')
MC = os.path.join(RES, 'data', 'minecraft')

MATS = ['wood', 'stone', 'iron', 'gold', 'diamond']
MODDED = ['copper', 'tin', 'bronze', 'steel', 'silver', 'invar', 'platinum', 'electrum', 'nickel', 'lead']
MELEE = ['dagger', 'longsword', 'katana', 'saber', 'rapier', 'greatsword', 'hammer', 'warhammer', 'spear', 'halberd', 'pike', 'lance', 'battleaxe',
         'mace', 'glaive', 'staff']
THROWN = ['throwing_knife', 'throwing_axe', 'javelin', 'boomerang']


def w(path, obj):
   os.makedirs(os.path.dirname(path), exist_ok=True)
   with open(path, 'w') as f:
      json.dump(obj, f, indent=2)
      f.write('\n')


def wtag(path, values):
   """tags only gain entries: shared minecraft: tags of the other ported mods are kept"""
   obj = {'replace': False, 'values': []}
   if os.path.exists(path):
      obj = json.load(open(path))
   for v in values:
      if v not in obj.setdefault('values', []):
         obj['values'].append(v)
   w(path, obj)


def name(t, m):
   return 'staff' if t == 'staff' and m == 'wood' else t + '_' + m


melee_items = [name(t, m) for t in MELEE for m in MATS + MODDED] + ['caestus', 'caestus_studded', 'club_wood', 'club_studded']
thrown_items = [name(t, m) for t in THROWN for m in MATS + MODDED]
longbows = ['longbow_' + m for m in ['wood', 'leather', 'iron', 'diamond'] + MODDED]
crossbows = ['crossbow_' + m for m in ['wood', 'leather', 'iron', 'diamond'] + MODDED]
sw = lambda l: ['spartanweaponry:' + x for x in l]

# ---- textures, sounds, models ----
for sub in ('textures', 'sounds'):
   if os.path.exists(os.path.join(A, sub)):
      shutil.rmtree(os.path.join(A, sub))
   shutil.copytree(os.path.join(SRC, sub), os.path.join(A, sub))
shutil.copyfile(os.path.join(SRC, 'sounds.json'), os.path.join(A, 'sounds.json'))
if os.path.exists(os.path.join(A, 'models')):
   shutil.rmtree(os.path.join(A, 'models'))
os.makedirs(os.path.join(A, 'models', 'item'))
for fn in os.listdir(os.path.join(SRC, 'models', 'item')):
   m = json.load(open(os.path.join(SRC, 'models', 'item', fn)))
   m.pop('__comment', None)
   for e in m.get('elements', []):
      e.pop('name', None)
   w(os.path.join(A, 'models', 'item', fn), m)

# ---- lang: 1.12 keys verbatim, plus 1.21 entity keys ----
lang = {}
for line in open(os.path.join(SRC, 'lang', 'en_us.lang'), encoding='utf-8'):
   line = line.rstrip('\n')
   if not line or line.startswith('#') or '=' not in line:
      continue
   k, v = line.split('=', 1)
   lang[k] = v
for k, v in list(lang.items()):
   mm = re.match(r'entity\.spartanweaponry:(\w+)\.name$', k)
   if mm:
      lang['entity.spartanweaponry.' + mm.group(1)] = v
lang['entity.spartanweaponry.bolt_specral'] = lang.get('entity.spartanweaponry:bolt_spectral.name', 'Spectral Bolt')
lang['key.spartanweaponry:category.title'] = lang.get('key.spartanweaponry:category.title', 'Spartan Weaponry')
lang['container.spartanweaponry.quiver'] = 'Quiver'
w(os.path.join(A, 'lang', 'en_us.json'), lang)


# ---- 1.12 ore dictionary as item tags (what RLCraft 2.9.3 had registered) ----
def snake(ore):
   return re.sub(r'(?<!^)(?=[A-Z])', '_', ore.split(':')[-1]).lower()


OREDICT = {
   'plankWood': ['#minecraft:planks'],
   'logWood': ['#minecraft:logs'],
   'stickWood': ['minecraft:stick'],
   'cobblestone': ['minecraft:cobblestone'],
   'leather': ['minecraft:leather'],
   'string': ['minecraft:string'],
   'feather': ['minecraft:feather'],
   'gunpowder': ['minecraft:gunpowder'],
   'dustGlowstone': ['minecraft:glowstone_dust'],
   'nuggetIron': ['minecraft:iron_nugget'],
   'ingotIron': ['minecraft:iron_ingot'],
   'ingotGold': ['minecraft:gold_ingot'],
   'gemDiamond': ['minecraft:diamond'],
   'ingotSilver': ['iceandfire:silver_ingot'],
   # Varied Commodities ingot_steel / ingot_bronze in RLCraft (not ported yet: a future port adds them to these tags)
   'ingotSteel': [], 'ingotBronze': [],
   # no mod in RLCraft registered these (1.12: registered but uncraftable)
   'ingotCopper': [], 'ingotTin': [], 'ingotInvar': [], 'ingotPlatinum': [], 'ingotElectrum': [], 'ingotNickel': [], 'ingotLead': [],
   'spartanweaponry:arrows': ['minecraft:arrow', 'spartanweaponry:arrow_wood', 'spartanweaponry:arrow_iron', 'spartanweaponry:arrow_diamond'],
   'spartanweaponry:bolts': ['spartanweaponry:bolt', 'spartanweaponry:bolt_spectral', 'spartanweaponry:bolt_diamond'],
}
for ore, vals in OREDICT.items():
   wtag(os.path.join(D, 'tags', 'item', 'oredict', snake(ore) + '.json'), vals)


def oretag(ore):
   if ore not in OREDICT:
      raise SystemExit('ore dictionary name without tag: ' + ore)
   return '#spartanweaponry:oredict/' + snake(ore)


# ---- recipes ----
MATERIAL_META = {0: 'spartanweaponry:handle', 1: 'spartanweaponry:pole', 2: 'spartanweaponry:explosive_charge'}


def ingredient(k):
   if isinstance(k, list):
      return [ingredient(x)[0] if isinstance(ingredient(x), list) else ingredient(x) for x in k]
   if k.get('type') == 'forge:ore_dict':
      return {'tag': oretag(k['ore'])[1:]}
   item = k['item']
   if item == 'spartanweaponry:material':
      return {'item': MATERIAL_META[k.get('data', 0)]}
   if item == 'minecraft:wool':
      return {'tag': 'minecraft:wool'}
   return {'item': item}


def result(r):
   item = r['item']
   if item == 'spartanweaponry:material':
      item = MATERIAL_META[r.get('data', 0)]
   o = {'id': item}
   if r.get('count', 1) != 1:
      o['count'] = r['count']
   return o


RD = os.path.join(D, 'recipe')
if os.path.exists(RD):
   shutil.rmtree(RD)
n = 0
for root, _, files in os.walk(os.path.join(SRC, 'recipes')):
   for fn in files:
      if fn.startswith('_'):
         continue
      j = json.load(open(os.path.join(root, fn)))
      out = result(j['result'])
      if out['id'].startswith('spartanweaponry:parrying_dagger'):
         continue  # parrying daggers are switched off in RLCraft
      if out['id'] in ('spartanweaponry:longbow_gold', 'spartanweaponry:crossbow_gold'):
         continue  # item_exists condition: there are no golden bows
      if fn == 'arrow_wood.json':
         continue  # Shiv.zs: recipes.remove(<spartanweaponry:arrow_wood>)
      if j['type'] == 'minecraft:crafting_shaped':
         r = {'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'pattern': j['pattern'],
              'key': {k: ingredient(v) for k, v in j['key'].items()}, 'result': out}
      else:
         r = {'type': 'minecraft:crafting_shapeless', 'category': 'equipment', 'ingredients': [ingredient(x) for x in j['ingredients']], 'result': out}
      w(os.path.join(RD, fn), r)
      n += 1
# Shiv.zs lolarecipe75: 4 wooden arrows from plank / stick / paper
w(os.path.join(RD, 'arrow_wood.json'), {'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'pattern': ['p', 's', 'a'],
                                       'key': {'p': {'tag': 'spartanweaponry:oredict/plank_wood'}, 's': {'item': 'minecraft:stick'},
                                               'a': {'item': 'minecraft:paper'}}, 'result': {'id': 'spartanweaponry:arrow_wood', 'count': 4}})
# RecipeRegistry: tipped projectiles and quiver upgrades
for out, inp in [('bolt_tipped', 'bolt'), ('arrow_wood_tipped', 'arrow_wood'), ('arrow_iron_tipped', 'arrow_iron'), ('arrow_diamond_tipped', 'arrow_diamond'),
                 ('bolt_diamond_tipped', 'bolt_diamond')]:
   w(os.path.join(RD, out + '.json'), {'type': 'spartanweaponry:tipped_projectile', 'input': 'spartanweaponry:' + inp, 'output': 'spartanweaponry:' + out})
for out, quiver, mat in [('quiver_arrow_moderate', 'quiver_arrow', 'ingot_gold'), ('quiver_arrow_heavy', 'quiver_arrow_moderate', 'gem_diamond'),
                         ('quiver_bolt_moderate', 'quiver_bolt', 'ingot_gold'), ('quiver_bolt_heavy', 'quiver_bolt_moderate', 'gem_diamond')]:
   w(os.path.join(RD, 'upgrade_' + out + '.json'), {'type': 'spartanweaponry:quiver_upgrade', 'category': 'equipment', 'pattern': ['lql', 'mmm'],
                                                    'key': {'l': {'tag': 'spartanweaponry:oredict/leather'}, 'q': {'item': 'spartanweaponry:' + quiver},
                                                            'm': {'tag': 'spartanweaponry:oredict/' + mat}},
                                                    'result': {'id': 'spartanweaponry:' + out}})

# Shiv.zs furnace.addRecipe(output, <spartanweaponry:weapon:*>, 99999): only outputs that exist in this pack (minecraft:, iceandfire:).
# 1.12 SlotFurnaceOutput gave exactly 1 xp per item for any value >= 1, so the 1.21 recipe gets 1.0
SHIV = os.path.join(DEC, '..', '..', 'pack', 'x', 'overrides', 'scripts', 'Shiv.zs')
smelt = 0
if os.path.exists(SHIV):
   for line in open(SHIV, encoding='utf-8', errors='replace'):
      mm = re.match(r'\s*furnace\.addRecipe\(<([\w:]+)>\s*\*\s*(\d+),\s*<spartanweaponry:([\w]+):\*>,\s*([\d.]+)\);', line)
      if not mm:
         continue
      outid, count, inp, xp = mm.group(1), int(mm.group(2)), mm.group(3), float(mm.group(4))
      if not (outid.startswith('minecraft:') or outid.startswith('iceandfire:')):
         continue
      w(os.path.join(RD, 'smelting', inp + '.json'), {'type': 'minecraft:smelting', 'category': 'misc', 'ingredient': {'item': 'spartanweaponry:' + inp},
                                                      'result': {'id': outid, 'count': count}, 'experience': min(xp, 1.0), 'cookingtime': 200})
      smelt += 1
print('recipes', n, 'smelting', smelt)

# ---- item tags ----
T = os.path.join(D, 'tags', 'item')
TM = os.path.join(MC, 'tags', 'item')
wtag(os.path.join(T, 'throwing_weapons.json'), sw(thrown_items))
wtag(os.path.join(T, 'crossbows.json'), sw(crossbows))
wtag(os.path.join(T, 'quivers.json'), sw(['quiver_arrow', 'quiver_arrow_moderate', 'quiver_arrow_heavy', 'quiver_bolt', 'quiver_bolt_moderate', 'quiver_bolt_heavy']))
arrows = sw(['arrow_wood', 'arrow_iron', 'arrow_diamond', 'arrow_explosive', 'arrow_wood_tipped', 'arrow_iron_tipped', 'arrow_diamond_tipped'])
wtag(os.path.join(TM, 'arrows.json'), arrows)
# 1.12 EnumEnchantmentType.WEAPON (ItemSword): sharpness, smite, bane, knockback, fire aspect, looting, sweeping
for t in ('sword', 'sharp_weapon', 'weapon', 'fire_aspect'):
   wtag(os.path.join(TM, 'enchantable', t + '.json'), sw(melee_items))
wtag(os.path.join(TM, 'enchantable', 'bow.json'), sw(longbows))
dur = sw(melee_items + thrown_items + longbows + crossbows)
wtag(os.path.join(TM, 'enchantable', 'durability.json'), dur)
wtag(os.path.join(TM, 'enchantable', 'vanishing.json'), dur)
wtag(os.path.join(TM, 'swords.json'), sw(melee_items))

# ---- enchantments (EnchantmentRegistrySW; 1.12 rarity: COMMON 10, UNCOMMON 5, RARE 2, VERY_RARE 1; anvil cost 1/2/4/8) ----
RAR = {'COMMON': (10, 1), 'UNCOMMON': (5, 2), 'RARE': (2, 4), 'VERY_RARE': (1, 8)}


def ench(nm, rarity, maxl, mincost, maxcost, items, exclusive=None):
   weight, anvil = RAR[rarity]
   e = {'description': {'translate': 'enchantment.spartanweaponry:' + nm}, 'supported_items': items, 'weight': weight, 'max_level': maxl,
        'min_cost': {'base': mincost[0], 'per_level_above_first': mincost[1]}, 'max_cost': {'base': maxcost[0], 'per_level_above_first': maxcost[1]},
        'anvil_cost': anvil, 'slots': ['mainhand', 'offhand']}
   if exclusive:
      e['exclusive_set'] = exclusive
   w(os.path.join(D, 'enchantment', nm + '.json'), e)


TW = '#spartanweaponry:throwing_weapons'
CB = '#spartanweaponry:crossbows'
# min/max enchantability = base + per_level * (level - 1), from the 1.12 getMin/MaxEnchantability
ench('propulsion', 'UNCOMMON', 3, (10, 10), (41, 10), TW)          # 10L, (1 + 10L) + 30
ench('razors_edge', 'COMMON', 5, (1, 10), (16, 10), TW)            # 1 + 10(L-1), +15
ench('incendiary', 'RARE', 1, (20, 0), (50, 0), TW, 'spartanweaponry:hydrodynamic')
ench('lucky_throw', 'RARE', 3, (15, 9), (61, 10), TW)              # EnchantmentLootBonus: 15 + 9(L-1), (1 + 10L) + 50
ench('hydrodynamic', 'VERY_RARE', 1, (20, 0), (50, 0), TW, 'spartanweaponry:incendiary')
ench('supercharge', 'RARE', 2, (15, 15), (25, 15), TW)             # 15L, +10
ench('expanse', 'RARE', 2, (20, 10), (25, 10), TW)                 # 10 + 10L, +5
ench('return', 'VERY_RARE', 3, (12, 7), (50, 0), TW)               # 5 + 7L, 50
ench('rapid_load', 'UNCOMMON', 3, (12, 20), (50, 0), CB)           # 12 + 20(L-1), 50
ench('spreadshot', 'RARE', 1, (20, 0), (50, 0), CB)
ench('sharpshooter', 'RARE', 3, (15, 10), (50, 0), CB)             # 15 + 10(L-1), 50
wtag(os.path.join(MC, 'tags', 'enchantment', 'in_enchanting_table.json'), [
   'spartanweaponry:' + x for x in ['propulsion', 'razors_edge', 'incendiary', 'lucky_throw', 'hydrodynamic', 'supercharge', 'expanse', 'return', 'rapid_load',
                                    'spreadshot', 'sharpshooter']])
for t in ('non_treasure', 'tradeable', 'on_random_loot'):
   wtag(os.path.join(MC, 'tags', 'enchantment', t + '.json'), [
      'spartanweaponry:' + x for x in ['propulsion', 'razors_edge', 'incendiary', 'lucky_throw', 'hydrodynamic', 'supercharge', 'expanse', 'return',
                                       'rapid_load', 'spreadshot', 'sharpshooter']])

# ---- damage types (DamageSourcesSW: thrown weapons are "player"/"mob" indirect projectile damage) ----
w(os.path.join(D, 'damage_type', 'thrown_player.json'), {'message_id': 'player', 'scaling': 'when_caused_by_living_non_player', 'exhaustion': 0.1})
w(os.path.join(D, 'damage_type', 'thrown_mob.json'), {'message_id': 'mob', 'scaling': 'when_caused_by_living_non_player', 'exhaustion': 0.1})
wtag(os.path.join(MC, 'tags', 'damage_type', 'is_projectile.json'), ['spartanweaponry:thrown_player', 'spartanweaponry:thrown_mob'])

# ---- loot: inject/village_blacksmith (1.12 loot table -> 1.21) ----
lt = json.load(open(os.path.join(SRC, 'loot_tables', 'inject', 'village_blacksmith.json')))
pools = []
for p in lt['pools']:
   r = p['rolls']
   rolls = {'type': 'minecraft:uniform', 'min': r['min'], 'max': r['max']} if isinstance(r, dict) else r
   entries = []
   for e in p['entries']:
      ne = {'type': 'minecraft:item', 'name': e['name']}
      if 'weight' in e:
         ne['weight'] = e['weight']
      if 'functions' in e:
         ne['functions'] = e['functions']
      entries.append(ne)
   pools.append({'rolls': rolls, 'entries': entries})
w(os.path.join(D, 'loot_table', 'inject', 'village_blacksmith.json'), {'type': 'minecraft:chest', 'pools': pools})
