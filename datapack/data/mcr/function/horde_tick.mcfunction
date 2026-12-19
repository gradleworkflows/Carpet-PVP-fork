scoreboard players add @a mcr.d 0
scoreboard players enable @a mcr.menu
execute as @a[scores={mcr.menu=1..}] run function mcr:trigger_handle
execute as @a[scores={mcr.use=1..}] run function mcr:use_item
execute if score #prepon mcr.v matches 1 run function mcr:horde_leash
execute if score Horde1 mcr.hx matches 1 if entity @a[name=Horde1] run player Horde1 disconnect
execute if score Horde2 mcr.hx matches 1 if entity @a[name=Horde2] run player Horde2 disconnect
execute if score Horde3 mcr.hx matches 1 if entity @a[name=Horde3] run player Horde3 disconnect
execute if score Horde4 mcr.hx matches 1 if entity @a[name=Horde4] run player Horde4 disconnect
execute if score Horde5 mcr.hx matches 1 if entity @a[name=Horde5] run player Horde5 disconnect
execute if score Horde6 mcr.hx matches 1 if entity @a[name=Horde6] run player Horde6 disconnect
execute if score Horde7 mcr.hx matches 1 if entity @a[name=Horde7] run player Horde7 disconnect
execute if score Horde8 mcr.hx matches 1 if entity @a[name=Horde8] run player Horde8 disconnect
execute if score Horde9 mcr.hx matches 1 if entity @a[name=Horde9] run player Horde9 disconnect
execute if score Horde10 mcr.hx matches 1 if entity @a[name=Horde10] run player Horde10 disconnect
execute if entity @a[name=DummyOutput] run player DummyOutput disconnect
execute if entity @a[name=horde3] run player horde3 disconnect
execute unless score #hlive mcr.v matches 1 run return 0
execute as @a[tag=mcr_me,limit=1] if score @s mcr.d > @s mcr.hd run function mcr:horde_player_died
execute if score #hlive mcr.v matches 1 if score Horde1 mcr.d > Horde1 mcr.hd run function mcr:horde_died_1
execute if score #hlive mcr.v matches 1 if score Horde2 mcr.d > Horde2 mcr.hd run function mcr:horde_died_2
execute if score #hlive mcr.v matches 1 if score Horde3 mcr.d > Horde3 mcr.hd run function mcr:horde_died_3
execute if score #hlive mcr.v matches 1 if score Horde4 mcr.d > Horde4 mcr.hd run function mcr:horde_died_4
execute if score #hlive mcr.v matches 1 if score Horde5 mcr.d > Horde5 mcr.hd run function mcr:horde_died_5
execute if score #hlive mcr.v matches 1 if score Horde6 mcr.d > Horde6 mcr.hd run function mcr:horde_died_6
execute if score #hlive mcr.v matches 1 if score Horde7 mcr.d > Horde7 mcr.hd run function mcr:horde_died_7
execute if score #hlive mcr.v matches 1 if score Horde8 mcr.d > Horde8 mcr.hd run function mcr:horde_died_8
execute if score #hlive mcr.v matches 1 if score Horde9 mcr.d > Horde9 mcr.hd run function mcr:horde_died_9
execute if score #hlive mcr.v matches 1 if score Horde10 mcr.d > Horde10 mcr.hd run function mcr:horde_died_10
