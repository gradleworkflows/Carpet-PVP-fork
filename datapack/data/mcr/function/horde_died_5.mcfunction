scoreboard players set Horde5 mcr.hx 1
execute if entity @a[name=Horde5] run player Horde5 disconnect
scoreboard players operation Horde5 mcr.hd = Horde5 mcr.d
scoreboard players add #hkill mcr.v 1
scoreboard players operation #hrem mcr.v = #hn mcr.cfg
scoreboard players operation #hrem mcr.v -= #hkill mcr.v
tellraw @a [{"text":"Enemy 5 down. ","color":"green"},{"score":{"name":"#hrem","objective":"mcr.v"},"color":"white"},{"text":" left.","color":"green"}]
execute if score #hkill mcr.v >= #hn mcr.cfg run function mcr:horde_won
