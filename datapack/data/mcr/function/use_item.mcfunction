scoreboard players set @s mcr.use 0
execute if items entity @s weapon.mainhand *[custom_data~{mcr_item:"round"}] run function mcr:round
execute if items entity @s weapon.mainhand *[custom_data~{mcr_item:"stop"}] run function mcr:stop
execute if items entity @s weapon.mainhand *[custom_data~{mcr_item:"reset"}] run function mcr:score_reset
execute if items entity @s weapon.mainhand *[custom_data~{mcr_item:"lobby"}] run function mcr:to_lobby
execute if items entity @s weapon.mainhand *[custom_data~{mcr_item:"menu"}] run function mcr:menu
