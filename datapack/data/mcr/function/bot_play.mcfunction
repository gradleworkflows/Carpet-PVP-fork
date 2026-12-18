execute store result score @s mcr.t run random value 0..3
scoreboard players operation @s mcr.t > #elo mcr.v
scoreboard players operation @s mcr.t < #ehi mcr.v
scoreboard players set @s mcr.w -1
execute if score @s mcr.t matches ..1 store result score @s mcr.r run random value 1..100
execute if score @s mcr.t matches ..1 if score @s mcr.r matches ..45 store result score @s mcr.w run random value 0..6
bot option DummyOutput combatstyle mace
bot option DummyOutput prefersword false
bot option DummyOutput mace.aerial false
bot option DummyOutput mace.windcharge true
bot option DummyOutput mace.chain true
bot option DummyOutput mace.elytra true
bot option DummyOutput mace.rocket true
bot option DummyOutput mace.pearl true
bot option DummyOutput sword.macedefense true
scoreboard players set #strat dummy.cfg 0
bot option DummyOutput reactiondelay 5
bot option DummyOutput pingticks 2
bot option DummyOutput retreathealth 0
bot option DummyOutput targetrange 64
execute if score @s mcr.t matches 0 run function mcr:tier_0
execute if score @s mcr.t matches 1 run function mcr:tier_1
execute if score @s mcr.t matches 2 run function mcr:tier_2
execute if score @s mcr.t matches 3 run function mcr:tier_3
execute if score @s mcr.ar matches 1 run function mcr:style_sword
execute if score @s mcr.ar matches 2 run scoreboard players set #strat dummy.cfg 1
execute if score @s mcr.ar matches 3 run function mcr:style_aerial
execute if score @s mcr.ar matches 4 run function mcr:style_xbow
execute if score @s mcr.ar matches 5 run function mcr:style_hex
execute if score @s mcr.wc matches 0 run bot option DummyOutput mace.windcharge false
execute if score @s mcr.ely matches 0 run function mcr:no_elytra
execute if score @s mcr.fw matches 0 run bot option DummyOutput mace.rocket false
execute if score @s mcr.prl matches 0 run bot option DummyOutput mace.pearl false
execute if score @s mcr.shd matches 1 run bot option DummyOutput shieldplay true
execute if score @s mcr.shd matches 1 run bot option DummyOutput autoshield true
execute if score @s mcr.shd matches 0 run bot option DummyOutput shieldplay false
execute if score @s mcr.shd matches 0 run bot option DummyOutput autoshield false
execute if score @s mcr.w matches 0 run bot option DummyOutput reactiondelay 14
execute if score @s mcr.w matches 1 run bot option DummyOutput misschance 30
execute if score @s mcr.w matches 2 run bot option DummyOutput mistakechance 35
execute if score @s mcr.w matches 3 run function mcr:no_elytra
execute if score @s mcr.w matches 4 run function mcr:no_wind
execute if score @s mcr.w matches 5 run bot option DummyOutput sword.macedefense false
execute if score @s mcr.w matches 6 run bot option DummyOutput mace.pearl false
