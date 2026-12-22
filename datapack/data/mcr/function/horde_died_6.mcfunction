scoreboard players set Horde6 mcr.hx 1
execute if entity @a[name=Horde6] run player Horde6 disconnect
scoreboard players operation Horde6 mcr.hd = Horde6 mcr.d
scoreboard players add #hkill mcr.v 1
scoreboard players operation #hrem mcr.v = #hact mcr.v
scoreboard players operation #hrem mcr.v -= #hkill mcr.v
tellraw @a [{"text":"Enemy 6 down. ","color":"green"},{"score":{"name":"#hrem","objective":"mcr.v"},"color":"white"},{"text":" left.","color":"green"}]
execute if score #hkill mcr.v >= #hact mcr.v run function mcr:horde_won
