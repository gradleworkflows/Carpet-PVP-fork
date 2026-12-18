scoreboard players set #prepon mcr.v 0
scoreboard players set #horde mcr.cfg 0
scoreboard players set #hlive mcr.v 0
schedule clear mcr:horde_round
schedule clear mcr:horde_count
schedule clear mcr:horde_setup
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
tag @a remove mcr_h
effect clear @a[tag=mcr_me] resistance
tellraw @a {"text":"Big arena fights stopped. The arena is left as it is (run mcr:big_restore to repair it).","color":"yellow"}
schedule function mcr:horde_purge_a 10t
schedule function mcr:horde_purge_b 60t
