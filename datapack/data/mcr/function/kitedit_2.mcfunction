execute unless data storage mcr:kc2 x run return run tellraw @s {"text":"Set the chest first: stand on it and run /function mcr:kitchest_set_2","color":"red"}
execute unless entity @e[type=marker,tag=mcr_kc2,distance=..14] run return run tellraw @s {"text":"Go to the kit 2 chest first (within 14 blocks).","color":"red"}
tag @s add mcr_edit
gamemode creative @s
tellraw @s {"text":"Creative is on ONLY here, for building kit 2: fill the chest, then press Done in the menu (/trigger mcr.menu set 530). Leaving 14 blocks or 10 minutes ends it and clears your inventory.","color":"yellow"}
schedule function mcr:kitedit_end 12000t
