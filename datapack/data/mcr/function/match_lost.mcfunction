schedule clear mcr:round
title @a title {"text":"THE BOT WINS","color":"red"}
title @a subtitle [{"score":{"name":"You","objective":"mcr.score"}},{"text":" - "},{"score":{"name":"Bot","objective":"mcr.score"}}]
tellraw @a [{"text":"Match over, you lost ","color":"red"},{"score":{"name":"You","objective":"mcr.score"}},{"text":" to "},{"score":{"name":"Bot","objective":"mcr.score"}},{"text":"."}]
schedule function mcr:to_lobby 100t
