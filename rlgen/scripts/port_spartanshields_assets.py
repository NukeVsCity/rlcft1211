#!/usr/bin/env python3
"""Spartan Shields 1.5.5 assets/data for the 1.21 port (spartanshields mod in the rlgen jar).

usage: port_spartanshields_assets.py <decompiled SpartanShields-1.12.2-1.5.5 dir> <rlgen/src/main/resources>

Textures, item models (1.12 JSON; tower shields are builtin/entity drawn by the tower shield renderer), en_us.json (1.12 .lang keys),
recipes of the ported shields (1.12 ore dictionary names = spartanweaponry:oredict/<name> tags), the tower shield banner recipes, the
Spikes enchantment and tags. Run after port_spartan_assets.py.
"""
import json
import os
import re
import shutil
import sys

DEC, RES = sys.argv[1], sys.argv[2]
SRC = os.path.join(DEC, 'assets', 'spartanshields')
A = os.path.join(RES, 'assets', 'spartanshields')
D = os.path.join(RES, 'data', 'spartanshields')
MC = os.path.join(RES, 'data', 'minecraft')
SW = os.path.join(RES, 'data', 'spartanweaponry')

MATS = ['wood', 'stone', 'iron', 'gold', 'diamond', 'obsidian']
MODDED = ['bronze', 'steel', 'copper', 'tin', 'silver', 'invar', 'platinum', 'electrum', 'nickel', 'lead', 'constantan']
ITEMS = ['shield_basic_' + m for m in MATS] + ['shield_tower_' + m for m in MATS] + [p + m for m in MODDED for p in ('shield_basic_', 'shield_tower_')]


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


for sub in ('textures',):
   if os.path.exists(os.path.join(A, sub)):
      shutil.rmtree(os.path.join(A, sub))
   os.makedirs(os.path.join(A, sub, 'items'))
   shutil.copytree(os.path.join(SRC, 'textures', 'entity'), os.path.join(A, 'textures', 'entity'))
   for fn in os.listdir(os.path.join(SRC, 'textures', 'items')):
      p = os.path.join(SRC, 'textures', 'items', fn)
      if os.path.isfile(p):
         shutil.copyfile(p, os.path.join(A, 'textures', 'items', fn))
if os.path.exists(os.path.join(A, 'models')):
   shutil.rmtree(os.path.join(A, 'models'))
for fn in os.listdir(os.path.join(SRC, 'models', 'item')):
   base = fn[:-5].replace('_blocking', '')
   if base not in ITEMS and base not in ('shield_basic_base', 'shield_tower_wood'):
      continue
   m = json.load(open(os.path.join(SRC, 'models', 'item', fn)))
   w(os.path.join(A, 'models', 'item', fn), m)

lang = {}
for line in open(os.path.join(SRC, 'lang', 'en_us.lang'), encoding='utf-8'):
   line = line.rstrip('\n')
   if not line or line.startswith('#') or '=' not in line:
      continue
   k, v = line.split('=', 1)
   lang[k] = v
w(os.path.join(A, 'lang', 'en_us.json'), lang)


def snake(ore):
   return re.sub(r'(?<!^)(?=[A-Z])', '_', ore).lower()


def ingredient(k):
   if k.get('type') == 'forge:ore_dict':
      return {'tag': 'spartanweaponry:oredict/' + snake(k['ore'])}
   return {'item': k['item']}


wtag(os.path.join(SW, 'tags', 'item', 'oredict', 'ingot_constantan.json'), [])
RD = os.path.join(D, 'recipe')
if os.path.exists(RD):
   shutil.rmtree(RD)
n = 0
for fn in sorted(os.listdir(os.path.join(SRC, 'recipes'))):
   if fn.startswith('_'):
      continue
   j = json.load(open(os.path.join(SRC, 'recipes', fn)))
   out = j['result']['item']
   if out.split(':')[1] not in ITEMS:
      continue
   w(os.path.join(RD, fn), {'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'pattern': j['pattern'],
                           'key': {k: ingredient(v) for k, v in j['key'].items()}, 'result': {'id': out}})
   n += 1
for m in MATS + MODDED:
   w(os.path.join(RD, 'shield_banner_' + m + '.json'), {'type': 'spartanshields:shield_banners', 'shield': 'spartanshields:shield_tower_' + m})
print('recipes', n)

ids = ['spartanshields:' + x for x in ITEMS]
wtag(os.path.join(D, 'tags', 'item', 'shields.json'), ids)
for t in ('durability', 'vanishing'):
   wtag(os.path.join(MC, 'tags', 'item', 'enchantable', t + '.json'), ids)
# EnchantmentSpikes: UNCOMMON, 3 levels, min 10 + 20(L-1), max (1 + 10L) + 50
w(os.path.join(D, 'enchantment', 'spikes.json'), {'description': {'translate': 'enchantment.spartanshields:spikes'}, 'supported_items': '#spartanshields:shields',
                                                  'weight': 5, 'max_level': 3, 'min_cost': {'base': 10, 'per_level_above_first': 20},
                                                  'max_cost': {'base': 61, 'per_level_above_first': 10}, 'anvil_cost': 2, 'slots': ['mainhand', 'offhand']})
for t in ('in_enchanting_table', 'non_treasure', 'tradeable', 'on_random_loot'):
   wtag(os.path.join(MC, 'tags', 'enchantment', t + '.json'), ['spartanshields:spikes'])
