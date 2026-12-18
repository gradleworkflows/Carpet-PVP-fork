execute at @e[type=marker,tag=mcr_b,limit=1] as @a[name=DummyOutput,limit=1] run tp @s ~ ~ ~ facing entity @e[type=marker,tag=mcr_p,limit=1]
execute at @e[type=marker,tag=mcr_p,limit=1] as @a[name=!DummyOutput,limit=1] run tp @s ~ ~ ~ facing entity @e[type=marker,tag=mcr_b,limit=1]
