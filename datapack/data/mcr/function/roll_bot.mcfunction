function mcr:roll_kit
execute store result score @s mcr.r run random value 1..100
scoreboard players set @s mcr.ar 3
execute if score @s mcr.r matches ..85 run scoreboard players set @s mcr.ar 2
execute if score @s mcr.r matches ..70 run scoreboard players set @s mcr.ar 1
execute if score @s mcr.r matches ..45 run scoreboard players set @s mcr.ar 0
execute if score @s mcr.ar matches 3 run scoreboard players set @s mcr.ely 1
execute if score @s mcr.ar matches 3 run scoreboard players set @s mcr.fw 1
execute if score @s mcr.ar matches 3 run scoreboard players set @s mcr.wc 1
execute if score @s mcr.ar matches 1 run scoreboard players set @s mcr.shd 1
execute if data storage mcr:layout_default mace run data modify storage mcr:k mace set from storage mcr:layout_default mace
execute if data storage mcr:layout_default sword run data modify storage mcr:k sword set from storage mcr:layout_default sword
execute if data storage mcr:layout_default wind run data modify storage mcr:k wind set from storage mcr:layout_default wind
execute if data storage mcr:layout_default axe run data modify storage mcr:k axe set from storage mcr:layout_default axe
execute if data storage mcr:layout_default pearl run data modify storage mcr:k pearl set from storage mcr:layout_default pearl
execute if data storage mcr:layout_default fw run data modify storage mcr:k fw set from storage mcr:layout_default fw
execute if data storage mcr:layout_default gap run data modify storage mcr:k gap set from storage mcr:layout_default gap
execute if data storage mcr:layout_default elytra run data modify storage mcr:k elytra set from storage mcr:layout_default elytra
function mcr:give_kit
execute unless score #bstyle mcr.cfg matches 0 as @s run function mcr:bstyle_apply
function mcr:bot_play
function mcr:describe_bot
