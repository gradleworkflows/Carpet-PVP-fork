execute at @e[type=marker,tag=mcr_p,limit=1] as @a[type=player,name=!DummyOutput,name=!Horde1,name=!Horde2,name=!Horde3,name=!horde3,name=!Horde4,name=!Horde5,name=!Horde6,name=!Horde7,name=!Horde8,name=!Horde9,name=!Horde10,limit=1] if entity @s[distance=5..] run tp @s ~ ~ ~
execute at @e[type=marker,tag=mcr_b,limit=1] as @a[name=DummyOutput,limit=1] if entity @s[distance=5..] run tp @s ~ ~ ~
