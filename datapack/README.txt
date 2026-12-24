MCR - random MCPVP-style rounds against DummyOutput  (+ arena builder)

Install: put McRounds.zip in saves/<world>/datapacks, then /reload (keep the DummyOutput pack too).

ROUNDS
  /function mcr:setspawn_auto   once: you here, bot 24 blocks in front
  /function mcr:round           new random round (auto-next after each kill)
  /function mcr:stop
  mcr:auto_on/off, mcr:pkit_on/off, mcr:mix_any/easy/medium/hard/pro, mcr:score_reset
  WARNING: each round clears your inventory and the bot's.

ARENA (mountains on the sides / enclosed)
  1. Stand on the floor at one corner of the PLAYING rectangle (leave the lobby OUTSIDE it): /function mcr:arena_c1
  2. Stand on the floor at the opposite corner:  /function mcr:arena_c2
  3. /function mcr:arena_info          (shows the rectangle it will use)
  4. /function mcr:build_mountains     mountains around the rectangle (40 blocks deep, 26 high, snow top)
     /function mcr:build_enclosed      walls + glass roof around it (height 40, change with mcr:height_30/40/50/60 first)
  Undo: mcr:unbuild_mountains, mcr:unbuild_enclosed (they remove only tuff/stone/snow, or blackstone bricks/glass, in that shape)
  Sides: mcr:mtn_e_off (no mountain on the east, where the lobby is), mtn_w/n/s_off, mcr:mtn_all_on
  Nothing existing is overwritten: blocks go only into empty air. Stay near the middle while building so all chunks are loaded.

YOUR SLOT LAYOUT
  Arrange your hotbar/inventory the way you play (mace, sword, axe, wind charges, pearls, fireworks, gapples, elytra),
  then run /function mcr:save_layout once. Every round then gives your kit in those slots.
  (The bot always uses the fixed default layout.) Armor and the offhand shield/totem are fixed.

PREP TIME
  Each round gives the kits, then waits so you can organize your items (default 15 s, actionbar countdown, 3-2-1 at the end).
  The bot stands still with combat off, and nobody takes damage until FIGHT.
  Change it: mcr:prep_5 / prep_10 / prep_15 / prep_20 / prep_30

LOBBY AND MATCHES
  /function mcr:setlobby  (once, stand where your lobby is)
  /trigger mcr.menu set 1   or  /function mcr:menu   -> clickable menu: First to 1/2/3/4/5/7/10, Endless,
                             bot level (Any/Easy/Medium/Hard/Pro), prep time, Lobby, Stop, Next round.
  Pick a game: it resets the score and starts round 1. At the target score the match ends, you see the result
  and are sent back to the lobby with the menu after 5 seconds. Menu buttons use /trigger, so they need no op rights.

KITS (both you and the bot get the same kit, except in Random)
  Menu row "Kit": Random | Custom 1-4.  Rows "Tier"/"PvP": Bare hands, Leather+wooden sword+hoe, Iron, Gold, Diamond,
  Netherite, Netherite sword PvP, Netherite mace PvP, Netherite elytra mace, Maxed diamond, Maxed netherite.
  Maxed = every enchant (prot 4, feather falling 4 boots, unbreaking, mending, density/breach + wind burst), totems, shulker boxes
  (totems, healing/buff potions, 2 spare armor sets, XP + food/pearls/charges), and the bot is a Pro/Good fighter.
  Picking a kit does not start a game: pick it, then pick "First to N".

CUSTOM KIT CHESTS
  1. Build a DOUBLE chest for each kit you want (up to 4).  Stand on top of it and run /function mcr:kitchest_set_1 (or _2/_3/_4).
  2. Menu "Make a kit: Edit 1..4" switches you to creative ONLY near that chest (within 14 blocks, max 10 minutes).
     Fill the chest: top row = hotbar slots 1-9, next three rows = inventory, bottom row = helmet, chestplate, leggings, boots, offhand
     (first 5 slots of that row; the rest ignored).  Press "Done" (or leave the area / wait 10 min): creative ends and your inventory is cleared.
  3. Menu "Custom N" selects that kit for rounds. Both you and the bot get exactly what is in the chest.
  Vanilla cannot limit WHICH items creative gives; this restricts WHERE and HOW LONG, which is the enforcement available.

LOBBY ITEMS
  In the lobby (to_lobby / menu) you get 5 items in hotbar 1-5; right-click with one to run: Round, Stop, Reset score, Lobby, Menu.
  /function mcr:lobby_items gives them again at any time.  A round start clears your inventory (the kit replaces it); they return in the lobby.

FEATHER KITS (needs the KitFeathers client mod)
  Open a chest (a double chest, one or two blocks away), fill it, keep looking at it, press Enter: a name box appears.
  Type a name + Enter. The mod runs /function mcr:kit_save and you get a feather named like the kit.
  Feathers exist only in the lobby (they come back every time you enter the lobby and are removed when a round starts).
  Right-click a feather to select that kit for the next battle (you and the bot both get the chest's contents).
  /function mcr:kit_list shows saved kits; /function mcr:kit_delete {id:N} removes one. The chest must stay where it is.

MENU NOTE: the old Custom 1-4 and Edit 1-4 buttons are replaced by feather kits.  "Build (creative here)" gives creative for building
kit chests within 14 blocks of where you pressed it (10 minutes max); "Done" ends it; "Give feathers again" refreshes them.

CONTROLS: the five hotbar items are gone. With the KitFeathers mod, open your inventory (E): a panel to the right has tabs Control / Match / Kits
(Next round, Stop, Reset score, Lobby; First to N, Endless, bot skill, prep time; Random, tiers, Build, Done, feathers).
Every button runs /trigger mcr.menu set N, so no op is needed for them. Without the mod, use the chat menu: /trigger mcr.menu set 1.

CHEST LAYOUT (changed): the double chest is read like your inventory screen.
  Top row: helmet, chestplate, leggings, boots, offhand (first 5 slots).   Bottom row: hotbar 1-9.
  Rows 3, 4 and 5: your inventory (27 slots, top to bottom).   Row 2 is ignored.

BOT AND SHULKER BOXES: the bot cannot open shulker boxes or craft, so when it gets a fixed/feather kit the pack unpacks what it can use:
  breeze rods or wind charges -> 128 wind charges; totems in shulkers -> +3 totems; golden apples -> 64; ender pearls -> 16;
  rockets -> 64; splash potions -> 4 strong-healing splash potions. The shulker boxes are then removed from the bot. Your own kit is untouched.

BOT RESTOCK (needs the new Carpet PvP jar)
- The bot now restocks like a player: when the enemy is 10+ blocks away and it is short of totems, gapples,
  potions, wind charges, pearls or rockets, it places a shulker box next to it, opens it, takes what it needs
  (breeze rods become wind charges in the 2x2 grid), closes it, breaks it and picks it up again.
- If the enemy comes within 6 blocks or hits it, it stops; if the box is still out and the enemy is not on it, it tries to grab it back first.
- Toggle: /function mcr:restock_on  or  /function mcr:restock_off   (off = the old behavior: shulker contents are unpacked into the bot's inventory at spawn)
- Option on the bot itself: /bot option DummyOutput restock true|false

DOUBLE CHEST NOTE
- A double chest is two separate blocks for commands; kit_halves reads the top 27 slots from the right half and the bottom 27 from the left half, working out the partner position from the chest's facing.

SHIELD
- The bot's totem is always in the offhand. A shield goes in hotbar slot 8 and the bot holds it in the main hand to block (needs the new Carpet jar).

BOT UPKEEP
- The bot never keeps a shield in the offhand: if a kit puts one there, it is moved to a free hotbar slot and a totem goes in the offhand.
- When the enemy is low or busy (eating/drinking) 6+ blocks away, the bot may restock even when both are low. It also swaps worn armour for spares, drinks strength/speed/resistance potions, and throws XP bottles at its feet to mend worn armour when it is safe (needs the new Carpet jar).

BOT STYLE MENU (new)
- Menu line "Bot style": [Auto] [Mace] [Sword duelist] [Crossbow + cart] (or /trigger mcr.menu set 700..703).
- Sword duelist: sword + shield + cobwebs (placed in a free hotbar slot), blocks mace dives, plus the tempo below.
- Crossbow + cart: the bot is given a netherite sword, crossbow, flame/power bow, 8 TNT minecarts, 32 rails, golden apples, pearls and arrows
  (hotbar 0-6 and inventory 0-2 are overwritten). It uses the jar's ranged style; the TNT cart technique needs the bot's difficulty to be skilled or better.
- This setting is for the fixed kit and random kit modes; Auto keeps the old random mix.

TEMPO (new, needs the new Carpet jar; option: /bot option DummyOutput tempo true|false, on by default)
- Pre-buff: from 9+ blocks away it drinks missing strength/speed/resistance potions before the first approach.
- Eat at range: below 14 hearts-points (70%) with the enemy 9+ blocks away it eats a golden apple; stops if the enemy closes within 5 or it is hit.
- Back off after a trade (sword style only): after a hit given or taken at close range it steps back to ~7 blocks behind its shield for up to 1.5 s, then returns. It presses instead when the enemy is under 8 health points.
- Fixed: the restock/upkeep code used to swap an inventory potion into the selected hotbar slot and not swap back; the weapon could end up in the inventory. It now swaps back.

ARENA CLEANUP (new)
- After every battle (bot died, you died, draw) and at the start of each round, the arena is swept: cobwebs, fire, rails, TNT and shulker boxes inside the arena
  are removed, and thrown potions, TNT, minecarts, arrows, pearls, wind charges, rockets, XP bottles and dropped items inside it are killed. Run it by hand: /function mcr:clean_arena
- Needs both arena corners set (mcr:arena_c1 and mcr:arena_c2). Craters left by explosions are not rebuilt.

COBWEB HARASSMENT (new, needs the new Carpet jar)
- The sword duelist now places webs all the time: at your feet, around you, ahead of your walk, and in the way when you are out of its reach.
  Up to 5 are up near you at once, each lasts 20 seconds (and the arena sweep removes the rest). The bot does not place them while it blocks with the shield or while you are in the air.

SAFE EXPLOSIONS (new)
- TNT carts, TNT and crystals no longer break arena blocks during rounds: at the start of each round the pack runs the Carpet rules
  `carpet optimizedTNT true` and `carpet explosionNoBlockDamage true`; going to the lobby sets explosionNoBlockDamage back to false.
- Explosions still hurt players and the bot. Switch the whole thing off with /function mcr:safeboom_off (on again: /function mcr:safeboom_on).
- If you quit in the middle of a round the rule stays on until you go to the lobby or run /function mcr:safeboom_off (or /carpet explosionNoBlockDamage false).

BIG ARENA + HORDE FIGHTS (extra map, 280 x 160 oval rectangle)
 Stand in the middle of a flat area, run /function mcr:big_build (or the menu "Build here"). It clears the sky, builds an 8-block
 thick floor, ~150 bone spikes (up to 46 high) and 6 giant skulls on the edges, and sets the centre. Takes about a minute.
 mcr:big_center sets the centre where you stand (players and bots are placed relative to it), mcr:big_tp goes there.
 mcr:big_restore rebuilds the floor, spikes and skulls and removes leftover carts/webs/rails (runs every round).
 Explosions are NOT safe in this mode: they carve the floor (the arena restores after each round).
 Menu "Enemies" 1-10, "Enemy kit" (crossbow + cart / mace / sword + shield / mixed), "START fights", "Stop".
 Enemies are bots named Horde1..Horde10. Round = clear them all; you die = they win; a new round starts by itself.
 The bot style menu buttons 700-703 never worked before (menu bug, fixed now).

CROSSBOW HEXER (new bot style and horde kit)
 Bot style menu "Crossbow hexer" (trigger 704, or mcr:bstyle_4): the bot gets a maxed crossbow (Quick Charge III, Multishot,
 Unbreaking III, Mending) and tipped arrows of Slow Falling (30 s), Weakness II (15 s), Slowness IV (10 s) and Harming II.
 Horde enemy kit "Crossbow hexer" (mcr:horde_kit4, trigger 824); "Mixed" now cycles xbow, mace, sword and hexer.
 Needs the rebuilt Carpet jar: it picks the arrow before each shot. Slow falling goes first (a mace hits for the height it
 fell), then weakness and slowness while the target lacks them, harming as a finisher once the target is at 8 HP or less.

 It also carries 7-star firework rockets (multi-colour large balls, 5 + 2 per star damage each): after the debuffs are on, the crossbow
 loads rockets, which fly straight at 1.6 b/tick and burst on impact. Multishot fires three at once, so it is a close range weapon.

ARENAS (one round system)
 Menu: Arena [Small] [Big]. Same rounds, prep time, first-to-N, auto next round and score in both.
 Big arena: Enemies [1..10], enemy kit = the Bot style buttons (Auto = mixed). Crossbow + TNT cart only works in the big arena.
 Start any game as usual (Game: First to N / endless). Stop and Lobby end big-arena fights too.

SWORD MODES (changed)
 Bot style menu: [Sword duelist] is now sword + shield with NO cobwebs (most players). [Sword + webs] (trigger 705, mcr:bstyle_5) is the pro
 version: it only webs you once you are within ~4.6 blocks, after a short reaction beat, 2 webs at most, 3.2 block reach, slow cooldown.
 Crossbow + cart: the bot only lays a cart once you have been standing on the ground for half a second.
