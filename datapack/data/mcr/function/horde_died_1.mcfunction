scoreboard players set Horde1 mcr.hx 1
execute if entity @a[name=Horde1] run player Horde1 disconnect
scoreboard players operation Horde1 mcr.hd = Horde1 mcr.d
scoreboard players add #hkill mcr.v 1
scoreboard players operation #hrem mcr.v = #hact mcr.v
scoreboard players operation #hrem mcr.v -= #hkill mcr.v
tellraw @a [{"text":"Enemy 1 down. ","color":"green"},{"score":{"name":"#hrem","objective":"mcr.v"},"color":"white"},{"text":" left.","color":"green"}]
execute if score #hkill mcr.v >= #hact mcr.v run function mcr:horde_won
