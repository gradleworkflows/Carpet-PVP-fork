kill @e[type=item]
kill @e[type=arrow]
kill @e[type=ender_pearl]
kill @e[type=wind_charge]
kill @e[type=firework_rocket]
effect clear @a
effect give @a[name=DummyOutput,limit=1] fire_resistance infinite 0 true
effect give @a instant_health 1 10 true
effect give @a saturation 5 10 true
execute as @e[type=marker,tag=dummy_web] at @s run function dummy:web_clear
function mcr:clean_arena
execute unless score #safeboom mcr.cfg matches 0 run function mcr:safe_on
