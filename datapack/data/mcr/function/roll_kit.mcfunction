execute store result score @s mcr.r run random value 1..100
scoreboard players set @s mcr.mat 1
execute if score @s mcr.r matches ..40 run scoreboard players set @s mcr.mat 0
execute store result score @s mcr.r run random value 1..100
scoreboard players set @s mcr.q 3
execute if score @s mcr.r matches ..92 run scoreboard players set @s mcr.q 2
execute if score @s mcr.r matches ..75 run scoreboard players set @s mcr.q 1
execute if score @s mcr.r matches ..50 run scoreboard players set @s mcr.q 0
execute store result score @s mcr.r run random value 1..100
scoreboard players set @s mcr.wc 0
execute if score @s mcr.r matches ..80 run scoreboard players set @s mcr.wc 1
execute store result score @s mcr.r run random value 1..100
scoreboard players set @s mcr.ely 0
execute if score @s mcr.r matches ..70 run scoreboard players set @s mcr.ely 1
execute store result score @s mcr.r run random value 1..100
scoreboard players set @s mcr.fw 0
execute if score @s mcr.r matches ..75 run scoreboard players set @s mcr.fw 1
execute store result score @s mcr.r run random value 1..100
scoreboard players set @s mcr.prl 0
execute if score @s mcr.r matches ..80 run scoreboard players set @s mcr.prl 1
execute store result score @s mcr.r run random value 1..100
scoreboard players set @s mcr.shd 0
execute if score @s mcr.r matches ..85 run scoreboard players set @s mcr.shd 1
execute store result score @s mcr.r run random value 1..100
scoreboard players set @s mcr.axe 0
execute if score @s mcr.r matches ..50 run scoreboard players set @s mcr.axe 1
execute store result score @s mcr.tot run random value 0..3
execute store result score @s mcr.gap run random value 0..3
