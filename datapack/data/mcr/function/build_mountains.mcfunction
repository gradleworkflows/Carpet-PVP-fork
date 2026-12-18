execute unless score #c1 mcr.cfg matches 1 run return run tellraw @s {"text":"Set both corners first (mcr:arena_c1 and mcr:arena_c2).","color":"red"}
execute unless score #c2 mcr.cfg matches 1 run return run tellraw @s {"text":"Set both corners first (mcr:arena_c1 and mcr:arena_c2).","color":"red"}
function mcr:bounds
scoreboard players set #undo mcr.v 0
scoreboard players set #k mcr.v 0
function mcr:mtn_loop
tellraw @s {"text":"Mountains built on the sides (only into empty air, nothing is replaced).","color":"green"}
