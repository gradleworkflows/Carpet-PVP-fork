scoreboard players set #kitmode mcr.cfg 103
data modify storage mcr:r menukit set value "Iron set"
tellraw @a[name=!DummyOutput] {"text":"Kit: Iron set (same for you and the bot).","color":"green"}
