scoreboard players set #kitmode mcr.cfg 3
data modify storage mcr:r menukit set value "Custom 3"
tellraw @a[name=!DummyOutput] {"text":"Kit: custom 3 (same for you and the bot).","color":"green"}
