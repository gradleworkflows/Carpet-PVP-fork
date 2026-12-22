execute unless score #horde mcr.cfg matches 1 run return 0
execute if score #bigbusy mcr.v matches 1 run return run schedule function mcr:horde_round 40t
execute unless score #hn mcr.cfg matches 1..10 run scoreboard players set #hn mcr.cfg 3
execute unless score #hkit mcr.cfg matches 0..4 run scoreboard players set #hkit mcr.cfg 0
scoreboard players set #hkill mcr.v 0
scoreboard players set #hpend mcr.v 1
scoreboard players set #hlive mcr.v 0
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
scoreboard players set Horde1 mcr.hx 0
scoreboard players set Horde2 mcr.hx 0
scoreboard players set Horde3 mcr.hx 0
scoreboard players set Horde4 mcr.hx 0
scoreboard players set Horde5 mcr.hx 0
scoreboard players set Horde6 mcr.hx 0
scoreboard players set Horde7 mcr.hx 0
scoreboard players set Horde8 mcr.hx 0
scoreboard players set Horde9 mcr.hx 0
scoreboard players set Horde10 mcr.hx 0
function mcr:safe_off
carpet optimizedTNT true
effect clear @a
gamemode survival @a[tag=mcr_me]
execute at @e[type=marker,tag=mcr_bigc,limit=1] run tp @a[tag=mcr_me] ~ ~ ~
execute if score #pkit mcr.cfg matches 1 as @a[tag=mcr_me,limit=1] run function mcr:player_kit
effect give @a[tag=mcr_me] instant_health 1 10 true
effect give @a[tag=mcr_me] saturation 5 10 true
effect give @a[tag=mcr_me] resistance infinite 4 true
scoreboard players add Horde1 mcr.d 0
scoreboard players add Horde2 mcr.d 0
scoreboard players add Horde3 mcr.d 0
scoreboard players add Horde4 mcr.d 0
scoreboard players add Horde5 mcr.d 0
scoreboard players add Horde6 mcr.d 0
scoreboard players add Horde7 mcr.d 0
scoreboard players add Horde8 mcr.d 0
scoreboard players add Horde9 mcr.d 0
scoreboard players add Horde10 mcr.d 0
function mcr:big_restore
