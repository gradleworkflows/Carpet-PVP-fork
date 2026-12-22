scoreboard players set Horde9 mcr.hx 1
execute if entity @a[name=Horde9] run player Horde9 disconnect
scoreboard players operation Horde9 mcr.hd = Horde9 mcr.d
scoreboard players add #hkill mcr.v 1
scoreboard players operation #hrem mcr.v = #hact mcr.v
scoreboard players operation #hrem mcr.v -= #hkill mcr.v
tellraw @a [{"text":"Enemy 9 down. ","color":"green"},{"score":{"name":"#hrem","objective":"mcr.v"},"color":"white"},{"text":" left.","color":"green"}]
execute if score #hkill mcr.v >= #hact mcr.v run function mcr:horde_won
