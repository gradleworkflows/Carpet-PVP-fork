function mcr:clean_arena
scoreboard players add You mcr.score 1
tellraw @a [{"text":"You won the round.","color":"green"}]
execute if score #ft mcr.cfg matches 1.. if score You mcr.score >= #ft mcr.cfg run return run function mcr:match_won
execute if score #auto mcr.cfg matches 1 run function mcr:queue
