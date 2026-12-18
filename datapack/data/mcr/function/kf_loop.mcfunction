execute unless data storage mcr:kt list[0] run return 0
data modify storage mcr:kt cur set from storage mcr:kt list[0]
function mcr:kf_give with storage mcr:kt cur
data remove storage mcr:kt list[0]
function mcr:kf_loop
