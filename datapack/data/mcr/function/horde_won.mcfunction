scoreboard players set #hlive mcr.v 0
scoreboard players add You mcr.score 1
title @a[tag=mcr_me] title {"text":"CLEARED","color":"green"}
tellraw @a {"text":"You won the round.","color":"green"}
schedule function mcr:horde_purge_a 10t
schedule function mcr:horde_purge_b 60t
execute if score #ft mcr.cfg matches 1.. if score You mcr.score >= #ft mcr.cfg run return run function mcr:match_won
execute if score #auto mcr.cfg matches 1 run function mcr:queue
