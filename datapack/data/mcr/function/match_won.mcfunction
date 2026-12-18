schedule clear mcr:round
title @a title {"text":"YOU WIN","color":"green"}
title @a subtitle [{"score":{"name":"You","objective":"mcr.score"}},{"text":" - "},{"score":{"name":"Bot","objective":"mcr.score"}}]
tellraw @a [{"text":"Match over, you won ","color":"green"},{"score":{"name":"You","objective":"mcr.score"}},{"text":" to "},{"score":{"name":"Bot","objective":"mcr.score"}},{"text":"."}]
schedule function mcr:to_lobby 100t
