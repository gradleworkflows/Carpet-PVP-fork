kill @e[type=marker,tag=mcr_p]
summon marker ~ ~ ~ {Tags:["mcr_p"]}
tellraw @s {"text":"Your start point is set here.","color":"green"}
