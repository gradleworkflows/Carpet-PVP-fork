execute if score #horde mcr.cfg matches 1 run return run function mcr:horde_tick
execute if score #prepon mcr.v matches 1 run function mcr:small_leash
scoreboard players add @a mcr.d 0
scoreboard players enable @a mcr.menu
execute as @a[scores={mcr.use=1..}] run function mcr:use_item
execute as @a[scores={mcr.menu=1..}] run function mcr:trigger_handle
execute as @a[tag=mcr_edit] at @s unless entity @e[type=marker,tag=mcr_kc,distance=..14] run function mcr:kitedit_end_one
execute unless entity @a[name=DummyOutput] run return 0
execute store result score #bd mcr.v run scoreboard players get DummyOutput mcr.d
execute store result score #pd mcr.v run scoreboard players get @a[name=!DummyOutput,limit=1] mcr.d
scoreboard players set #bk mcr.v 0
scoreboard players set #pk mcr.v 0
execute if score #bd mcr.v > #bdl mcr.v run scoreboard players set #bk mcr.v 1
execute if score #pd mcr.v > #pdl mcr.v run scoreboard players set #pk mcr.v 1
scoreboard players operation #bdl mcr.v = #bd mcr.v
scoreboard players operation #pdl mcr.v = #pd mcr.v
execute if score #bk mcr.v matches 1 if score #pk mcr.v matches 1 run return run function mcr:draw
execute if score #bk mcr.v matches 1 run function mcr:bot_died
execute if score #pk mcr.v matches 1 run function mcr:player_died
