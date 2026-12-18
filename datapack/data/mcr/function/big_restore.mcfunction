execute unless entity @e[type=marker,tag=mcr_bigc] run return run tellraw @a {"text":"No big arena yet: stand in the middle and run /function mcr:big_build","color":"red"}
execute if score #bigbusy mcr.v matches 1 run return 0
scoreboard players set #bigbusy mcr.v 1
execute at @e[type=marker,tag=mcr_bigc,limit=1] positioned ~-152 ~-12 ~-92 run kill @e[type=#mcr:clutter_ents,dx=304,dy=110,dz=184]
tellraw @a {"text":"Restoring the big arena...","color":"yellow"}
function mcr:big/f1
