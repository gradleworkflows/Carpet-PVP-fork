execute unless score #horde mcr.cfg matches 1 run return 0
execute if score #left mcr.v matches ..0 run return run function mcr:horde_go
title @a[tag=mcr_me] actionbar [{"text":"Organise your items. The fight starts in ","color":"yellow"},{"score":{"name":"#left","objective":"mcr.v"},"color":"white"},{"text":" s","color":"yellow"}]
execute if score #left mcr.v matches ..3 run title @a[tag=mcr_me] title {"score":{"name":"#left","objective":"mcr.v"},"color":"red"}
scoreboard players remove #left mcr.v 1
schedule function mcr:horde_count 20t
