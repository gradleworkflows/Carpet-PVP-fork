execute if block ~ ~ ~ chest align xyz run summon marker ~ ~ ~ {Tags:["mcr_kcnew"]}
execute unless block ~ ~ ~ chest if block ~ ~-1 ~ chest align xyz positioned ~ ~-1 ~ run summon marker ~ ~ ~ {Tags:["mcr_kcnew"]}
execute unless entity @e[type=marker,tag=mcr_kcnew] run return run tellraw @s {"text":"Stand on the chest (or right next to it, on top of it) and run this again.","color":"red"}
kill @e[type=marker,tag=mcr_kc2]
execute as @e[type=marker,tag=mcr_kcnew,limit=1] run function mcr:kitchest_m2
tellraw @s {"text":"Kit 2 chest saved. Top row = hotbar, next 3 rows = inventory, bottom row: helmet, chestplate, leggings, boots, offhand.","color":"green"}
