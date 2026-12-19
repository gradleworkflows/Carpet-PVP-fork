execute as @a[name=!DummyOutput,name=!Horde1,name=!Horde2,name=!Horde3,name=!horde3,name=!Horde4,name=!Horde5,name=!Horde6,name=!Horde7,name=!Horde8,name=!Horde9,name=!Horde10] at @s run tag @s add mcr_tolobby
execute as @e[type=marker,tag=mcr_lobby,limit=1] as @a[tag=mcr_tolobby] run tp @s @e[type=marker,tag=mcr_lobby,limit=1]
tag @a remove mcr_tolobby
