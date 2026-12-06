"""Generuje dane moda Mekanism: Rocketry: receptury Ad Astra na komponentach Mekanism, wylaczenie starych receptur Ad Astra,
tagi paliwa, przerob rud desh/ostrum/calorite w Mekanism (x2/x3/x4), modele i tekstury przedmiotow przerobu."""
import os
PROJECT = os.path.dirname(os.path.dirname(os.path.abspath(__file__))) + '/'
MEKJAR = os.environ.get('MEKJAR', 'mekjar') + '/'  # unpacked Mekanism jar

import json, os, glob
from PIL import Image

ROOT = os.path.join(PROJECT, 'src/main/resources/')
D = ROOT + 'data/'
A = ROOT + 'assets/mekanism_rocketry/'
MOD = 'mekanism_rocketry'
MEKITEM = os.path.join(MEKJAR, 'assets/mekanism/textures/item/')


def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(obj, open(path, 'w'), indent=2)


def ing(x):
    return {'tag': x[1:]} if x.startswith('#') else {'item': x}


STEEL = 'mekanism:ingot_steel'; CASING = 'mekanism:steel_casing'
C1, C2, C3, C4 = ('mekanism:%s_control_circuit' % t for t in ('basic', 'advanced', 'elite', 'ultimate'))
A1, A2, A3 = 'mekanism:alloy_infused', 'mekanism:alloy_reinforced', 'mekanism:alloy_atomic'
HDPE = 'mekanism:hdpe_sheet'
DESH, OSTRUM, CALORITE = 'ad_astra:desh_ingot', 'ad_astra:ostrum_ingot', 'ad_astra:calorite_ingot'

SHAPED = {}


def shaped(out, pattern, keys):
    SHAPED[out] = (pattern, keys)


shaped('ad_astra:nasa_workbench', ['ACA', 'TST', 'ABA'], {'A': A1, 'C': C4, 'T': 'minecraft:crafting_table', 'S': CASING, 'B': '#forge:storage_blocks/steel'})
shaped('ad_astra:compressor', ['ACA', 'PSP', 'ACA'], {'A': STEEL, 'C': C1, 'P': 'minecraft:piston', 'S': CASING})
shaped('ad_astra:oxygen_loader', ['AFA', 'GSG', 'ACA'], {'A': A1, 'F': 'ad_astra:fan', 'G': 'ad_astra:gas_tank', 'S': CASING, 'C': 'mekanism:electrolytic_core'})
shaped('ad_astra:oxygen_distributor', ['FGF', 'CLC', 'DOD'], {'F': 'ad_astra:fan', 'G': 'ad_astra:large_gas_tank', 'C': C2, 'L': 'ad_astra:oxygen_loader', 'D': DESH, 'O': 'ad_astra:oxygen_gear'})
shaped('ad_astra:water_pump', ['DCD', 'DPD', 'DDD'], {'D': DESH, 'C': C2, 'P': 'mekanism:electric_pump'})
shaped('ad_astra:gravity_normalizer', ['ECE', 'ASA', 'DDD'], {'E': 'ad_astra:etrionic_capacitor', 'C': C3, 'A': A2, 'S': CASING, 'D': DESH})
shaped('ad_astra:energizer', ['ECE', 'BIB', 'ECE'], {'E': 'ad_astra:etrionic_capacitor', 'C': C3, 'B': '#ad_astra:ostrum_blocks', 'I': 'mekanism:basic_induction_cell'})
shaped('ad_astra:oxygen_sensor', ['OFO', 'OCO', 'OOO'], {'O': OSTRUM, 'F': 'ad_astra:fan', 'C': C2})
shaped('ad_astra:etrionic_capacitor', ['ACA', '#E#', 'ACA'], {'A': A1, 'C': C2, '#': STEEL, 'E': 'mekanism:energy_tablet'})
shaped('ad_astra:ti_69', ['GGG', '#C#', '###'], {'G': 'minecraft:glass_pane', '#': STEEL, 'C': C1})
shaped('ad_astra:fan', ['# #', ' A ', '# #'], {'#': STEEL, 'A': A1})
shaped('ad_astra:oxygen_gear', [' | ', '#C#', '#|#'], {'#': STEEL, '|': STEEL, 'C': C1})
shaped('ad_astra:rocket_nose_cone', [' | ', '#C#', '###'], {'#': STEEL, '|': 'minecraft:lightning_rod', 'C': C2})
for out, metal, circ, prev, alloy in (('ad_astra:steel_engine', STEEL, C4, 'ad_astra:engine_frame', '#mekanism:alloys/atomic'),
                                      ('ad_astra:desh_engine', DESH, '#forge:circuits/absolute', 'ad_astra:steel_engine', '#mekanism_extras:alloys/radiance'),
                                      ('ad_astra:ostrum_engine', OSTRUM, '#forge:circuits/supreme', 'ad_astra:desh_engine', '#mekanism_extras:alloys/thermonuclear'),
                                      ('ad_astra:calorite_engine', CALORITE, '#forge:circuits/cosmic', 'ad_astra:ostrum_engine', '#mekanism_extras:alloys/shining')):
    shaped(out, ['#C#', '#E#', 'AFA'], {'#': metal, 'C': circ, 'E': prev, 'A': alloy, 'F': 'ad_astra:fan'})
for out, metal, prev, tank in (('ad_astra:steel_tank', STEEL, 'ad_astra:gas_tank', 'mekmm:ultimate_max_chemical_tank'),
                               ('ad_astra:desh_tank', DESH, 'ad_astra:steel_tank', 'mekanism_rocketry:absolute_max_chemical_tank'),
                               ('ad_astra:ostrum_tank', OSTRUM, 'ad_astra:desh_tank', 'mekanism_rocketry:supreme_max_chemical_tank'),
                               ('ad_astra:calorite_tank', CALORITE, 'ad_astra:ostrum_tank', 'mekanism_rocketry:cosmic_max_chemical_tank')):
    shaped(out, ['#P#', '#T#', '###'], {'#': metal, 'P': prev, 'T': tank})
shaped('ad_astra:space_helmet', ['HCH', 'HPH'], {'H': HDPE, 'C': C1, 'P': 'minecraft:glass_pane'})
shaped('ad_astra:space_suit', ['H H', 'TOT', 'H#H'], {'H': HDPE, 'T': 'ad_astra:gas_tank', 'O': 'ad_astra:oxygen_gear', '#': STEEL})
shaped('ad_astra:space_pants', ['HHH', 'H H', '# #'], {'H': HDPE, '#': STEEL})
shaped('ad_astra:space_boots', ['H H', '# #'], {'H': HDPE, '#': STEEL})
shaped('ad_astra:jet_suit', ['#J#', 'TNT', 'CEC'], {'#': CALORITE, 'J': 'mekanism:jetpack', 'T': 'ad_astra:calorite_tank', 'N': 'ad_astra:netherite_space_suit', 'C': 'ad_astra:etrionic_capacitor', 'E': 'ad_astra:calorite_engine'})
shaped('ad_astra:launch_pad', ['SAS', 'ACA', 'SAS'], {'S': STEEL, 'A': A1, 'C': CASING})

for f in glob.glob(D + MOD + '/recipes/ad_astra/*.json') + glob.glob(D + 'ad_astra/recipes/**/*.json', recursive=True):
    os.remove(f)
DISABLED = {'conditions': [{'type': 'forge:false'}], 'type': 'minecraft:crafting_shaped'}
for out, (pattern, keys) in SHAPED.items():
    name = out.split(':')[1]
    w(D + MOD + '/recipes/ad_astra/%s.json' % name, {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': pattern,
                                                    'key': {k: ing(v) for k, v in keys.items()}, 'result': {'item': out}})
    w(D + 'ad_astra/recipes/%s.json' % name, DISABLED)  # oryginalna receptura Ad Astra wylaczona
# paliwo tylko z ropy: wylaczone Fuel Refinery, Cryo Freezer i ich receptury
for name in ('fuel_refinery', 'cryo_freezer', 'refining/fuel_from_refining_oil', 'cryo_freezing/cryo_fuel_from_cryo_freezing_blue_ice',
             'cryo_freezing/cryo_fuel_from_cryo_freezing_ice', 'cryo_freezing/cryo_fuel_from_cryo_freezing_ice_shard', 'cryo_freezing/cryo_fuel_from_cryo_freezing_packed_ice'):
    w(D + 'ad_astra/recipes/%s.json' % name, DISABLED)

# tagi plynow
w(D + 'ad_astra/tags/fluids/fuel.json', {'replace': True, 'values': ['ad_astra:fuel', 'ad_astra:cryo_fuel']})
w(D + 'ad_astra/tags/fluids/tier_3_rocket_fuel.json', {'replace': True, 'values': ['ad_astra:cryo_fuel']})
w(D + 'ad_astra/tags/fluids/tier_4_rocket_fuel.json', {'replace': True, 'values': ['ad_astra:cryo_fuel']})
w(D + 'forge/tags/fluids/oxygen.json', {'replace': False, 'values': [{'id': 'ad_astra:oxygen', 'required': False}]})
w(D + 'forge/tags/fluids/hydrogen.json', {'replace': False, 'values': [{'id': 'ad_astra:hydrogen', 'required': False}]})

# przerob rud
COLORS = {'desh': (222, 140, 74), 'ostrum': (150, 84, 104), 'calorite': (205, 62, 78)}
NAMES = {'desh': 'Desh', 'ostrum': 'Ostrum', 'calorite': 'Calorite'}
lang = json.load(open(A + 'lang/en_us.json'))
for k in [k for k in lang if 'chunk_loader' in k or 'field_manual' in k or k.startswith('gui.mekanism_rocketry.map') or 'quest' in k]:
    del lang[k]
lang['itemGroup.mekanism_rocketry'] = 'Mekanism: Rocketry'
P = D + MOD + '/recipes/processing/ores/'
for f in glob.glob(P + '**/*.json', recursive=True):
    os.remove(f)
tags = {}
for m, col in COLORS.items():
    ingot = 'ad_astra:%s_ingot' % m
    ores = [{'item': x} for x in {'desh': ['ad_astra:moon_desh_ore', 'ad_astra:deepslate_desh_ore'], 'ostrum': ['ad_astra:mars_ostrum_ore', 'ad_astra:deepslate_ostrum_ore'],
                                   'calorite': ['ad_astra:venus_calorite_ore', 'ad_astra:deepslate_calorite_ore']}[m]]
    raw, rawb = 'ad_astra:raw_%s' % m, 'ad_astra:raw_%s_block' % m
    it = lambda k: '%s:%s_%s' % (MOD, m, k)
    dust, dirty, clump, shard = it('dust'), it('dirty_dust'), it('clump'), it('shard')
    p = P + m + '/'
    w(p + 'dust_from_ore.json', {'type': 'mekanism:enriching', 'input': {'ingredient': ores}, 'output': {'count': 2, 'item': dust}})
    w(p + 'dust_from_raw.json', {'type': 'mekanism:enriching', 'input': {'amount': 3, 'ingredient': {'item': raw}}, 'output': {'count': 4, 'item': dust}})
    w(p + 'dust_from_raw_block.json', {'type': 'mekanism:enriching', 'input': {'ingredient': {'item': rawb}}, 'output': {'count': 12, 'item': dust}})
    w(p + 'dust_from_dirty.json', {'type': 'mekanism:enriching', 'input': {'ingredient': {'item': dirty}}, 'output': {'item': dust}})
    w(p + 'dust_from_ingot.json', {'type': 'mekanism:crushing', 'input': {'ingredient': {'item': ingot}}, 'output': {'item': dust}})
    ox = {'amount': 1, 'gas': 'mekanism:oxygen'}; hcl = {'amount': 1, 'gas': 'mekanism:hydrogen_chloride'}
    w(p + 'clump_from_ore.json', {'type': 'mekanism:purifying', 'chemicalInput': ox, 'itemInput': {'ingredient': ores}, 'output': {'count': 3, 'item': clump}})
    w(p + 'clump_from_raw.json', {'type': 'mekanism:purifying', 'chemicalInput': ox, 'itemInput': {'ingredient': {'item': raw}}, 'output': {'count': 2, 'item': clump}})
    w(p + 'clump_from_raw_block.json', {'type': 'mekanism:purifying', 'chemicalInput': dict(ox, amount=2), 'itemInput': {'ingredient': {'item': rawb}}, 'output': {'count': 18, 'item': clump}})
    w(p + 'clump_from_shard.json', {'type': 'mekanism:purifying', 'chemicalInput': ox, 'itemInput': {'ingredient': {'item': shard}}, 'output': {'item': clump}})
    w(p + 'dirty_from_clump.json', {'type': 'mekanism:crushing', 'input': {'ingredient': {'item': clump}}, 'output': {'item': dirty}})
    w(p + 'shard_from_ore.json', {'type': 'mekanism:injecting', 'chemicalInput': hcl, 'itemInput': {'ingredient': ores}, 'output': {'count': 4, 'item': shard}})
    w(p + 'shard_from_raw.json', {'type': 'mekanism:injecting', 'chemicalInput': hcl, 'itemInput': {'amount': 3, 'ingredient': {'item': raw}}, 'output': {'count': 8, 'item': shard}})
    w(p + 'shard_from_raw_block.json', {'type': 'mekanism:injecting', 'chemicalInput': dict(hcl, amount=2), 'itemInput': {'ingredient': {'item': rawb}}, 'output': {'count': 24, 'item': shard}})
    w(p + 'ingot_from_dust_smelting.json', {'type': 'minecraft:smelting', 'ingredient': {'item': dust}, 'result': ingot, 'experience': 0.3, 'cookingtime': 200})
    w(p + 'ingot_from_dust_blasting.json', {'type': 'minecraft:blasting', 'ingredient': {'item': dust}, 'result': ingot, 'experience': 0.3, 'cookingtime': 100})
    for kind, tagbase in (('dust', 'forge:dusts'), ('dirty_dust', 'mekanism:dirty_dusts'), ('clump', 'mekanism:clumps'), ('shard', 'mekanism:shards')):
        tags.setdefault(tagbase, []).append(it(kind)); tags.setdefault(tagbase + '/' + m, []).append(it(kind))
        # model + tekstura: podstawa Mekanism (MIT) zabarwiona kolorem metalu + nakladka
        name = '%s_%s' % (m, kind)
        w(A + 'models/item/%s.json' % name, {'parent': 'minecraft:item/generated', 'textures': {'layer0': '%s:item/%s' % (MOD, name)}})
        base = Image.open(MEKITEM + kind + '.png').convert('RGBA')
        out = Image.new('RGBA', base.size)
        for y in range(base.height):
            for x in range(base.width):
                r, g, b, a = base.getpixel((x, y))
                l = (r + g + b) / 765
                out.putpixel((x, y), (int(col[0] * l), int(col[1] * l), int(col[2] * l), a))
        ov = MEKITEM + kind + '_overlay.png'
        if os.path.exists(ov):
            out.alpha_composite(Image.open(ov).convert('RGBA'))
        os.makedirs(A + 'textures/item', exist_ok=True)
        out.save(A + 'textures/item/%s.png' % name)
        lang['item.%s.%s' % (MOD, name)] = {'dust': '%s Dust', 'dirty_dust': 'Dirty %s Dust', 'clump': '%s Clump', 'shard': '%s Shard'}[kind] % NAMES[m]
for tag, vals in tags.items():
    ns, path = tag.split(':')
    w(D + '%s/tags/items/%s.json' % (ns, path), {'replace': False, 'values': vals})
json.dump(lang, open(A + 'lang/en_us.json', 'w'), indent=1, ensure_ascii=False)
print('shaped', len(SHAPED), 'tags', len(tags))
