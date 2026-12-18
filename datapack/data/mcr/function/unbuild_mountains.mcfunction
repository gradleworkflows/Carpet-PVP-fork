execute unless score #c1 mcr.cfg matches 1 run return run tellraw @s {"text":"Set both corners first.","color":"red"}
execute unless score #c2 mcr.cfg matches 1 run return run tellraw @s {"text":"Set both corners first.","color":"red"}
function mcr:bounds
scoreboard players set #undo mcr.v 1
scoreboard players set #k mcr.v 0
function mcr:mtn_loop
tellraw @s {"text":"Mountains removed (tuff, stone and snow blocks inside their shape).","color":"green"}
