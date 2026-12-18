execute if score #hn mcr.cfg matches 1.. at @e[type=marker,tag=mcr_bigc,limit=1] positioned ~95 ~1 ~0 run bot spawn Horde1 mace expert
execute if score #hn mcr.cfg matches 2.. at @e[type=marker,tag=mcr_bigc,limit=1] positioned ~-95 ~1 ~0 run bot spawn Horde2 mace expert
execute if score #hn mcr.cfg matches 3.. at @e[type=marker,tag=mcr_bigc,limit=1] positioned ~29 ~1 ~49 run bot spawn Horde3 mace expert
execute if score #hn mcr.cfg matches 4.. at @e[type=marker,tag=mcr_bigc,limit=1] positioned ~-29 ~1 ~-49 run bot spawn Horde4 mace expert
execute if score #hn mcr.cfg matches 5.. at @e[type=marker,tag=mcr_bigc,limit=1] positioned ~77 ~1 ~31 run bot spawn Horde5 mace expert
execute if score #hn mcr.cfg matches 6.. at @e[type=marker,tag=mcr_bigc,limit=1] positioned ~-77 ~1 ~-31 run bot spawn Horde6 mace expert
execute if score #hn mcr.cfg matches 7.. at @e[type=marker,tag=mcr_bigc,limit=1] positioned ~-29 ~1 ~49 run bot spawn Horde7 mace expert
execute if score #hn mcr.cfg matches 8.. at @e[type=marker,tag=mcr_bigc,limit=1] positioned ~29 ~1 ~-49 run bot spawn Horde8 mace expert
execute if score #hn mcr.cfg matches 9.. at @e[type=marker,tag=mcr_bigc,limit=1] positioned ~-77 ~1 ~31 run bot spawn Horde9 mace expert
execute if score #hn mcr.cfg matches 10.. at @e[type=marker,tag=mcr_bigc,limit=1] positioned ~77 ~1 ~-31 run bot spawn Horde10 mace expert
scoreboard players set #hpend mcr.v 0
schedule function mcr:horde_setup 40t
