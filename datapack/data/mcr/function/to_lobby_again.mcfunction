execute if entity @e[type=marker,tag=mcr_lobby] run return run function mcr:to_lobby_go
execute unless data storage mcr:lobby x run return 0
function mcr:to_lobby_m with storage mcr:lobby
