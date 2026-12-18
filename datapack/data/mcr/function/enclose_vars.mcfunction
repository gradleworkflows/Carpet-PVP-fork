function mcr:bounds
scoreboard players operation #xa mcr.v = #x0 mcr.v
scoreboard players remove #xa mcr.v 1
scoreboard players operation #xb mcr.v = #x9 mcr.v
scoreboard players add #xb mcr.v 1
scoreboard players operation #za mcr.v = #z0 mcr.v
scoreboard players remove #za mcr.v 1
scoreboard players operation #zb mcr.v = #z9 mcr.v
scoreboard players add #zb mcr.v 1
scoreboard players operation #yc mcr.v = #y0 mcr.v
scoreboard players operation #yc mcr.v += #h mcr.cfg
scoreboard players operation #yt mcr.v = #yc mcr.v
scoreboard players remove #yt mcr.v 1
execute store result storage mcr:e xa int 1 run scoreboard players get #xa mcr.v
execute store result storage mcr:e xb int 1 run scoreboard players get #xb mcr.v
execute store result storage mcr:e za int 1 run scoreboard players get #za mcr.v
execute store result storage mcr:e zb int 1 run scoreboard players get #zb mcr.v
execute store result storage mcr:e yc int 1 run scoreboard players get #yc mcr.v
execute store result storage mcr:e yt int 1 run scoreboard players get #yt mcr.v
execute store result storage mcr:e y0 int 1 run scoreboard players get #y0 mcr.v
