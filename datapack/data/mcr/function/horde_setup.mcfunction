function mcr:quiet_on
execute if score #hn mcr.cfg matches 1.. if entity @a[name=Horde1] run function mcr:horde_one_1
execute if score #hn mcr.cfg matches 2.. if entity @a[name=Horde2] run function mcr:horde_one_2
execute if score #hn mcr.cfg matches 3.. if entity @a[name=Horde3] run function mcr:horde_one_3
execute if score #hn mcr.cfg matches 4.. if entity @a[name=Horde4] run function mcr:horde_one_4
execute if score #hn mcr.cfg matches 5.. if entity @a[name=Horde5] run function mcr:horde_one_5
execute if score #hn mcr.cfg matches 6.. if entity @a[name=Horde6] run function mcr:horde_one_6
execute if score #hn mcr.cfg matches 7.. if entity @a[name=Horde7] run function mcr:horde_one_7
execute if score #hn mcr.cfg matches 8.. if entity @a[name=Horde8] run function mcr:horde_one_8
execute if score #hn mcr.cfg matches 9.. if entity @a[name=Horde9] run function mcr:horde_one_9
execute if score #hn mcr.cfg matches 10.. if entity @a[name=Horde10] run function mcr:horde_one_10
execute store result score #hact mcr.v if entity @a[tag=mcr_h]
execute if score #hact mcr.v matches 0 run tellraw @a {"text":"No enemy spawned. Press Next round to try again.","color":"red"}
execute as @a[tag=mcr_h] at @s run tp @s ~ ~ ~ facing entity @a[tag=mcr_me,limit=1] eyes
scoreboard players operation #left mcr.v = #prep mcr.cfg
scoreboard players set #prepon mcr.v 1
function mcr:horde_count
