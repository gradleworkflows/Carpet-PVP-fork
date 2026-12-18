execute if block ~ ~ ~ minecraft:chest[type=single] run function mcr:kit_read_a
execute if block ~ ~ ~ minecraft:chest[type=right] run function mcr:kit_read_a
execute if block ~ ~ ~ minecraft:chest[type=left] run function mcr:kit_read_b
execute if block ~ ~ ~ minecraft:chest[type=left,facing=north] positioned ~1 ~ ~ run function mcr:kit_read_a
execute if block ~ ~ ~ minecraft:chest[type=left,facing=east] positioned ~ ~ ~1 run function mcr:kit_read_a
execute if block ~ ~ ~ minecraft:chest[type=left,facing=south] positioned ~-1 ~ ~ run function mcr:kit_read_a
execute if block ~ ~ ~ minecraft:chest[type=left,facing=west] positioned ~ ~ ~-1 run function mcr:kit_read_a
execute if block ~ ~ ~ minecraft:chest[type=right,facing=north] positioned ~-1 ~ ~ run function mcr:kit_read_b
execute if block ~ ~ ~ minecraft:chest[type=right,facing=east] positioned ~ ~ ~-1 run function mcr:kit_read_b
execute if block ~ ~ ~ minecraft:chest[type=right,facing=south] positioned ~1 ~ ~ run function mcr:kit_read_b
execute if block ~ ~ ~ minecraft:chest[type=right,facing=west] positioned ~ ~ ~1 run function mcr:kit_read_b
