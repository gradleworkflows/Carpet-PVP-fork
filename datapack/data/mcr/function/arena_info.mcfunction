execute unless score #c1 mcr.cfg matches 1 run return run tellraw @s {"text":"Set both corners first (mcr:arena_c1 and mcr:arena_c2).","color":"red"}
execute unless score #c2 mcr.cfg matches 1 run return run tellraw @s {"text":"Set both corners first (mcr:arena_c1 and mcr:arena_c2).","color":"red"}
function mcr:bounds
tellraw @s [{"text":"Arena x ","color":"yellow"},{"score":{"name":"#x0","objective":"mcr.v"}},{"text":" to "},{"score":{"name":"#x9","objective":"mcr.v"}},{"text":", z "},{"score":{"name":"#z0","objective":"mcr.v"}},{"text":" to "},{"score":{"name":"#z9","objective":"mcr.v"}},{"text":", floor at y "},{"score":{"name":"#y0","objective":"mcr.v"}},{"text":" (marker feet height)."}]
