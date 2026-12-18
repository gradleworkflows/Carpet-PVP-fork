clear @s
data modify storage mcr:k m set value "netherite"
execute if score @s mcr.mat matches 0 run data modify storage mcr:k m set value "diamond"
execute if score @s mcr.q matches 0 run data modify storage mcr:k a set value "enchantments={protection:4,unbreaking:3,mending:1}"
execute if score @s mcr.q matches 1 run data modify storage mcr:k a set value "enchantments={protection:3,unbreaking:2}"
execute if score @s mcr.q matches 2 run data modify storage mcr:k a set value "enchantments={protection:2}"
execute if score @s mcr.q matches 3 run data modify storage mcr:k a set value "damage=0"
execute if score @s mcr.q matches 0 run data modify storage mcr:k w set value "enchantments={density:5,wind_burst:3,unbreaking:3,mending:1}"
execute if score @s mcr.q matches 1 run data modify storage mcr:k w set value "enchantments={density:4,wind_burst:2,unbreaking:2}"
execute if score @s mcr.q matches 2 run data modify storage mcr:k w set value "enchantments={density:3,wind_burst:1}"
execute if score @s mcr.q matches 3 run data modify storage mcr:k w set value "damage=0"
execute if score @s mcr.q matches 0 run data modify storage mcr:k s set value "enchantments={sharpness:5,sweeping_edge:3,fire_aspect:2,unbreaking:3,mending:1}"
execute if score @s mcr.q matches 1 run data modify storage mcr:k s set value "enchantments={sharpness:4,unbreaking:2}"
execute if score @s mcr.q matches 2 run data modify storage mcr:k s set value "enchantments={sharpness:2}"
execute if score @s mcr.q matches 3 run data modify storage mcr:k s set value "damage=0"
execute if score @s mcr.q matches 0 run data modify storage mcr:k x set value "enchantments={sharpness:5,efficiency:5,unbreaking:3,mending:1}"
execute if score @s mcr.q matches 1 run data modify storage mcr:k x set value "enchantments={sharpness:4,efficiency:3}"
execute if score @s mcr.q matches 2 run data modify storage mcr:k x set value "enchantments={sharpness:2}"
execute if score @s mcr.q matches 3 run data modify storage mcr:k x set value "damage=0"
execute if score @s mcr.q matches 0 run data modify storage mcr:k h set value "enchantments={unbreaking:3,mending:1}"
execute if score @s mcr.q matches 1 run data modify storage mcr:k h set value "enchantments={unbreaking:2}"
execute if score @s mcr.q matches 2 run data modify storage mcr:k h set value "damage=0"
execute if score @s mcr.q matches 3 run data modify storage mcr:k h set value "damage=0"
execute if score @s mcr.q matches 0 run data modify storage mcr:k e set value "enchantments={unbreaking:3,mending:1}"
execute if score @s mcr.q matches 1 run data modify storage mcr:k e set value "enchantments={unbreaking:2}"
execute if score @s mcr.q matches 2 run data modify storage mcr:k e set value "damage=0"
execute if score @s mcr.q matches 3 run data modify storage mcr:k e set value "damage=0"
function mcr:give_core with storage mcr:k
execute if score @s mcr.shd matches 1 run function mcr:give_shield with storage mcr:k
execute if score @s mcr.ely matches 1 run function mcr:give_elytra with storage mcr:k
execute if score @s mcr.axe matches 1 run function mcr:give_axe with storage mcr:k
execute if score @s mcr.wc matches 1 run function mcr:give_wind with storage mcr:k
execute if score @s mcr.prl matches 1 run function mcr:give_pearl with storage mcr:k
execute if score @s mcr.fw matches 1 run function mcr:give_fw with storage mcr:k
execute if score @s mcr.gap matches 1 run function mcr:give_gap8 with storage mcr:k
execute if score @s mcr.gap matches 2 run function mcr:give_gap16 with storage mcr:k
execute if score @s mcr.gap matches 3 run function mcr:give_gap32 with storage mcr:k
execute if score @s mcr.tot matches 1.. run item replace entity @s inventory.24 with totem_of_undying
execute if score @s mcr.tot matches 2.. run item replace entity @s inventory.25 with totem_of_undying
execute if score @s mcr.tot matches 3.. run item replace entity @s inventory.26 with totem_of_undying
execute if score @s mcr.tot matches 1.. run item replace entity @s weapon.offhand with totem_of_undying
