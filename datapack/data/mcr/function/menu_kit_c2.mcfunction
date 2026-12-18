scoreboard players set #kitmode mcr.cfg 2
data modify storage mcr:r menukit set value "Custom 2"
tellraw @a[name=!DummyOutput] {"text":"Kit: custom 2 (same for you and the bot).","color":"green"}
