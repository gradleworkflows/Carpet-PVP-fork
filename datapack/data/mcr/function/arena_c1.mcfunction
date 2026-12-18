execute align xyz run summon marker ~ ~ ~ {Tags:["mcr_tmp"]}
execute as @e[type=marker,tag=mcr_tmp,limit=1] store result score #x1 mcr.v run data get entity @s Pos[0]
execute as @e[type=marker,tag=mcr_tmp,limit=1] store result score #y0 mcr.v run data get entity @s Pos[1]
execute as @e[type=marker,tag=mcr_tmp,limit=1] store result score #z1 mcr.v run data get entity @s Pos[2]
kill @e[type=marker,tag=mcr_tmp]
scoreboard players set #c1 mcr.cfg 1
tellraw @s [{"text":"Corner 1 saved at x ","color":"green"},{"score":{"name":"#x1","objective":"mcr.v"}},{"text":" y "},{"score":{"name":"#y0","objective":"mcr.v"}},{"text":" z "},{"score":{"name":"#z1","objective":"mcr.v"}}]
