scoreboard players set Horde10 mcr.hx 1
execute if entity @a[name=Horde10] run player Horde10 disconnect
scoreboard players operation Horde10 mcr.hd = Horde10 mcr.d
scoreboard players add #hkill mcr.v 1
scoreboard players operation #hrem mcr.v = #hact mcr.v
scoreboard players operation #hrem mcr.v -= #hkill mcr.v
tellraw @a [{"text":"Enemy 10 down. ","color":"green"},{"score":{"name":"#hrem","objective":"mcr.v"},"color":"white"},{"text":" left.","color":"green"}]
execute if score #hkill mcr.v >= #hact mcr.v run function mcr:horde_won
