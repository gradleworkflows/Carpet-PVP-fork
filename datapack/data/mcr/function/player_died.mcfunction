function mcr:clean_arena
scoreboard players add Bot mcr.score 1
tellraw @a [{"text":"The bot won the round.","color":"red"}]
execute if score #ft mcr.cfg matches 1.. if score Bot mcr.score >= #ft mcr.cfg run return run function mcr:match_lost
execute if score #auto mcr.cfg matches 1 run function mcr:queue
