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
$item replace entity $(n) hotbar.0 with minecraft:netherite_sword[enchantments={sharpness:5,unbreaking:3,fire_aspect:2,mending:1}]
$item replace entity $(n) hotbar.1 with minecraft:crossbow[enchantments={quick_charge:3,multishot:1,unbreaking:3,mending:1}]
$item replace entity $(n) hotbar.2 with minecraft:golden_apple 64
$item replace entity $(n) hotbar.3 with minecraft:ender_pearl 16
$item replace entity $(n) hotbar.5 with minecraft:shield
$item replace entity $(n) hotbar.4 with minecraft:wind_charge 64
$item replace entity $(n) inventory.0 with minecraft:totem_of_undying
$item replace entity $(n) inventory.1 with minecraft:totem_of_undying
$item replace entity $(n) inventory.8 with minecraft:totem_of_undying
$item replace entity $(n) inventory.9 with minecraft:totem_of_undying
$item replace entity $(n) inventory.10 with minecraft:totem_of_undying
$item replace entity $(n) inventory.17 with minecraft:totem_of_undying
$item replace entity $(n) inventory.26 with minecraft:totem_of_undying
$item replace entity $(n) inventory.2 with minecraft:tipped_arrow[potion_contents={custom_effects:[{id:"minecraft:slow_falling",amplifier:0,duration:4800}]}] 64
$item replace entity $(n) inventory.3 with minecraft:tipped_arrow[potion_contents={custom_effects:[{id:"minecraft:weakness",amplifier:1,duration:2400}]}] 64
$item replace entity $(n) inventory.4 with minecraft:tipped_arrow[potion_contents={custom_effects:[{id:"minecraft:slowness",amplifier:3,duration:1600}]}] 64
$item replace entity $(n) inventory.5 with minecraft:tipped_arrow[potion_contents={custom_effects:[{id:"minecraft:instant_damage",amplifier:1,duration:1}]}] 64
$item replace entity $(n) inventory.6 with minecraft:firework_rocket[fireworks={flight_duration:3,explosions:[{shape:"large_ball",colors:[I;16711680,16776960,65280,255,16711935],fade_colors:[I;16777215],has_trail:true,has_twinkle:true},{shape:"large_ball",colors:[I;16711680,16776960,65280,255,16711935],fade_colors:[I;16777215],has_trail:true,has_twinkle:true},{shape:"large_ball",colors:[I;16711680,16776960,65280,255,16711935],fade_colors:[I;16777215],has_trail:true,has_twinkle:true},{shape:"large_ball",colors:[I;16711680,16776960,65280,255,16711935],fade_colors:[I;16777215],has_trail:true,has_twinkle:true},{shape:"large_ball",colors:[I;16711680,16776960,65280,255,16711935],fade_colors:[I;16777215],has_trail:true,has_twinkle:true},{shape:"large_ball",colors:[I;16711680,16776960,65280,255,16711935],fade_colors:[I;16777215],has_trail:true,has_twinkle:true},{shape:"large_ball",colors:[I;16711680,16776960,65280,255,16711935],fade_colors:[I;16777215],has_trail:true,has_twinkle:true}]}] 64
$item replace entity $(n) inventory.7 with minecraft:splash_potion[potion_contents={potion:"minecraft:strong_swiftness"}]
$item replace entity $(n) inventory.11 with minecraft:splash_potion[potion_contents={potion:"minecraft:strong_strength"}]
$item replace entity $(n) inventory.12 with minecraft:golden_apple 64
$bot option $(n) combatstyle ranged
$bot option $(n) ranged.keep 10
$bot option $(n) ranged.crossbow true
$bot option $(n) ranged.bow false
$bot option $(n) ranged.tntcart false
$bot option $(n) ranged.trident false
$bot option $(n) prefersword false
