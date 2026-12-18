kill @e[type=marker,tag=mcr_bigc]
execute align xyz run summon marker ~0.5 ~ ~0.5 {Tags:["mcr_bigc"]}
execute at @e[type=marker,tag=mcr_bigc,limit=1] run forceload add ~-152 ~-92 ~152 ~92
tellraw @s [{"text":"Big arena centre set here. Players and bots are placed relative to this point.","color":"green"}]
