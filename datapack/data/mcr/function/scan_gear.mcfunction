scoreboard players set @s mcr.wc 0
scoreboard players set @s mcr.ely 0
scoreboard players set @s mcr.fw 0
scoreboard players set @s mcr.prl 0
scoreboard players set @s mcr.shd 0
scoreboard players set @s mcr.mace 0
execute if items entity @s container.* minecraft:wind_charge run scoreboard players set @s mcr.wc 1
execute if items entity @s container.* minecraft:elytra run scoreboard players set @s mcr.ely 1
execute if items entity @s armor.chest minecraft:elytra run scoreboard players set @s mcr.ely 1
execute if items entity @s container.* minecraft:firework_rocket run scoreboard players set @s mcr.fw 1
execute if items entity @s container.* minecraft:ender_pearl run scoreboard players set @s mcr.prl 1
execute if items entity @s container.* minecraft:shield run scoreboard players set @s mcr.shd 1
execute if items entity @s weapon.offhand minecraft:shield run scoreboard players set @s mcr.shd 1
execute if items entity @s container.* minecraft:mace run scoreboard players set @s mcr.mace 1
