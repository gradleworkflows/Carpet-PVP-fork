execute if score #horde mcr.cfg matches 1 run return run tellraw @s {"text":"Stop the current match first (Stop button), then change the arena.","color":"red"}
execute unless entity @e[type=marker,tag=mcr_bigc] run return run tellraw @s {"text":"No big arena yet: stand in the middle of a flat area and use Build here (or Set centre) first.","color":"red"}
scoreboard players set #arena mcr.cfg 1
tellraw @s {"text":"Arena: BIG (1 to 10 enemies, crossbow carts allowed, the arena repairs itself every round)","color":"green"}
