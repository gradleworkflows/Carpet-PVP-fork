execute if score #horde mcr.cfg matches 1 run return run function mcr:horde_tick
execute if entity @a[name=horde3] run player horde3 disconnect
execute if entity @a[name=Horde1] run player Horde1 disconnect
execute if entity @a[name=Horde2] run player Horde2 disconnect
execute if entity @a[name=Horde3] run player Horde3 disconnect
execute if entity @a[name=Horde4] run player Horde4 disconnect
execute if entity @a[name=Horde5] run player Horde5 disconnect
execute if entity @a[name=Horde6] run player Horde6 disconnect
execute if entity @a[name=Horde7] run player Horde7 disconnect
execute if entity @a[name=Horde8] run player Horde8 disconnect
execute if entity @a[name=Horde9] run player Horde9 disconnect
execute if entity @a[name=Horde10] run player Horde10 disconnect
execute if score #prepon mcr.v matches 1 run function mcr:small_leash
scoreboard players add @a mcr.d 0
scoreboard players enable @a mcr.menu
execute as @a[scores={mcr.use=1..}] run function mcr:use_item
execute as @a[scores={mcr.menu=1..}] run function mcr:trigger_handle
execute as @a[tag=mcr_edit] at @s unless entity @e[type=marker,tag=mcr_kc,distance=..14] run function mcr:kitedit_end_one
execute unless entity @a[name=DummyOutput] run return 0
execute store result score #bd mcr.v run scoreboard players get DummyOutput mcr.d
execute store result score #pd mcr.v run scoreboard players get @a[name=!DummyOutput,name=!Horde1,name=!Horde2,name=!Horde3,name=!horde3,name=!Horde4,name=!Horde5,name=!Horde6,name=!Horde7,name=!Horde8,name=!Horde9,name=!Horde10,limit=1] mcr.d
scoreboard players set #bk mcr.v 0
scoreboard players set #pk mcr.v 0
execute if score #bd mcr.v > #bdl mcr.v run scoreboard players set #bk mcr.v 1
execute if score #pd mcr.v > #pdl mcr.v run scoreboard players set #pk mcr.v 1
scoreboard players operation #bdl mcr.v = #bd mcr.v
scoreboard players operation #pdl mcr.v = #pd mcr.v
execute if score #bk mcr.v matches 1 if score #pk mcr.v matches 1 run return run function mcr:draw
execute if score #bk mcr.v matches 1 run function mcr:bot_died
execute if score #pk mcr.v matches 1 run function mcr:player_died
