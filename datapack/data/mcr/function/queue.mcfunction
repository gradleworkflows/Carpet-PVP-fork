scoreboard players operation #q mcr.v = #delay mcr.cfg
execute store result storage mcr:q ticks int 1 run scoreboard players get #q mcr.v
function mcr:queue_m with storage mcr:q
