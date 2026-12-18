scoreboard players set #moved mcr.v 0
execute if score #moved mcr.v matches 0 unless items entity @s hotbar.7 * run function mcr:bot_sh7
execute if score #moved mcr.v matches 0 unless items entity @s hotbar.6 * run function mcr:bot_sh6
execute if score #moved mcr.v matches 0 unless items entity @s hotbar.5 * run function mcr:bot_sh5
execute if score #moved mcr.v matches 0 unless items entity @s hotbar.4 * run function mcr:bot_sh4
execute if score #moved mcr.v matches 0 unless items entity @s hotbar.3 * run function mcr:bot_sh3
execute if score #moved mcr.v matches 0 unless items entity @s hotbar.2 * run function mcr:bot_sh2
execute if score #moved mcr.v matches 0 unless items entity @s hotbar.1 * run function mcr:bot_sh1
execute if score #moved mcr.v matches 1 run item replace entity @s weapon.offhand with minecraft:totem_of_undying
