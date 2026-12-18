scoreboard objectives add mcr.v dummy
scoreboard objectives add mcr.cfg dummy
scoreboard objectives add mcr.d deathCount
scoreboard objectives add mcr.menu trigger
scoreboard objectives add mcr.score dummy {"text":"Score","color":"gold"}
scoreboard objectives add mcr.r dummy
scoreboard objectives add mcr.mat dummy
scoreboard objectives add mcr.q dummy
scoreboard objectives add mcr.wc dummy
scoreboard objectives add mcr.fw dummy
scoreboard objectives add mcr.ely dummy
scoreboard objectives add mcr.prl dummy
scoreboard objectives add mcr.shd dummy
scoreboard objectives add mcr.axe dummy
scoreboard objectives add mcr.tot dummy
scoreboard objectives add mcr.gap dummy
scoreboard objectives add mcr.t dummy
scoreboard objectives add mcr.w dummy
scoreboard objectives add mcr.ar dummy
scoreboard objectives add mcr.mace dummy
scoreboard objectives add mcr.hd dummy
scoreboard objectives add mcr.hx dummy
scoreboard objectives add mcr.use minecraft.used:minecraft.carrot_on_a_stick
execute unless score #init mcr.cfg matches 1 run function mcr:defaults
execute unless score #h mcr.cfg matches 1.. run function mcr:defaults2
function mcr:layout_fixed
execute unless score #prep mcr.cfg matches 1.. run scoreboard players set #prep mcr.cfg 15
execute unless score #kitmode mcr.cfg matches 0.. run scoreboard players set #kitmode mcr.cfg 0
execute unless data storage mcr:layout mace run function mcr:layout_default
execute unless data storage mcr:kitdb list run data modify storage mcr:kitdb list set value []
execute unless score #kid mcr.cfg matches 0.. run scoreboard players set #kid mcr.cfg 0
execute unless score #restock mcr.cfg matches 0..1 run scoreboard players set #restock mcr.cfg 1
execute unless score #bstyle mcr.cfg matches 0..4 run scoreboard players set #bstyle mcr.cfg 0
execute unless score #safeboom mcr.cfg matches 0..1 run scoreboard players set #safeboom mcr.cfg 1
execute unless score #hn mcr.cfg matches 1..10 run scoreboard players set #hn mcr.cfg 3
execute unless score #hkit mcr.cfg matches 0..4 run scoreboard players set #hkit mcr.cfg 0
scoreboard players set #bigbusy mcr.v 0
execute unless score #arena mcr.cfg matches 0..1 run scoreboard players set #arena mcr.cfg 0
scoreboard players set #prepon mcr.v 0
