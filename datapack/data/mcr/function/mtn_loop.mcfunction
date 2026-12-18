function mcr:mtn_layer
scoreboard players add #k mcr.v 1
execute if score #k mcr.v matches ..26 run function mcr:mtn_loop
