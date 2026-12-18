data remove storage mcr:kcsel e
$data modify storage mcr:kcsel e set from storage mcr:kitdb list[{id:$(id)}]
execute unless data storage mcr:kcsel e.name run return run tellraw @s {"text":"That kit no longer exists. Go to the lobby to refresh your feathers.","color":"red"}
scoreboard players set #kitmode mcr.cfg 5
data modify storage mcr:r menukit set from storage mcr:kcsel e.name
tellraw @s [{"text":"Kit set for the next battle: ","color":"green"},{"nbt":"e.name","storage":"mcr:kcsel","color":"aqua"}]
playsound minecraft:entity.experience_orb.pickup master @s ~ ~ ~ 1 1
