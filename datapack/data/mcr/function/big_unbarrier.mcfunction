execute unless entity @e[type=marker,tag=mcr_bigc] run return run tellraw @s {"text":"No big arena centre set.","color":"red"}
execute at @e[type=marker,tag=mcr_bigc,limit=1] align xyz run function mcr:big/unbarrier_do
tellraw @a {"text":"Barrier blocks removed from the big arena.","color":"green"}
