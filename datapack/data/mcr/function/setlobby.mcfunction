kill @e[type=marker,tag=mcr_lobby]
execute summon marker run function mcr:setlobby_m
execute at @s run forceload add ~ ~
tellraw @s {"text":"Lobby set here.","color":"green"}
