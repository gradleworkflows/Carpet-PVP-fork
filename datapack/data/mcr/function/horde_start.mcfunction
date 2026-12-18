execute unless entity @e[type=marker,tag=mcr_bigc] run return run tellraw @s {"text":"No big arena yet: stand in the middle of a flat area and use Build here (or Set centre) first.","color":"red"}
scoreboard players set #arena mcr.cfg 1
tag @a remove mcr_me
tag @s add mcr_me
function mcr:start_endless
