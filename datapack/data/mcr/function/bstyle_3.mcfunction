execute if score #arena mcr.cfg matches 0 run return run tellraw @s {"text":"Crossbow + TNT carts only work in the big arena (the small one is too small and cannot be repaired fast). Pick the big arena first.","color":"red"}
scoreboard players set #bstyle mcr.cfg 3
scoreboard players set #hkit mcr.cfg 0
tellraw @s {"text":"Bot style: CROSSBOW + TNT CART - bow, crossbow and TNT minecarts (the bot is given the gear)","color":"green"}
