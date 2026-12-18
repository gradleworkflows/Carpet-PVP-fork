execute unless data storage mcr:kc1 x run return run tellraw @a {"text":"Custom kit 1 has no chest yet (mcr:kitchest_set_1).","color":"red"}
data modify storage mcr:r kitname set value "Custom kit 1"
scoreboard players set #maxed mcr.v 0
function mcr:kit_custom_m with storage mcr:kc1
