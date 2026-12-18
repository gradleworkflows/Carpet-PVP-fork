function mcr:clean_arena
tellraw @a {"text":"Draw: you both died. No point, the round is replayed.","color":"yellow"}
execute if score #auto mcr.cfg matches 1 run function mcr:queue
