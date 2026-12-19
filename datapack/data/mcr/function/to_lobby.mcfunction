function mcr:quiet_off
execute unless data storage mcr:lobby x unless entity @e[type=marker,tag=mcr_lobby] run return run tellraw @a {"text":"No lobby yet: stand where it should be and run /function mcr:setlobby","color":"red"}
function mcr:stop
function mcr:horde_purge
execute if entity @e[type=marker,tag=mcr_lobby] run function mcr:to_lobby_go
execute unless entity @e[type=marker,tag=mcr_lobby] run function mcr:to_lobby_m with storage mcr:lobby
schedule function mcr:to_lobby_again 30t
schedule function mcr:to_lobby_again 80t
execute as @a[name=!DummyOutput,name=!Horde1,name=!Horde2,name=!Horde3,name=!horde3,name=!Horde4,name=!Horde5,name=!Horde6,name=!Horde7,name=!Horde8,name=!Horde9,name=!Horde10] run function mcr:lobby_items
function mcr:menu
function mcr:safe_off
