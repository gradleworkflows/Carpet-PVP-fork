scoreboard players set #safeboom mcr.cfg 1
function mcr:safe_on
tellraw @s {"text":"Safe explosions: ON during rounds (TNT, carts and crystals hurt players but do not break blocks; turned off again when you go to the lobby)","color":"green"}
