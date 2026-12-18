import math
F='datapack/data/mcr/function/'
def w(name,lines): open(F+name+'.mcfunction','w').write("\n".join(lines)+"\n")
first=open('/home/claude/gen/first.txt').read().split()
A1,F1=first

# ---------------- big arena control ----------------
w('big_center',[
 'kill @e[type=marker,tag=mcr_bigc]',
 'execute align xyz run summon marker ~0.5 ~ ~0.5 {Tags:["mcr_bigc"]}',
 'execute at @e[type=marker,tag=mcr_bigc,limit=1] run forceload add ~-152 ~-92 ~152 ~92',
 'tellraw @s [{"text":"Big arena centre set here. Players and bots are placed relative to this point.","color":"green"}]'])
w('big_build',[
 'execute if score #bigbusy mcr.v matches 1 run return run tellraw @s {"text":"The big arena is still being built or restored, wait a few seconds.","color":"red"}',
 'function mcr:big_center',
 'scoreboard players set #bigbusy mcr.v 1',
 'scoreboard players set #hpend mcr.v 0',
 'tellraw @s [{"text":"Building the big arena around you (280 x 160 blocks, 8 deep floor). Stay here, it takes about a minute...","color":"yellow"}]',
 f'schedule function mcr:big/{A1} 20t'])
w('big_restore',[
 'execute unless entity @e[type=marker,tag=mcr_bigc] run return run tellraw @a {"text":"No big arena yet: stand in the middle and run /function mcr:big_build","color":"red"}',
 'execute if score #bigbusy mcr.v matches 1 run return 0',
 'scoreboard players set #bigbusy mcr.v 1',
 'execute at @e[type=marker,tag=mcr_bigc,limit=1] positioned ~-152 ~-12 ~-92 run kill @e[type=#mcr:clutter_ents,dx=304,dy=110,dz=184]',
 'tellraw @a {"text":"Restoring the big arena...","color":"yellow"}',
 f'function mcr:big/{F1}'])
w('big_done',[
 'scoreboard players set #bigbusy mcr.v 0',
 'tellraw @a {"text":"Big arena ready.","color":"green"}',
 'execute if score #hpend mcr.v matches 1 run function mcr:horde_spawn'])
w('big_tp',[
 'execute unless entity @e[type=marker,tag=mcr_bigc] run return run tellraw @s {"text":"No big arena yet: /function mcr:big_build","color":"red"}',
 'execute at @e[type=marker,tag=mcr_bigc,limit=1] run tp @s ~ ~ ~'])

# ---------------- horde ----------------
order=[0,5,2,7,1,6,3,8,4,9]
def slot(i):
    t=2*math.pi*order[i]/10
    return round(95*math.cos(t)), round(52*math.sin(t))
for n in range(1,11):
    w(f'horde_n{n}',[f'scoreboard players set #hn mcr.cfg {n}',
      f'tellraw @s {{"text":"Big arena fights: {n} enem{"y" if n==1 else "ies"}","color":"green"}}'])
for k,nm in enumerate(['xbow','mace','sword','mixed','hexer']):
    w(f'horde_kit{k}',[f'scoreboard players set #hkit mcr.cfg {k}',
      f'tellraw @s {{"text":"Big arena enemies: {["crossbow + TNT cart","mace","sword and shield","mixed","crossbow hexer (debuff arrows)"][k]}","color":"green"}}'])

w('horde_start',[
 'execute unless entity @e[type=marker,tag=mcr_bigc] run return run tellraw @s {"text":"No big arena yet: stand in the middle of a flat area and run /function mcr:big_build","color":"red"}',
 'tag @a remove mcr_me',
 'tag @s add mcr_me',
 'scoreboard players set #horde mcr.cfg 1',
 'schedule clear mcr:round',
 'schedule clear mcr:count',
 'execute if entity @a[name=DummyOutput] run player DummyOutput kill',
 'scoreboard players set @a[tag=mcr_me] mcr.hd 0',
 'function mcr:horde_round'])
w('horde_round',[
 'execute unless score #horde mcr.cfg matches 1 run return 0',
 'execute if score #bigbusy mcr.v matches 1 run return run schedule function mcr:horde_round 40t',
 'execute unless score #hn mcr.cfg matches 1..10 run scoreboard players set #hn mcr.cfg 3',
 'execute unless score #hkit mcr.cfg matches 0..4 run scoreboard players set #hkit mcr.cfg 0',
 'scoreboard players set #hkill mcr.v 0',
 'scoreboard players set #hpend mcr.v 1',
 'scoreboard players set #hlive mcr.v 0',
]+[f'execute if entity @a[name=Horde{i}] run player Horde{i} kill' for i in range(1,11)]+[
 'function mcr:safe_off',
 'carpet optimizedTNT true',
 'effect clear @a',
 'gamemode survival @a[tag=mcr_me]',
 'execute at @e[type=marker,tag=mcr_bigc,limit=1] run tp @a[tag=mcr_me] ~ ~ ~',
 'execute if score #pkit mcr.cfg matches 1 as @a[tag=mcr_me,limit=1] run function mcr:player_kit',
 'effect give @a[tag=mcr_me] instant_health 1 10 true',
 'effect give @a[tag=mcr_me] saturation 5 10 true',
 'effect give @a[tag=mcr_me] resistance infinite 4 true',
]+[f'scoreboard players add Horde{i} mcr.d 0' for i in range(1,11)]+[
 'function mcr:big_restore'])
# spawn
L=[]
for i in range(1,11):
    x,z=slot(i-1)
    L.append(f'execute if score #hn mcr.cfg matches {i}.. at @e[type=marker,tag=mcr_bigc,limit=1] positioned ~{x} ~1 ~{z} run bot spawn Horde{i} mace expert')
L+=['scoreboard players set #hpend mcr.v 0','schedule function mcr:horde_setup 40t']
w('horde_spawn',L)
# setup
L=[]
for i in range(1,11):
    L+= [f'execute if score #hn mcr.cfg matches {i}.. if entity @a[name=Horde{i}] run function mcr:horde_one_{i}']
L+=['execute as @a[tag=mcr_h] at @s run tp @s ~ ~ ~ facing entity @a[tag=mcr_me,limit=1] eyes',
    'scoreboard players operation #left mcr.v = #prep mcr.cfg',
    'function mcr:horde_count']
w('horde_setup',L)
for i in range(1,11):
    w(f'horde_one_{i}',[
     f'tag Horde{i} add mcr_h',
     f'scoreboard players operation Horde{i} mcr.hd = Horde{i} mcr.d',
     f'data modify storage mcr:h n set value "Horde{i}"',
     'scoreboard players operation #hk mcr.v = #hkit mcr.cfg',
     f'execute if score #hkit mcr.cfg matches 3 run scoreboard players set #hk mcr.v {[0,1,2,4][(i-1)%4]}',
     'execute if score #hk mcr.v matches 0 run function mcr:horde_k_xbow with storage mcr:h',
     'execute if score #hk mcr.v matches 1 run function mcr:horde_k_mace with storage mcr:h',
     'execute if score #hk mcr.v matches 2 run function mcr:horde_k_sword with storage mcr:h',
     'execute if score #hk mcr.v matches 4 run function mcr:horde_k_hexer with storage mcr:h'])
w('horde_count',[
 'execute unless score #horde mcr.cfg matches 1 run return 0',
 'execute if score #left mcr.v matches ..0 run return run function mcr:horde_go',
 'title @a[tag=mcr_me] actionbar [{"text":"Organise your items. The fight starts in ","color":"yellow"},{"score":{"name":"#left","objective":"mcr.v"},"color":"white"},{"text":" s","color":"yellow"}]',
 'execute if score #left mcr.v matches ..3 run title @a[tag=mcr_me] title {"score":{"name":"#left","objective":"mcr.v"},"color":"red"}',
 'scoreboard players remove #left mcr.v 1',
 'schedule function mcr:horde_count 20t'])
L=['effect clear @a[tag=mcr_me] resistance','title @a[tag=mcr_me] title {"text":"FIGHT","color":"red"}',
   'scoreboard players operation @a[tag=mcr_me] mcr.hd = @a[tag=mcr_me] mcr.d','scoreboard players set #hlive mcr.v 1']
for i in range(1,11):
    L.append(f'execute if entity @a[name=Horde{i}] run scoreboard players operation Horde{i} mcr.hd = Horde{i} mcr.d')
for i in range(1,11):
    L+=[f'execute if entity @a[name=Horde{i}] run effect clear Horde{i} slowness',
        f'execute if entity @a[name=Horde{i}] run bot option Horde{i} combat true']
w('horde_go',L)

# ---- kits (macros: $(n) = bot name) ----
ENCH_ARM='enchantments={protection:4,unbreaking:3,mending:1}'
def armor(n='$(n)'):
    return [f'$item replace entity {n} armor.head with minecraft:netherite_helmet[{ENCH_ARM}]',
            f'$item replace entity {n} armor.chest with minecraft:netherite_chestplate[{ENCH_ARM}]',
            f'$item replace entity {n} armor.legs with minecraft:netherite_leggings[{ENCH_ARM}]',
            f'$item replace entity {n} armor.feet with minecraft:netherite_boots[enchantments={{protection:4,unbreaking:3,mending:1,feather_falling:4}}]',
            f'$item replace entity {n} weapon.offhand with minecraft:totem_of_undying']
def common_prep(n='$(n)'):
    return [f'$clear {n}',
            f'$bot option {n} combat false',
            f'$effect give {n} slowness infinite 255 true',
            f'$effect give {n} resistance infinite 4 true',
            f'$effect give {n} fire_resistance infinite 0 true',
            f'$bot option {n} reactiondelay 5',
            f'$bot option {n} pingticks 2',
            f'$bot option {n} retreathealth 0',
            f'$bot option {n} targetrange 128',
            f'$bot option {n} restock false',
            f'$bot option {n} tempo true']
def hot(slot,item): return f'$item replace entity $(n) hotbar.{slot} with {item}'
def inv(slot,item): return f'$item replace entity $(n) inventory.{slot} with {item}'
SWORD='minecraft:netherite_sword[enchantments={sharpness:5,unbreaking:3,fire_aspect:2,mending:1}]'
MACE='minecraft:mace[enchantments={density:5,unbreaking:3,mending:1}]'
BOW='minecraft:bow[enchantments={power:5,flame:1,unbreaking:3}]'
XB='minecraft:crossbow[enchantments={quick_charge:3,unbreaking:3,piercing:4}]'
def pot(p): return f'minecraft:splash_potion[potion_contents={{potion:"minecraft:{p}"}}]'
x=common_prep()+armor()
x+=[hot(0,SWORD),hot(1,MACE),hot(2,'minecraft:golden_apple 55'),hot(3,'minecraft:cobweb 64'),
    hot(4,'minecraft:tnt_minecart'),hot(5,BOW),hot(6,XB),hot(7,'minecraft:ender_pearl 16'),hot(8,'minecraft:rail 64')]
for s in (0,1,8,9,17,26): x.append(inv(s,'minecraft:totem_of_undying'))
for s in (2,3,4,5,11,12,13,14): x.append(inv(s,'minecraft:tnt_minecart'))
x+=[inv(6,pot('long_fire_resistance')),inv(7,pot('long_fire_resistance')),
    inv(15,pot('strong_strength')),inv(16,pot('strong_strength')),
    inv(18,'minecraft:nether_wart_block'),inv(19,'minecraft:nether_wart_block'),
    inv(20,'minecraft:arrow 64'),inv(21,'minecraft:chorus_fruit'),
    inv(22,'minecraft:golden_apple 64'),inv(23,'minecraft:golden_apple 64'),
    inv(24,pot('strong_swiftness')),inv(25,pot('strong_strength'))]
x+=['$bot option $(n) combatstyle ranged','$bot option $(n) ranged.bow true','$bot option $(n) ranged.crossbow true',
    '$bot option $(n) ranged.tntcart true','$bot option $(n) prefersword false']
w('horde_k_xbow',x)

x=common_prep()+armor()
x+=[hot(0,MACE),hot(1,SWORD),hot(2,'minecraft:golden_apple 32'),hot(3,'minecraft:wind_charge 64'),hot(4,'minecraft:wind_charge 64'),
    hot(5,'minecraft:ender_pearl 16'),hot(6,'minecraft:cobweb 32')]
for s in range(0,5): x.append(inv(s,'minecraft:totem_of_undying'))
x+=[inv(5,'minecraft:golden_apple 64'),inv(6,pot('strong_strength')),inv(7,pot('strong_swiftness'))]
x+=['$bot option $(n) combatstyle mace','$bot option $(n) prefersword false','$bot option $(n) mace.aerial false',
    '$bot option $(n) mace.windcharge true','$bot option $(n) mace.chain true','$bot option $(n) mace.elytra false',
    '$bot option $(n) mace.rocket false','$bot option $(n) mace.pearl true','$bot option $(n) sword.macedefense true']
w('horde_k_mace',x)

x=common_prep()+armor()
x+=[hot(0,SWORD),hot(1,'minecraft:shield'),hot(2,'minecraft:golden_apple 32'),hot(3,'minecraft:cobweb 64'),hot(4,'minecraft:ender_pearl 16')]
for s in range(0,5): x.append(inv(s,'minecraft:totem_of_undying'))
x+=[inv(5,'minecraft:golden_apple 64'),inv(6,pot('strong_strength')),inv(7,pot('strong_swiftness'))]
x+=['$bot option $(n) combatstyle melee','$bot option $(n) prefersword true','$bot option $(n) sword.webs true',
    '$bot option $(n) shieldplay true','$bot option $(n) autoshield true','$bot option $(n) sword.macedefense true']
w('horde_k_sword',x)

# ---- hexer kit ----
def arrow(effect,amp,dur): return f'minecraft:tipped_arrow[potion_contents={{custom_effects:[{{id:"minecraft:{effect}",amplifier:{amp},duration:{dur}}}]}}] 64'
HEXARROWS=[arrow('slow_falling',0,4800),arrow('weakness',1,2400),arrow('slowness',3,1600),arrow('instant_damage',1,1)]
HXB='minecraft:crossbow[enchantments={quick_charge:3,multishot:1,unbreaking:3,mending:1}]'
STAR='{shape:"large_ball",colors:[I;16711680,16776960,65280,255,16711935],fade_colors:[I;16777215],has_trail:true,has_twinkle:true}'
FW='minecraft:firework_rocket[fireworks={flight_duration:3,explosions:['+",".join([STAR]*7)+']}] 64'
x=common_prep()+armor()
x+=[hot(0,SWORD),hot(1,HXB),hot(2,'minecraft:golden_apple 64'),hot(3,'minecraft:ender_pearl 16'),hot(4,'minecraft:wind_charge 64')]
for sl in (0,1,8,9,10,17,26): x.append(inv(sl,'minecraft:totem_of_undying'))
for j,a in enumerate(HEXARROWS): x.append(inv(2+j,a))
x+=[inv(6,FW),inv(7,pot('strong_swiftness')),inv(11,pot('strong_strength')),inv(12,'minecraft:golden_apple 64')]
x+=['$bot option $(n) combatstyle ranged','$bot option $(n) ranged.keep 10','$bot option $(n) ranged.crossbow true','$bot option $(n) ranged.bow false',
    '$bot option $(n) ranged.tntcart false','$bot option $(n) ranged.trident false','$bot option $(n) prefersword false']
w('horde_k_hexer',x)
open(F+'hex_gear.mcfunction','w').write("\n".join(l.replace('$item replace entity $(n)','item replace entity @s') for l in
   [l for l in x if l.startswith('$item replace')])+"\n")

# ---- ticking ----
L=['scoreboard players add @a mcr.d 0','scoreboard players enable @a mcr.menu',
   'execute as @a[scores={mcr.menu=1..}] run function mcr:trigger_handle',
   'execute as @a[scores={mcr.use=1..}] run function mcr:use_item',
   'execute unless score #hlive mcr.v matches 1 run return 0',
   'execute as @a[tag=mcr_me,limit=1] if score @s mcr.d > @s mcr.hd run function mcr:horde_player_died']
for i in range(1,11):
    L.append(f'execute if score Horde{i} mcr.d > Horde{i} mcr.hd run function mcr:horde_died_{i}')
w('horde_tick',L)
for i in range(1,11):
    w(f'horde_died_{i}',[f'execute if entity @a[name=Horde{i}] run player Horde{i} kill',
      f'scoreboard players operation Horde{i} mcr.hd = Horde{i} mcr.d',
      'scoreboard players add #hkill mcr.v 1',
      'scoreboard players operation #hrem mcr.v = #hn mcr.cfg',
      'scoreboard players operation #hrem mcr.v -= #hkill mcr.v',
      f'tellraw @a [{{"text":"Enemy {i} down. ","color":"green"}},{{"score":{{"name":"#hrem","objective":"mcr.v"}},"color":"white"}},{{"text":" left.","color":"green"}}]',
      'execute if score #hkill mcr.v >= #hn mcr.cfg run function mcr:horde_won'])
w('horde_won',[
 'scoreboard players set #hlive mcr.v 0',
 'scoreboard players add You mcr.score 1',
 'title @a[tag=mcr_me] title {"text":"CLEARED","color":"green"}',
 'schedule function mcr:horde_round 140t'])
w('horde_player_died',[
 'scoreboard players set #hlive mcr.v 0',
 'scoreboard players operation @s mcr.hd = @s mcr.d',
 'scoreboard players add Bot mcr.score 1',
 'tellraw @a {"text":"The horde won this round.","color":"red"}']+
 [f'execute if entity @a[name=Horde{i}] run player Horde{i} kill' for i in range(1,11)]+
 ['schedule function mcr:horde_round 140t'])
w('horde_stop',[
 'scoreboard players set #horde mcr.cfg 0',
 'scoreboard players set #hlive mcr.v 0',
 'schedule clear mcr:horde_round','schedule clear mcr:horde_count','schedule clear mcr:horde_setup']+
 [f'execute if entity @a[name=Horde{i}] run player Horde{i} kill' for i in range(1,11)]+
 ['tag @a remove mcr_h',
  'effect clear @a[tag=mcr_me] resistance',
  'tellraw @a {"text":"Big arena fights stopped. The arena is left as it is (run mcr:big_restore to repair it).","color":"yellow"}'])

# scoreboard objective + tick hook + menu
lo=open(F+'load.mcfunction').read()
if 'mcr.hd' not in lo:
    lo=lo.replace('scoreboard objectives add mcr.use','scoreboard objectives add mcr.hd dummy\nscoreboard objectives add mcr.use',1)
    lo+="execute unless score #hn mcr.cfg matches 1..10 run scoreboard players set #hn mcr.cfg 3\nexecute unless score #hkit mcr.cfg matches 0..4 run scoreboard players set #hkit mcr.cfg 0\nscoreboard players set #bigbusy mcr.v 0\n"
    open(F+'load.mcfunction','w').write(lo)
t=open(F+'tick.mcfunction').read()
if 'horde_tick' not in t:
    open(F+'tick.mcfunction','w').write("execute if score #horde mcr.cfg matches 1 run return run function mcr:horde_tick\n"+t)
# trigger handle
th=open(F+'trigger_handle.mcfunction').read().rstrip("\n").splitlines()
th=[l for l in th if 'mcr.menu set 0' not in l and 'horde' not in l and 'mcr:big' not in l]
th+=['execute if score @s mcr.menu matches 800 run function mcr:big_build',
     'execute if score @s mcr.menu matches 801 run function mcr:big_center',
     'execute if score @s mcr.menu matches 802 run function mcr:big_restore',
     'execute if score @s mcr.menu matches 803 run function mcr:big_tp',
     'execute if score @s mcr.menu matches 830 run function mcr:horde_start',
     'execute if score @s mcr.menu matches 831 run function mcr:horde_stop']
for n in range(1,11): th.append(f'execute if score @s mcr.menu matches {810+n-1} run function mcr:horde_n{n}')
for k in range(5): th.append(f'execute if score @s mcr.menu matches {820+k} run function mcr:horde_kit{k}')
th.append('scoreboard players set @s mcr.menu 0')
open(F+'trigger_handle.mcfunction','w').write("\n".join(th)+"\n")
# menu line
def btn(txt,val,col='aqua'): return '{"text": "%s ", "color": "%s", "click_event": {"action": "run_command", "command": "/trigger mcr.menu set %d"}}'%(txt,col,val)
m=open(F+'menu.mcfunction').read()
if 'Big arena' not in m:
    m=m.rstrip("\n")+"\n"
    m+='tellraw @a[name=!DummyOutput] [{"text": "Big arena: ", "color": "gold"}, '+", ".join([btn('[Build here]',800,'yellow'),btn('[Set centre]',801),btn('[Restore]',802),btn('[Go to centre]',803),btn('[START fights]',830,'green'),btn('[Stop]',831,'red')])+']\n'
    m+='tellraw @a[name=!DummyOutput] [{"text": "Enemies: ", "color": "gold"}, '+", ".join([btn(f'[{n}]',810+n-1) for n in range(1,11)])+']\n'
    m+='tellraw @a[name=!DummyOutput] [{"text": "Enemy kit: ", "color": "gold"}, '+", ".join([btn('[Crossbow + cart]',820),btn('[Mace]',821),btn('[Sword + shield]',822),btn('[Mixed]',823)])+']\n'
    open(F+'menu.mcfunction','w').write(m)
