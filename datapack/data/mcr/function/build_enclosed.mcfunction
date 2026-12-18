execute unless score #c1 mcr.cfg matches 1 run return run tellraw @s {"text":"Set both corners first (mcr:arena_c1 and mcr:arena_c2).","color":"red"}
execute unless score #c2 mcr.cfg matches 1 run return run tellraw @s {"text":"Set both corners first (mcr:arena_c1 and mcr:arena_c2).","color":"red"}
function mcr:enclose_vars
function mcr:enclose_fill with storage mcr:e
tellraw @s {"text":"Enclosed: walls and a glass roof, built into empty air only.","color":"green"}
