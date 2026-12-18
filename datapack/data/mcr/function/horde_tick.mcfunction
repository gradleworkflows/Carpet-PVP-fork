scoreboard players add @a mcr.d 0
scoreboard players enable @a mcr.menu
execute as @a[scores={mcr.menu=1..}] run function mcr:trigger_handle
execute as @a[scores={mcr.use=1..}] run function mcr:use_item
execute if score #prepon mcr.v matches 1 run function mcr:horde_leash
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
