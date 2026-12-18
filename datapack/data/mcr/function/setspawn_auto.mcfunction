kill @e[type=marker,tag=mcr_p]
kill @e[type=marker,tag=mcr_b]
summon marker ~ ~ ~ {Tags:["mcr_p"]}
execute positioned ^ ^ ^24 run summon marker ~ ~ ~ {Tags:["mcr_b"]}
tellraw @s {"text":"Start points set: you here, the bot 24 blocks in front of you.","color":"green"}
