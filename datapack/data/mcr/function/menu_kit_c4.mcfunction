scoreboard players set #kitmode mcr.cfg 4
data modify storage mcr:r menukit set value "Custom 4"
tellraw @a[name=!DummyOutput] {"text":"Kit: custom 4 (same for you and the bot).","color":"green"}
