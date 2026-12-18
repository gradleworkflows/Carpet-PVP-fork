kill @e[type=marker,tag=mcr_kcedit]
summon marker ~ ~ ~ {Tags:["mcr_kc","mcr_kcedit"]}
tag @s add mcr_edit
gamemode creative @s
tellraw @s {"text":"Creative is on ONLY within 14 blocks of here, for building kits. Fill a double chest laid out like your inventory screen (top row: helmet, chestplate, leggings, boots, offhand; bottom row: hotbar; the rows above it: your inventory), look at it, press Enter to name it. Press Done in the menu when finished (or leave the area, or wait 10 minutes): creative ends and your inventory is cleared.","color":"yellow"}
schedule function mcr:kitedit_end 12000t
