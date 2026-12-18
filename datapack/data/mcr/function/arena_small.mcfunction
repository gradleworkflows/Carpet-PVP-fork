execute if score #horde mcr.cfg matches 1 run return run tellraw @s {"text":"Stop the current match first (Stop button), then change the arena.","color":"red"}
scoreboard players set #arena mcr.cfg 0
execute if score #bstyle mcr.cfg matches 3 run function mcr:bstyle_0
tellraw @s {"text":"Arena: SMALL (1 enemy, crossbow carts not allowed)","color":"green"}
