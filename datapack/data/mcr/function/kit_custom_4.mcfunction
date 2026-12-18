execute unless data storage mcr:kc4 x run return run tellraw @a {"text":"Custom kit 4 has no chest yet (mcr:kitchest_set_4).","color":"red"}
data modify storage mcr:r kitname set value "Custom kit 4"
scoreboard players set #maxed mcr.v 0
function mcr:kit_custom_m with storage mcr:kc4
