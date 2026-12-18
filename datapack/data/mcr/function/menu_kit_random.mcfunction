scoreboard players set #kitmode mcr.cfg 0
data modify storage mcr:r menukit set value "Random"
tellraw @a[name=!DummyOutput] {"text":"Kit: random for you and the bot.","color":"green"}
