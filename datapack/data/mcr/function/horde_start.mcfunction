execute unless entity @e[type=marker,tag=mcr_bigc] run return run tellraw @s {"text":"No big arena yet: stand in the middle of a flat area and run /function mcr:big_build","color":"red"}
tag @a remove mcr_me
tag @s add mcr_me
scoreboard players set #horde mcr.cfg 1
schedule clear mcr:round
schedule clear mcr:count
execute if entity @a[name=DummyOutput] run player DummyOutput kill
scoreboard players set @a[tag=mcr_me] mcr.hd 0
function mcr:horde_round
