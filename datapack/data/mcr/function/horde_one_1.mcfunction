scoreboard players set Horde1 mcr.hx 0
tag Horde1 add mcr_h
bot option Horde1 targetbots false
player Horde1 faction join mcr_horde
scoreboard players operation Horde1 mcr.hd = Horde1 mcr.d
data modify storage mcr:h n set value "Horde1"
scoreboard players operation #hk mcr.v = #hkit mcr.cfg
execute if score #hkit mcr.cfg matches 3 run scoreboard players set #hk mcr.v 0
execute if score #hk mcr.v matches 0 run function mcr:horde_k_xbow with storage mcr:h
execute if score #hk mcr.v matches 1 run function mcr:horde_k_mace with storage mcr:h
execute if score #hk mcr.v matches 2 run function mcr:horde_k_sword with storage mcr:h
execute if score #hk mcr.v matches 5 run function mcr:horde_k_sword with storage mcr:h
execute if score #hk mcr.v matches 5 run function mcr:horde_webs with storage mcr:h
execute if score #hk mcr.v matches 4 run function mcr:horde_k_hexer with storage mcr:h
