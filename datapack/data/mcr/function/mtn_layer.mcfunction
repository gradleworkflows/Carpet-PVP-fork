scoreboard players operation #half mcr.v = #k mcr.v
scoreboard players operation #half mcr.v /= #c2 mcr.v
scoreboard players operation #din mcr.v = #half mcr.v
scoreboard players add #din mcr.v 1
scoreboard players set #dout mcr.v 40
scoreboard players operation #dout mcr.v -= #k mcr.v
scoreboard players operation #yy mcr.v = #y0 mcr.v
scoreboard players operation #yy mcr.v += #k mcr.v
scoreboard players operation #zlo mcr.v = #z0 mcr.v
scoreboard players operation #zlo mcr.v -= #dout mcr.v
scoreboard players operation #zhi mcr.v = #z9 mcr.v
scoreboard players operation #zhi mcr.v += #dout mcr.v
scoreboard players operation #xlo mcr.v = #x0 mcr.v
scoreboard players operation #xlo mcr.v -= #dout mcr.v
scoreboard players operation #xhi mcr.v = #x9 mcr.v
scoreboard players operation #xhi mcr.v += #dout mcr.v
scoreboard players operation #wa mcr.v = #x0 mcr.v
scoreboard players operation #wa mcr.v -= #dout mcr.v
scoreboard players operation #wb mcr.v = #x0 mcr.v
scoreboard players operation #wb mcr.v -= #din mcr.v
scoreboard players operation #ea mcr.v = #x9 mcr.v
scoreboard players operation #ea mcr.v += #din mcr.v
scoreboard players operation #eb mcr.v = #x9 mcr.v
scoreboard players operation #eb mcr.v += #dout mcr.v
scoreboard players operation #na mcr.v = #z0 mcr.v
scoreboard players operation #na mcr.v -= #dout mcr.v
scoreboard players operation #nb mcr.v = #z0 mcr.v
scoreboard players operation #nb mcr.v -= #din mcr.v
scoreboard players operation #sa mcr.v = #z9 mcr.v
scoreboard players operation #sa mcr.v += #din mcr.v
scoreboard players operation #sb mcr.v = #z9 mcr.v
scoreboard players operation #sb mcr.v += #dout mcr.v
execute store result storage mcr:m wa int 1 run scoreboard players get #wa mcr.v
execute store result storage mcr:m wb int 1 run scoreboard players get #wb mcr.v
execute store result storage mcr:m ea int 1 run scoreboard players get #ea mcr.v
execute store result storage mcr:m eb int 1 run scoreboard players get #eb mcr.v
execute store result storage mcr:m na int 1 run scoreboard players get #na mcr.v
execute store result storage mcr:m nb int 1 run scoreboard players get #nb mcr.v
execute store result storage mcr:m sa int 1 run scoreboard players get #sa mcr.v
execute store result storage mcr:m sb int 1 run scoreboard players get #sb mcr.v
execute store result storage mcr:m xlo int 1 run scoreboard players get #xlo mcr.v
execute store result storage mcr:m xhi int 1 run scoreboard players get #xhi mcr.v
execute store result storage mcr:m zlo int 1 run scoreboard players get #zlo mcr.v
execute store result storage mcr:m zhi int 1 run scoreboard players get #zhi mcr.v
execute store result storage mcr:m y int 1 run scoreboard players get #yy mcr.v
data modify storage mcr:m blk set value "snow_block"
execute if score #k mcr.v matches ..21 run data modify storage mcr:m blk set value "stone"
execute if score #k mcr.v matches ..14 run data modify storage mcr:m blk set value "tuff"
execute if score #undo mcr.v matches 0 run function mcr:mtn_fill with storage mcr:m
execute if score #undo mcr.v matches 1 run function mcr:mtn_unfill with storage mcr:m
