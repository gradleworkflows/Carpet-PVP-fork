function mcr:quiet_on
execute unless entity @a[name=DummyOutput] run return run tellraw @a {"text":"DummyOutput is not in the world. Spawn it with /bot spawn DummyOutput mace expert and run mcr:round again.","color":"red"}
scoreboard players operation #elo mcr.v = #lo mcr.cfg
scoreboard players operation #ehi mcr.v = #hi mcr.cfg
execute if score #kitmode mcr.cfg matches 110..111 run scoreboard players set #elo mcr.v 0
execute if score #kitmode mcr.cfg matches 110..111 run scoreboard players set #ehi mcr.v 1
execute if score #kitmode mcr.cfg matches 0 as @a[name=DummyOutput,limit=1] run function mcr:roll_bot
execute unless score #kitmode mcr.cfg matches 0 as @a[name=DummyOutput,limit=1] run function mcr:bot_fixed
function mcr:place
function mcr:announce
bot option DummyOutput combat false
effect give @a[name=DummyOutput,limit=1] slowness infinite 255 true
effect give @a resistance infinite 4 true
title @a title [{"text":"Round ","color":"gold"},{"score":{"name":"#round","objective":"mcr.v"},"color":"gold"}]
scoreboard players operation #left mcr.v = #prep mcr.cfg
scoreboard players set #prepon mcr.v 1
function mcr:count
