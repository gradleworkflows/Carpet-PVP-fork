execute unless data storage mcr:kc2 x run return run tellraw @a {"text":"Custom kit 2 has no chest yet (mcr:kitchest_set_2).","color":"red"}
data modify storage mcr:r kitname set value "Custom kit 2"
scoreboard players set #maxed mcr.v 0
function mcr:kit_custom_m with storage mcr:kc2
