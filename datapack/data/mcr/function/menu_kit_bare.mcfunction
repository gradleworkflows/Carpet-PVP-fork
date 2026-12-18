scoreboard players set #kitmode mcr.cfg 101
data modify storage mcr:r menukit set value "Bare hands"
tellraw @a[name=!DummyOutput] {"text":"Kit: Bare hands (same for you and the bot).","color":"green"}
