execute if score #arena mcr.cfg matches 1 run return run function mcr:big_round
function mcr:horde_purge
scoreboard players set #horde mcr.cfg 0
execute if score #bstyle mcr.cfg matches 3 run function mcr:bstyle_0
execute unless entity @e[type=marker,tag=mcr_p] run return run tellraw @a {"text":"Set the start points first: /function mcr:setspawn_auto","color":"red"}
scoreboard players add #round mcr.v 1
clear @a[name=!DummyOutput,name=!Horde1,name=!Horde2,name=!Horde3,name=!horde3,name=!Horde4,name=!Horde5,name=!Horde6,name=!Horde7,name=!Horde8,name=!Horde9,name=!Horde10] minecraft:feather[custom_data~{mcr_feather:1b}]
scoreboard players operation Round mcr.score = #round mcr.v
gamemode survival @a[name=!DummyOutput,name=!Horde1,name=!Horde2,name=!Horde3,name=!horde3,name=!Horde4,name=!Horde5,name=!Horde6,name=!Horde7,name=!Horde8,name=!Horde9,name=!Horde10,limit=1]
function mcr:reset_arena
scoreboard players set #maxed mcr.v 0
execute if score #pkit mcr.cfg matches 1 as @a[name=!DummyOutput,name=!Horde1,name=!Horde2,name=!Horde3,name=!horde3,name=!Horde4,name=!Horde5,name=!Horde6,name=!Horde7,name=!Horde8,name=!Horde9,name=!Horde10,limit=1] run function mcr:player_kit
execute if entity @a[name=DummyOutput] run return run function mcr:round_b
tellraw @a {"text":"DummyOutput is not in the world, spawning it...","color":"yellow"}
execute at @e[type=marker,tag=mcr_b,limit=1] run bot spawn DummyOutput mace expert
schedule function mcr:round_b 40t
