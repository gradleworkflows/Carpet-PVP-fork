scoreboard players set #prepon mcr.v 0
scoreboard players set #horde mcr.cfg 0
scoreboard players set #hlive mcr.v 0
schedule clear mcr:horde_round
schedule clear mcr:horde_count
schedule clear mcr:horde_setup
execute if entity @a[name=Horde1] run player Horde1 kill
execute if entity @a[name=Horde2] run player Horde2 kill
execute if entity @a[name=Horde3] run player Horde3 kill
execute if entity @a[name=Horde4] run player Horde4 kill
execute if entity @a[name=Horde5] run player Horde5 kill
execute if entity @a[name=Horde6] run player Horde6 kill
execute if entity @a[name=Horde7] run player Horde7 kill
execute if entity @a[name=Horde8] run player Horde8 kill
execute if entity @a[name=Horde9] run player Horde9 kill
execute if entity @a[name=Horde10] run player Horde10 kill
tag @a remove mcr_h
effect clear @a[tag=mcr_me] resistance
tellraw @a {"text":"Big arena fights stopped. The arena is left as it is (run mcr:big_restore to repair it).","color":"yellow"}
