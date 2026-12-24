scoreboard players set Horde8 mcr.hx 0
tag Horde8 add mcr_h
bot option Horde8 targetbots false
player Horde8 faction join mcr_horde
scoreboard players operation Horde8 mcr.hd = Horde8 mcr.d
data modify storage mcr:h n set value "Horde8"
scoreboard players operation #hk mcr.v = #hkit mcr.cfg
execute if score #hkit mcr.cfg matches 3 run scoreboard players set #hk mcr.v 4
execute if score #hk mcr.v matches 0 run function mcr:horde_k_xbow with storage mcr:h
execute if score #hk mcr.v matches 1 run function mcr:horde_k_mace with storage mcr:h
execute if score #hk mcr.v matches 2 run function mcr:horde_k_sword with storage mcr:h
execute if score #hk mcr.v matches 5 run function mcr:horde_k_sword with storage mcr:h
execute if score #hk mcr.v matches 5 run function mcr:horde_webs with storage mcr:h
execute if score #hk mcr.v matches 4 run function mcr:horde_k_hexer with storage mcr:h
