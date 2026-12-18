execute align xyz run summon marker ~ ~ ~ {Tags:["mcr_tmp"]}
execute as @e[type=marker,tag=mcr_tmp,limit=1] store result score #x2 mcr.v run data get entity @s Pos[0]
execute as @e[type=marker,tag=mcr_tmp,limit=1] store result score #z2 mcr.v run data get entity @s Pos[2]
kill @e[type=marker,tag=mcr_tmp]
scoreboard players set #c2 mcr.cfg 1
tellraw @s [{"text":"Corner 2 saved at x ","color":"green"},{"score":{"name":"#x2","objective":"mcr.v"}},{"text":" z "},{"score":{"name":"#z2","objective":"mcr.v"}},{"text":". Now run mcr:arena_info."}]
