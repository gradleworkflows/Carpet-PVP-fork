# The bot cannot open shulker boxes or craft, so whatever it can actually use from them is unpacked into its inventory.
scoreboard players set #u1 mcr.v 0
scoreboard players set #u2 mcr.v 0
scoreboard players set #u3 mcr.v 0
scoreboard players set #u4 mcr.v 0
scoreboard players set #u5 mcr.v 0
scoreboard players set #u6 mcr.v 0
scoreboard players set #u7 mcr.v 0
execute if data entity @s Inventory[].components."minecraft:container"[{item:{id:"minecraft:breeze_rod"}}] run scoreboard players set #u1 mcr.v 1
execute if items entity @s container.* minecraft:breeze_rod run scoreboard players set #u1 mcr.v 1
execute if data entity @s Inventory[].components."minecraft:container"[{item:{id:"minecraft:wind_charge"}}] run scoreboard players set #u1 mcr.v 1
execute if items entity @s container.* minecraft:wind_charge run scoreboard players set #u1 mcr.v 1
execute if data entity @s Inventory[].components."minecraft:container"[{item:{id:"minecraft:totem_of_undying"}}] run scoreboard players set #u2 mcr.v 1
execute if items entity @s container.* minecraft:totem_of_undying run scoreboard players set #u2 mcr.v 1
execute if data entity @s Inventory[].components."minecraft:container"[{item:{id:"minecraft:golden_apple"}}] run scoreboard players set #u3 mcr.v 1
execute if items entity @s container.* minecraft:golden_apple run scoreboard players set #u3 mcr.v 1
execute if data entity @s Inventory[].components."minecraft:container"[{item:{id:"minecraft:enchanted_golden_apple"}}] run scoreboard players set #u3 mcr.v 1
execute if items entity @s container.* minecraft:enchanted_golden_apple run scoreboard players set #u3 mcr.v 1
execute if data entity @s Inventory[].components."minecraft:container"[{item:{id:"minecraft:ender_pearl"}}] run scoreboard players set #u4 mcr.v 1
execute if items entity @s container.* minecraft:ender_pearl run scoreboard players set #u4 mcr.v 1
execute if data entity @s Inventory[].components."minecraft:container"[{item:{id:"minecraft:firework_rocket"}}] run scoreboard players set #u5 mcr.v 1
execute if items entity @s container.* minecraft:firework_rocket run scoreboard players set #u5 mcr.v 1
execute if data entity @s Inventory[].components."minecraft:container"[{item:{id:"minecraft:splash_potion"}}] run scoreboard players set #u6 mcr.v 1
clear @s minecraft:breeze_rod
clear @s #minecraft:shulker_boxes
execute if score #u1 mcr.v matches 1 run give @s minecraft:wind_charge 64
execute if score #u1 mcr.v matches 1 run give @s minecraft:wind_charge 64
execute if score #u2 mcr.v matches 1 run give @s minecraft:totem_of_undying 3
execute if score #u3 mcr.v matches 1 run give @s minecraft:golden_apple 64
execute if score #u4 mcr.v matches 1 run give @s minecraft:ender_pearl 16
execute if score #u5 mcr.v matches 1 run give @s minecraft:firework_rocket[fireworks={flight_duration:3}] 64
execute if score #u6 mcr.v matches 1 run give @s minecraft:splash_potion[potion_contents={potion:"minecraft:strong_healing"}] 1
execute if score #u6 mcr.v matches 1 run give @s minecraft:splash_potion[potion_contents={potion:"minecraft:strong_healing"}] 1
execute if score #u6 mcr.v matches 1 run give @s minecraft:splash_potion[potion_contents={potion:"minecraft:strong_healing"}] 1
execute if score #u6 mcr.v matches 1 run give @s minecraft:splash_potion[potion_contents={potion:"minecraft:strong_healing"}] 1
