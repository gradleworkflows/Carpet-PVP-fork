function mcr:kit_fixed
execute if items entity @s weapon.offhand minecraft:shield run function mcr:bot_shield_move
execute if score #restock mcr.cfg matches 0 run function mcr:bot_unpack
execute if score #restock mcr.cfg matches 0 run bot option DummyOutput restock false
execute unless score #restock mcr.cfg matches 0 run bot option DummyOutput restock true
function mcr:scan_gear
execute store result score @s mcr.r run random value 1..100
scoreboard players set @s mcr.ar 3
execute if score @s mcr.r matches ..85 run scoreboard players set @s mcr.ar 2
execute if score @s mcr.r matches ..70 run scoreboard players set @s mcr.ar 1
execute if score @s mcr.r matches ..45 run scoreboard players set @s mcr.ar 0
execute if score @s mcr.mace matches 0 run scoreboard players set @s mcr.ar 1
execute if score @s mcr.ar matches 3 unless score @s mcr.ely matches 1 run scoreboard players set @s mcr.ar 0
execute if score @s mcr.ar matches 3 unless score @s mcr.fw matches 1 run scoreboard players set @s mcr.ar 0
execute unless score #bstyle mcr.cfg matches 0 as @s run function mcr:bstyle_apply
function mcr:bot_play
function mcr:describe_bot
