#!/usr/bin/env python3
"""spartanfire_rlcraft 1.1.0 assets/data for the 1.21 port (spartanfire mod in the rlgen jar).

usage: port_spartanfire_assets.py <decompiled spartanfire_rlcraft-1.1.0 dir> <rlgen/src/main/resources>

Textures, item models, en_us.json (1.12 .lang keys), the 1.12 recipes (ore names = spartanweaponry:oredict/<name> tags; ingotDragonbone,
ingotJungleChitin, ingotDesertChitin and boneWither as Spartan Fire / Ice and Fire registered them), the fire/ice and venom throwing
weapon recipes, enchantability tags. Run after port_spartan_assets.py.
"""
import json
import os
import re
import shutil
import sys

DEC, RES = sys.argv[1], sys.argv[2]
SRC = os.path.join(DEC, 'assets', 'spartanfire')
A = os.path.join(RES, 'assets', 'spartanfire')
D = os.path.join(RES, 'data', 'spartanfire')
MC = os.path.join(RES, 'data', 'minecraft')
SW = os.path.join(RES, 'data', 'spartanweaponry')
MATS = ['dragonbone', 'fire_dragonbone', 'ice_dragonbone', 'jungle', 'desert', 'jungle_venom', 'desert_venom']
MELEE = ['katana', 'greatsword', 'longsword', 'saber', 'rapier', 'dagger', 'spear', 'pike', 'lance', 'halberd', 'warhammer', 'hammer', 'battleaxe', 'mace',
         'staff', 'glaive']
THROWN = ['throwing_axe', 'throwing_knife', 'javelin', 'boomerang']


def w(path, obj):
   os.makedirs(os.path.dirname(path), exist_ok=True)
   with open(path, 'w') as f:
      json.dump(obj, f, indent=2)
      f.write('\n')


def wtag(path, values):
   obj = {'replace': False, 'values': []}
   if os.path.exists(path):
      obj = json.load(open(path))
   for v in values:
      if v not in obj.setdefault('values', []):
         obj['values'].append(v)
   w(path, obj)


for sub in ('textures', 'models'):
   if os.path.exists(os.path.join(A, sub)):
      shutil.rmtree(os.path.join(A, sub))
   shutil.copytree(os.path.join(SRC, sub), os.path.join(A, sub))
lang = {}
for line in open(os.path.join(SRC, 'lang', 'en_us.lang'), encoding='utf-8'):
   line = line.rstrip('\n')
   if line and not line.startswith('#') and '=' in line:
      k, v = line.split('=', 1)
      lang[k] = v
w(os.path.join(A, 'lang', 'en_us.json'), lang)

for ore, vals in {'ingotDragonbone': ['iceandfire:dragonbone'], 'ingotJungleChitin': ['iceandfire:myrmex_jungle_chitin'],
                  'ingotDesertChitin': ['iceandfire:myrmex_desert_chitin'], 'boneWither': ['iceandfire:witherbone']}.items():
   wtag(os.path.join(SW, 'tags', 'item', 'oredict', re.sub(r'(?<!^)(?=[A-Z])', '_', ore).lower() + '.json'), vals)
META = {0: 'spartanweaponry:handle', 1: 'spartanweaponry:pole', 2: 'spartanweaponry:explosive_charge'}


def ingredient(k):
   if k.get('type') == 'forge:ore_dict':
      return {'tag': 'spartanweaponry:oredict/' + re.sub(r'(?<!^)(?=[A-Z])', '_', k['ore']).lower()}
   if k['item'] == 'spartanweaponry:material':
      return {'item': META[k.get('data', 0)]}
   return {'item': k['item']}


RD = os.path.join(D, 'recipe')
if os.path.exists(RD):
   shutil.rmtree(RD)
n = 0
for fn in sorted(os.listdir(os.path.join(SRC, 'recipes'))):
   if not fn.endswith('.json'):
      continue
   j = json.load(open(os.path.join(SRC, 'recipes', fn)))
   out = {'id': j['result']['item']}
   if j['result'].get('count', 1) != 1:
      out['count'] = j['result']['count']
   if j['type'] == 'minecraft:crafting_shaped':
      r = {'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'pattern': j['pattern'], 'key': {k: ingredient(v) for k, v in j['key'].items()}, 'result': out}
   else:
      r = {'type': 'minecraft:crafting_shapeless', 'category': 'equipment', 'ingredients': [ingredient(x) for x in j['ingredients']], 'result': out}
   w(os.path.join(RD, fn), r)
   n += 1
# ForgeConfigHandler: both throwing weapon recipe sets on in RLCraft
w(os.path.join(RD, 'fireice_throwing.json'), {'type': 'spartanfire:fireice_throwing'})
w(os.path.join(RD, 'venom_throwing.json'), {'type': 'spartanfire:venom_throwing'})
print('recipes', n)

melee = ['spartanfire:%s_%s' % (t, m) for t in MELEE for m in MATS]
thrown = ['spartanfire:%s_%s' % (t, m) for t in THROWN for m in MATS]
bows = ['spartanfire:longbow_' + m for m in MATS]
crossbows = ['spartanfire:crossbow_' + m for m in MATS]
for t in ('sword', 'sharp_weapon', 'weapon', 'fire_aspect'):
   wtag(os.path.join(MC, 'tags', 'item', 'enchantable', t + '.json'), melee)
wtag(os.path.join(MC, 'tags', 'item', 'swords.json'), melee)
wtag(os.path.join(MC, 'tags', 'item', 'enchantable', 'bow.json'), bows)
for t in ('durability', 'vanishing'):
   wtag(os.path.join(MC, 'tags', 'item', 'enchantable', t + '.json'), melee + thrown + bows + crossbows)
wtag(os.path.join(SW, 'tags', 'item', 'throwing_weapons.json'), thrown)
wtag(os.path.join(SW, 'tags', 'item', 'crossbows.json'), crossbows)
