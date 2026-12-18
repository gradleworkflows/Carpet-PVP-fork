$execute unless block $(x) $(y) $(z) minecraft:chest run return run tellraw @s {"text":"That is not a chest. Look at the chest while it is open.","color":"red"}
execute unless data storage mcr:kitdb list run data modify storage mcr:kitdb list set value []
$data remove storage mcr:kitdb list[{x:$(x),y:$(y),z:$(z)}]
scoreboard players add #kid mcr.cfg 1
$data modify storage mcr:kn e set value {id:0,name:"$(name)",x:$(x),y:$(y),z:$(z)}
execute store result storage mcr:kn e.id int 1 run scoreboard players get #kid mcr.cfg
data modify storage mcr:kitdb list append from storage mcr:kn e
function mcr:kf_give with storage mcr:kn e
tellraw @s [{"text":"Kit saved: ","color":"green"},{"nbt":"e.name","storage":"mcr:kn","color":"aqua"},{"text":". The feather is in your inventory (lobby only). Right-click it to use this kit.","color":"green"}]
