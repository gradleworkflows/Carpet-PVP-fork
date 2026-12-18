# This fork (gradleworkflows)

Based on Carpet PvP 26.2-18 (Fabric, Minecraft 26.2, Java 25). The upstream README is `README.md`.

## What was added to the bot (`src/main/java/carpet/pvp/`)
- `Restock.java` - repairs, potions, shulker work. Treats a fast or gliding foe as closer, so it does not restock during elytra dives.
- `Tempo.java` - phases IDLE / EAT / BACKOFF / GUARD. Eats earlier (16 HP). GUARD raises the shield or sidesteps against dives.
- `style/WebTrap.java` - constant cobweb harassment.
- `style/RangedStyle.java`, `ranged/TntCart.java`, `ranged/Loadout.java` - TNT minecart carting. Close range uses a crossbow through a lit fire block, otherwise a Flame bow.
- `ranged/ArrowPick.java`, `ranged/Bow.java` - crossbow hexer: debuff arrows (slow falling, weakness, slowness, harming) then firework rockets, with a straight-flight aim for rockets.

## Data pack (`datapack/`, namespace `mcr`)
Menu (`/trigger mcr.menu`), 1v1 arena, big oval arena with spikes and skulls, horde fights (up to 10 enemies), kits (mace, sword, xbow cart, crossbow hexer). Copy the `datapack` folder into the world's `datapacks` folder (see `datapack/README.txt`).
`tools/big.py` generates the big-arena build functions (`function/big/`). The horde functions and the menu are hand-maintained now, edit them directly.

### One round system, two arenas
`#arena` (menu: Arena Small / Big, `mcr:arena_small`, `mcr:arena_big`) picks where rounds happen. Both use the same flow: `mcr:round`, prep countdown, first-to-N or endless, auto next round, You/Bot score, lobby at the end. In the big arena `round` hands over to `big_round` (repairs the arena, spawns 1 to 10 enemies). The Bot style buttons choose the enemy kit in both arenas. Crossbow + TNT cart is refused in the small arena.

Not all of this has been tested in game yet.
