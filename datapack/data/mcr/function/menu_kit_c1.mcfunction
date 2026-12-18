scoreboard players set #kitmode mcr.cfg 1
data modify storage mcr:r menukit set value "Custom 1"
tellraw @a[name=!DummyOutput] {"text":"Kit: custom 1 (same for you and the bot).","color":"green"}
