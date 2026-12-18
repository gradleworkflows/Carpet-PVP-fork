execute unless entity @e[type=marker,tag=mcr_bigc] run return run tellraw @s {"text":"No big arena yet: /function mcr:big_build","color":"red"}
execute at @e[type=marker,tag=mcr_bigc,limit=1] run tp @s ~ ~ ~
