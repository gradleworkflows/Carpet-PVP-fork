scoreboard players set #hlive mcr.v 0
scoreboard players operation @s mcr.hd = @s mcr.d
scoreboard players add Bot mcr.score 1
tellraw @a {"text":"The horde won this round.","color":"red"}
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
schedule function mcr:horde_purge_a 10t
schedule function mcr:horde_purge_b 60t
execute if score #ft mcr.cfg matches 1.. if score Bot mcr.score >= #ft mcr.cfg run return run function mcr:match_lost
execute if score #auto mcr.cfg matches 1 run function mcr:queue
