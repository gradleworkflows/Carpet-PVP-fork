execute at @e[type=marker,tag=mcr_p,limit=1] as @a[type=player,name=!DummyOutput,limit=1] if entity @s[distance=5..] run tp @s ~ ~ ~
execute at @e[type=marker,tag=mcr_b,limit=1] as @a[name=DummyOutput,limit=1] if entity @s[distance=5..] run tp @s ~ ~ ~
