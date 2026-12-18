execute store result storage mcr:kc1 x int 1 run data get entity @s Pos[0]
execute store result storage mcr:kc1 y int 1 run data get entity @s Pos[1]
execute store result storage mcr:kc1 z int 1 run data get entity @s Pos[2]
tag @s remove mcr_kcnew
tag @s add mcr_kc
tag @s add mcr_kc1
