execute unless score #c1 mcr.cfg matches 1 run return 0
execute unless score #c2 mcr.cfg matches 1 run return 0
function mcr:enclose_vars
scoreboard players set #two mcr.v 2
scoreboard players operation #xm mcr.v = #xa mcr.v
scoreboard players operation #xm mcr.v += #xb mcr.v
scoreboard players operation #xm mcr.v /= #two mcr.v
scoreboard players operation #xn mcr.v = #xm mcr.v
scoreboard players add #xn mcr.v 1
scoreboard players operation #zm mcr.v = #za mcr.v
scoreboard players operation #zm mcr.v += #zb mcr.v
scoreboard players operation #zm mcr.v /= #two mcr.v
scoreboard players operation #zn mcr.v = #zm mcr.v
scoreboard players add #zn mcr.v 1
scoreboard players operation #dx mcr.v = #xb mcr.v
scoreboard players operation #dx mcr.v -= #xa mcr.v
scoreboard players add #dx mcr.v 1
scoreboard players operation #dz mcr.v = #zb mcr.v
scoreboard players operation #dz mcr.v -= #za mcr.v
scoreboard players add #dz mcr.v 1
scoreboard players operation #dy mcr.v = #yc mcr.v
scoreboard players operation #dy mcr.v -= #y0 mcr.v
scoreboard players add #dy mcr.v 2
execute store result storage mcr:e xm int 1 run scoreboard players get #xm mcr.v
execute store result storage mcr:e xn int 1 run scoreboard players get #xn mcr.v
execute store result storage mcr:e zm int 1 run scoreboard players get #zm mcr.v
execute store result storage mcr:e zn int 1 run scoreboard players get #zn mcr.v
execute store result storage mcr:e dx int 1 run scoreboard players get #dx mcr.v
execute store result storage mcr:e dy int 1 run scoreboard players get #dy mcr.v
execute store result storage mcr:e dz int 1 run scoreboard players get #dz mcr.v
scoreboard players operation #cy mcr.v = #y0 mcr.v
function mcr:unbarrier_loop
tellraw @a {"text":"Barrier blocks removed from the arena box.","color":"green"}
