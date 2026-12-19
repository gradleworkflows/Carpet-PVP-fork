execute if entity @e[type=marker,tag=mcr_lobby] run return run function mcr:to_lobby_go
$tellraw @a[limit=1,name=!DummyOutput,name=!Horde1,name=!Horde2,name=!Horde3,name=!horde3,name=!Horde4,name=!Horde5,name=!Horde6,name=!Horde7,name=!Horde8,name=!Horde9,name=!Horde10] {"text":"Lobby: $(x) $(y) $(z)","color":"gray"}
$execute as @a[name=!DummyOutput,name=!Horde1,name=!Horde2,name=!Horde3,name=!horde3,name=!Horde4,name=!Horde5,name=!Horde6,name=!Horde7,name=!Horde8,name=!Horde9,name=!Horde10] in minecraft:overworld run tp @s $(x) $(y) $(z)
