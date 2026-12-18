tag @s add mcr_lobby
execute store result storage mcr:lobby x double 0.001 run data get entity @s Pos[0] 1000
execute store result storage mcr:lobby y double 0.001 run data get entity @s Pos[1] 1000
execute store result storage mcr:lobby z double 0.001 run data get entity @s Pos[2] 1000
