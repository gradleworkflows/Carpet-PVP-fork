execute unless score #c1 mcr.cfg matches 1 run return run tellraw @s {"text":"Set both corners first.","color":"red"}
execute unless score #c2 mcr.cfg matches 1 run return run tellraw @s {"text":"Set both corners first.","color":"red"}
function mcr:enclose_vars
function mcr:unenclose_fill with storage mcr:e
tellraw @s {"text":"Enclosure removed.","color":"green"}
