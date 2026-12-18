execute if score #left mcr.v matches ..0 run return run function mcr:go
title @a actionbar [{"text":"Organize your items. The fight starts in ","color":"yellow"},{"score":{"name":"#left","objective":"mcr.v"},"color":"white"},{"text":" s","color":"yellow"}]
execute if score #left mcr.v matches ..3 run title @a title {"score":{"name":"#left","objective":"mcr.v"},"color":"red"}
scoreboard players remove #left mcr.v 1
schedule function mcr:count 20t
