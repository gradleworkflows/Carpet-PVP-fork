$clear $(n)
$bot option $(n) combat false
$effect give $(n) slowness infinite 255 true
$effect give $(n) resistance infinite 4 true
$effect give $(n) fire_resistance infinite 0 true
$bot option $(n) reactiondelay 5
$bot option $(n) pingticks 2
$bot option $(n) retreathealth 0
$bot option $(n) targetrange 128
$bot option $(n) restock false
$bot option $(n) tempo true
$item replace entity $(n) armor.head with minecraft:netherite_helmet[enchantments={protection:4,unbreaking:3,mending:1}]
$item replace entity $(n) armor.chest with minecraft:netherite_chestplate[enchantments={protection:4,unbreaking:3,mending:1}]
$item replace entity $(n) armor.legs with minecraft:netherite_leggings[enchantments={protection:4,unbreaking:3,mending:1}]
$item replace entity $(n) armor.feet with minecraft:netherite_boots[enchantments={protection:4,unbreaking:3,mending:1,feather_falling:4}]
$item replace entity $(n) weapon.offhand with minecraft:totem_of_undying
$item replace entity $(n) hotbar.0 with minecraft:mace[enchantments={density:5,unbreaking:3,mending:1}]
$item replace entity $(n) hotbar.1 with minecraft:netherite_sword[enchantments={sharpness:5,unbreaking:3,fire_aspect:2,mending:1}]
$item replace entity $(n) hotbar.2 with minecraft:golden_apple 32
$item replace entity $(n) hotbar.3 with minecraft:wind_charge 64
$item replace entity $(n) hotbar.4 with minecraft:wind_charge 64
$item replace entity $(n) hotbar.5 with minecraft:ender_pearl 16
$item replace entity $(n) hotbar.6 with minecraft:cobweb 32
$item replace entity $(n) hotbar.7 with minecraft:shield
$item replace entity $(n) inventory.0 with minecraft:totem_of_undying
$item replace entity $(n) inventory.1 with minecraft:totem_of_undying
$item replace entity $(n) inventory.2 with minecraft:totem_of_undying
$item replace entity $(n) inventory.3 with minecraft:totem_of_undying
$item replace entity $(n) inventory.4 with minecraft:totem_of_undying
$item replace entity $(n) inventory.5 with minecraft:golden_apple 64
$item replace entity $(n) inventory.6 with minecraft:splash_potion[potion_contents={potion:"minecraft:strong_strength"}]
$item replace entity $(n) inventory.7 with minecraft:splash_potion[potion_contents={potion:"minecraft:strong_swiftness"}]
$bot option $(n) combatstyle mace
$bot option $(n) prefersword false
$bot option $(n) mace.aerial false
$bot option $(n) mace.windcharge true
$bot option $(n) mace.chain true
$bot option $(n) mace.elytra false
$bot option $(n) mace.rocket false
$bot option $(n) mace.pearl true
$bot option $(n) sword.macedefense true
