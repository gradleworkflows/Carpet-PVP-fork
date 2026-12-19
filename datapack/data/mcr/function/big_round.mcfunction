execute unless entity @e[type=marker,tag=mcr_bigc] run return run tellraw @a {"text":"No big arena yet: stand in the middle of a flat area and use Build here (or Set centre) first.","color":"red"}
scoreboard players add #round mcr.v 1
scoreboard players operation Round mcr.score = #round mcr.v
clear @a[type=player,tag=!mcr_h] minecraft:feather[custom_data~{mcr_feather:1b}]
execute unless entity @a[tag=mcr_me] run tag @a[type=player,tag=!mcr_h,name=!DummyOutput,name=!Horde1,name=!Horde2,name=!Horde3,name=!horde3,name=!Horde4,name=!Horde5,name=!Horde6,name=!Horde7,name=!Horde8,name=!Horde9,name=!Horde10,limit=1] add mcr_me
scoreboard players set #horde mcr.cfg 1
execute if entity @a[name=DummyOutput] run player DummyOutput disconnect
tellraw @a [{"text":"--- Round ","color":"gold"},{"score":{"name":"#round","objective":"mcr.v"},"color":"gold"},{"text":" (big arena) ---","color":"gold"}]
function mcr:horde_round
