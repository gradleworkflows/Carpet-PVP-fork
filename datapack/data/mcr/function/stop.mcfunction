schedule clear mcr:round
schedule clear mcr:count
scoreboard players set #wasbig mcr.v 0
execute if score #horde mcr.cfg matches 1 run scoreboard players set #wasbig mcr.v 1
execute if score #wasbig mcr.v matches 1 run function mcr:horde_stop
execute unless score #wasbig mcr.v matches 1 run function mcr:go
