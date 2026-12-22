scoreboard players set #prepon mcr.v 0
effect clear @a[tag=mcr_me] resistance
title @a[tag=mcr_me] title {"text":"FIGHT","color":"red"}
scoreboard players operation @a[tag=mcr_me] mcr.hd = @a[tag=mcr_me] mcr.d
scoreboard players set #hlive mcr.v 1
execute if entity @a[name=Horde1] run scoreboard players operation Horde1 mcr.hd = Horde1 mcr.d
execute if entity @a[name=Horde2] run scoreboard players operation Horde2 mcr.hd = Horde2 mcr.d
execute if entity @a[name=Horde3] run scoreboard players operation Horde3 mcr.hd = Horde3 mcr.d
execute if entity @a[name=Horde4] run scoreboard players operation Horde4 mcr.hd = Horde4 mcr.d
execute if entity @a[name=Horde5] run scoreboard players operation Horde5 mcr.hd = Horde5 mcr.d
execute if entity @a[name=Horde6] run scoreboard players operation Horde6 mcr.hd = Horde6 mcr.d
execute if entity @a[name=Horde7] run scoreboard players operation Horde7 mcr.hd = Horde7 mcr.d
execute if entity @a[name=Horde8] run scoreboard players operation Horde8 mcr.hd = Horde8 mcr.d
execute if entity @a[name=Horde9] run scoreboard players operation Horde9 mcr.hd = Horde9 mcr.d
execute if entity @a[name=Horde10] run scoreboard players operation Horde10 mcr.hd = Horde10 mcr.d
execute if entity @a[name=Horde1] run effect clear Horde1 slowness
execute if entity @a[name=Horde1] run effect clear Horde1 resistance
execute if entity @a[name=Horde1] run bot option Horde1 combat true
execute if entity @a[name=Horde2] run effect clear Horde2 slowness
execute if entity @a[name=Horde2] run effect clear Horde2 resistance
execute if entity @a[name=Horde2] run bot option Horde2 combat true
execute if entity @a[name=Horde3] run effect clear Horde3 slowness
execute if entity @a[name=Horde3] run effect clear Horde3 resistance
execute if entity @a[name=Horde3] run bot option Horde3 combat true
execute if entity @a[name=Horde4] run effect clear Horde4 slowness
execute if entity @a[name=Horde4] run effect clear Horde4 resistance
execute if entity @a[name=Horde4] run bot option Horde4 combat true
execute if entity @a[name=Horde5] run effect clear Horde5 slowness
execute if entity @a[name=Horde5] run effect clear Horde5 resistance
execute if entity @a[name=Horde5] run bot option Horde5 combat true
execute if entity @a[name=Horde6] run effect clear Horde6 slowness
execute if entity @a[name=Horde6] run effect clear Horde6 resistance
execute if entity @a[name=Horde6] run bot option Horde6 combat true
execute if entity @a[name=Horde7] run effect clear Horde7 slowness
execute if entity @a[name=Horde7] run effect clear Horde7 resistance
execute if entity @a[name=Horde7] run bot option Horde7 combat true
execute if entity @a[name=Horde8] run effect clear Horde8 slowness
execute if entity @a[name=Horde8] run effect clear Horde8 resistance
execute if entity @a[name=Horde8] run bot option Horde8 combat true
execute if entity @a[name=Horde9] run effect clear Horde9 slowness
execute if entity @a[name=Horde9] run effect clear Horde9 resistance
execute if entity @a[name=Horde9] run bot option Horde9 combat true
execute if entity @a[name=Horde10] run effect clear Horde10 slowness
execute if entity @a[name=Horde10] run effect clear Horde10 resistance
execute if entity @a[name=Horde10] run bot option Horde10 combat true
