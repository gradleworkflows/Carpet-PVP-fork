execute if score #bigbusy mcr.v matches 1 run return run tellraw @s {"text":"The big arena is still being built or restored, wait a few seconds.","color":"red"}
function mcr:big_center
scoreboard players set #bigbusy mcr.v 1
scoreboard players set #hpend mcr.v 0
tellraw @s [{"text":"Building the big arena around you (280 x 160 blocks, 8 deep floor). Stay here, it takes about a minute...","color":"yellow"}]
schedule function mcr:big/a1 20t
