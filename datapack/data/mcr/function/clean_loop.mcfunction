execute store result storage mcr:e cy int 1 run scoreboard players get #cy mcr.v
function mcr:clean_layer with storage mcr:e
scoreboard players add #cy mcr.v 1
execute if score #cy mcr.v <= #yc mcr.v run function mcr:clean_loop
