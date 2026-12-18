scoreboard players set #bigbusy mcr.v 0
tellraw @a {"text":"Big arena ready.","color":"green"}
execute if score #hpend mcr.v matches 1 run function mcr:horde_spawn
