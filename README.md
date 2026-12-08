# AdvancedMining  
AdvancedMining is a plugin that adds a custom mining system. It functions like the one seen on Hypixel Skyblock.<br><br>
If you find any issues or have a suggestion, please create an Issue on the GitHub.
## How it works
The plugin adds Custom Blocks, which specify properties of the block. 
The required properties are:
* The ID
* The Name
* The Material
* The Strength
* The Hardness

There also are optional properties:
* The Best Tool to mine the block
* A Custom Texture 
* The Icon Material 
* The Drops File Id 
* The Break and Place sounds
* A Minimum and Maximum amount of XP that can drop from the block
* Block Regeneration system properties
* Mining Spread system properties
* Weather the block requires a compatible tool to break

Custom Blocks are stored as JSON files in the `plugins/AdvancedMining/Blocks` directory.<br>
To create a Custom Block you can use the `/advmining block create` command.<br>
To set the optional properties you can use the `/advmining block edit [id]` command.<br>

The **ID** of the block is used to identify the block in commands and other places. It MUST be unique.<br>
The **Name** is a string in the [MiniMessage Format](https://docs.advntr.dev/minimessage/format) (basically you can use tags like `<red>` or `<bold>`) that will be displayed in places like the Progress Bar.<br>
The **Material** is the block that will be placed in the world.<br>

The Player has stats which are determined by the item they are holding and their equipment.<br>
The main ones are: **Mining Speed** and **Breaking Power**. The held item can also specify the **Tool Type**.<br>
To give a tool or set stats of the item you're holding use the `/advmining item hand` command.

**The whole mining system works by subtracting the player's Mining Speed from the mined block's Strength value every tick until it reaches 0.**<br>

This means that if the player has 10 Mining Speed and the block they are mining has 500 strength, it will take 50 ticks (2.5 seconds) to mine the block. <br>

To mine a block the player needs to have **Breaking Power** equal to or higher than the block's **hardness** value. <br>

The block can optionally specify the **Tool Type** required to mine it. The tool type is just a string that can be anything. If the block doesn't specify anything, it can be broken by any tool. If it does, only the specified tool type can mine the block. If the player isn't holding any items, their tool type is set to `hand`.<br>

When mining a Custom Block the plugin sets the player's `block_break_speed` attribute to 0 in order to get rid of the client side cracking animation and destroying the block. It then sends the cracking animation to the player when it needs to. With this system block breaking is completely server-side, so players can't use cheats like FastBreak. 

### Configuration
In the plugin's folder is a file named `config.yml` (as is in pretty much all plugins).<br>
In the config you can set:
* `show-progress-bar` - If set to true, a progress bar will be displayed when mining blocks.
* `progress-bar-color` - Sets the color of the mining progress bar. Possible colors: blue, red, pink, green, yellow, purple, white
* `break-vanilla-blocks` - If set to true, players will be able to break vanilla blocks as they normally would. If set to false, the players will only be able to break Custom Blocks. 
* `cracking-animation-range` - Sets the range in which block cracking animations will be shown to other players when mining a block.
* `allow-breaking-multiple-blocks` - If set to true, players will be able to pause mining a block and start mining another one without loosing progress. Note: when block mining is paused, the mining task is still ticking, just not calculating the mining, so setting a high block limit *may* cause performance issues at a large scale.
* `simultaneous-broken-blocks-limit` - Sets the amount of blocks a player can have mining progress on at the same time. Set to one if you simply want to be able to stop mining a block and resume later. 
* `mining-progress-reset-timer` - Sets the amount of ticks after which progress on perviously mined blocks is reset.
* `allow-tool-swapping` - Sets if the player should be able to resume mining a block with a different tool to what they originally used to mine it.
* `enchantments` - This section defines the behavior of enchantments. Efficiency can increase Mining Speed and Fortune can increase Block Drops. Both are disabled by default.
* `effects` - This section defines the behavior of potion effects. haste can increase Mining Speed and Mining Fatigue can decrease it. Both are disabled by default.
* `drop-chance-bonus-behavior` - Sets the behavior of the drop chance bonus.
* `enable-mining-fortune` - Enables the Mining Fortune stat mechanic. It functions like in Hypixel Skyblock. (Every some amount of Mining Fortune, the multiplier of drops is increased by one) 
* `mining-fortune-bonus-divisor` - Sets every how much Mining Fortune you get a guaranteed drop amount increase
* `mining-fortune-per-fortune-level` - Sets how much Mining Fortune you get per level of the Fortune enchantment
* `allow-stat-changing-during-block-break` - Sets if after a Player's Stats change when they are resuming mining a block, the new stats should be used.
* `enable-xp-telekinesis` - Sets if dropped XP should go to the player's inventory if they have Telekinesis.
* `enable-mining-spread` - Enables the Mining Spread mechanic.
* `mining-spread-divisor` Sets every how much Mining Spread another broken block is guaranteed.
* `mining-spread-cap` - Sets an effective limit on how much Mining Spread a player can have.
* `mining-spread-take-durability` - Sets if blocks broken by Mining Spread should take the tool's durability.
* `disable-default-stat-modifiers` - Disables the default stat gathering and calculation. May be useful if working with integrations or custom additions.
* `enable-placeholderapi-integration` - Enables integration with PlaceholderAPI, which adds placeholders for all Player Stats
* `enable-worldguard-integration` - Enables integration with the WorldGuard plugin, allowing the plugin to respect block place/break permissions. Requires WorldGuard.
* `enable-executableitems-integration` - Enables integration with the ExecutableItems plugin. Requires SCore and ExecutableItems to be installed.
* `enable-executableevents-integration` - Enables integration with the ExecutableEvents plugin. Requires SCore and ExecutableEvents to be installed.
* `enable-mmoitems-integration` - Enables integration with the MMOItems plugin, which adds stats from AdvancedMining allowing you to set them to custom items. Requires MythicLib and MMOItems to be installed.

**If you are updating from an older version and don't see some of the options in the config, copy the settings form the config file [here](https://github.com/Michal7337/AdvancedMining/blob/master/src/main/resources/config.yml).**

*Note: These options are also explained in the config file and some details that are missing here could be there. <br>*

## More Advanced Stuff

### Player Stats

Each Player has a "container" of stats. They are (by default) calculated each time a Player starts breaking a Block. Stats are calculated from items the Player has in their inventory and their Potion Effects. Negative stat modifiers will subtract stats.<br>
To work with an item's stats the `/advmining item` command is used. The easiest way to work with items is to edit the item you're holding. This is done using the `hand` subcommand.
After that you have the options: `set-type` and `set-stats`.<br> 
First, you need to set the item's type.<br> 
The default types are: 
* `accessory` - works in any slot
* `offhand` - works in the offhand
* `armor` - works as armor

They are set in the `other` category in the command. You can also just input anything you want there and implement it in your own plugin.<br>
Then there is the `tool` item type. In the command you can optionally set its Mining Speed, Breaking Power and Tool Type for convenience. The tool is special because it can have a tool type, and it also gives you stats for enchantments if they are enabled.<br>
All stats can be set with the `/advmining item hand set-stats <stat-name> <value>`command. Notable stats are:
* `breakingPower` - Modifies your Breaking Power so you can make E.g. accessories that increase it.
* `frotuneLevel` - Increases your level of fortune just like if you had the item enchanted with fortune.
* `hasSilkTouch` - If any item has this stat, drops will be rolled as if you had silk touch.
* `hasTelekinesis` - If any of your items have this stat, block drops will go straight to the inventory of the Player who mined the block. Drops that don't fit will drop normally.

To test stats you can use `/advmining item print-stats`. The `hand` option will print the stats of the item in your hand and the `player` option will print the stats of a Player.

### Block Drops
The optional `DropsFile` property is the id of a **Block Drops** file inside the `plugins/AdvancedMining/BlockDrops` directory (it's not the name of the file, but the name you specify when making the drops). The files are in a binary format, so you can't really edit them outside the in-game command or in code.<br>
The Drops File is a list of **Entries**. Each Entry has an **ID**, a **chance** to be rolled (a value between 0.0 and 1.0), a **minimum and maximum amount** of items and the **Item** itself that will be rolled. <br>
It also has optional properties: 
* `AffectedByFortune` - Sets if the drop is affected by the Fortune enchantment, drop enhancing stat bonuses and Mining Fortune. Off by default.
* `SilkTouchOnly` - Sets if the drop should only be rolled when the tool has Silk Touch. Off by default.
* `NoRollByDefault` - If enabled, this entry will only be rolled as an **Extra Drop**. Off by default. Explained below.

Each entry can have multiple **Extra Drops**. These are just other entries. These entries will be rolled before the actual entry that has them. If any one of them drops, the chain is stopped and the item it rolled is dropped.<br>
This is used for creating chains of drops. For example: You have a stone block that you want to drop resources. Some may be rarer than others. So you set a main entry of **Cobblestone** and add entries for your resources. So: first entry: [diamond, 2% chance], second entry: [iron_ingot, 10% chance], third entry: [copper_ingot, 40% chance].<br>
Then you set **NoRollByDefault** of all three of them to **true**. This will result in them not be rolled when breaking the block. Instead, we add them as **Extra Drops** on the main cobblestone Entry in order from rarest to most common.<br>
The result of all this is that when the block is broken the **Cobblestone** Entry will be rolled, but since it has Extra Drops set, those will be rolled first. So: 2% for a diamond to drop. If It drops, then stop here, else continue to the iron. 10% for it to drop. If it does, stop here, else continue to the copper. If it drops, stop here, else drop the main entry - Cobblestone. 


To create a Drops File use the `/advmining drops create`command.<br>
There is a convenience command `/advmining block edit <BlockId> add-drop-itself` command that adds a guaranteed placeable Custom Block of the edited block to the drops file or creates a new one if it doesn't exist.<br>
To edit a Drop config us the `/advmining drops edit <drops-id>` command. It has subcommands for Cresting, Editing and Removing Entries.<br>
<br>
To test your Block Drop configurations you can use `/advmining drops simulate <drops-id> <amount-of-simulations> <player-to-get-stats-from>`<br><br>
*Note: Block Drop configurations from previous versions are automatically migrated and their entries are named*<br>

#### Mining Fortune

Update v1.3 introduced the Mining Fortune stat. If you are familiar with Mining Fortune in Hypixel Skyblock, it works just the same. If not, then here's how it works:<br>
The amount of items that drop from a block is multiplied by every `mining-fortune-bonus-divisor`(Default is 100) Mining Fortune a player has. And any extra is a chance for another bonus drop multiplier.
This means that if a Player has 250 Mining Fortune, and they roll E.g. 2 Diamonds from a block, these 2 diamonds will be multiplied by 2 (since 200/100 = 2) and have a 50% chance to be multiplied by 3 (since 50/100 = 0.5).

### Block regeneration

Each Custom Block can be set to automatically regenerate after being broken.<br>
For that the command `/advmining block edit <block-id> regeneration` is used. <br>
There you can set the **Primary** Block Regeneration properties and **Alternate** Block Regeneration Properties.<br>
The Primary Block Regen fires every time a Block is broken. You can also set an Alternate regeneration, which has a chance to happen instead of the primary one. 
This is useful if you want to e.g. create something similar to Hypixel Skyblock, where if you break Mythril, there is a chance for a Titanium block to spawn instead of Mythril regenerating.<br>
In both Regen Types you first need to specify either `regen-vanilla` or `regen-custom` and then set a Material or a Custom Block. This specifies the block that will be placed after the **Regen Time** is over.<br>
Regen Time specifies in Ticks, how long the block will be regenerating. During this time the block is replaced with a temporary block, which you can choose to be a vanilla block or a Custom Block.<br>
You can also specify the **delay** after which the regeneration will start.<br>
You can specify `no-regen` in the command to disable the respective block regeneration. 

### Mining Spread
Players can have the Mining Spread stat. It If you are familiar with Mining Spread in Hypixel Skyblock, it works just the same. If not, then here's how it works:<br>
Mining spread makes adjacent blocks break when mining a block with the `enableMiningSpread` property enabled. By default, blocks with the same ID can be broken by Mining Spread, but you can add other compatible blocks 
with the `miningSpreadCompatibleBlocks` block property. The Mining Spread stat adds another broken block every `mining-spread-divisor` and a chance for another one with what's left over (just like Mining Fortune does with drops). Blocks can also specify 
the `miningSpreadResistance` property, which just divides the Player's Mining Spread by its value and uses that for calculating the amount of blocks to break.<br> 
The Mining Spread properties are set using the `/advmining block edit <block-id> mining-spread` command.

### Can Break
The Can Break stat is a list of Custom Block IDs and can be applied to any kind of item.
Custom Blocks can specify the `requiresCanBreak` property, which when enabled will allow the block to be broken ONLY if the Player has a `CanBreak` stat that contains that Block's ID.
Tools have a special stat called `toolCanBreakExclusive` which makes the tool able to mine ONLY the Blocks specified in its CanBreak instead of adding to the player's total Can Break list.

### Uses Durability
Tools can have the `UsesDurability` stat, which when true will make the tool loose Vanilla Durability when mining blocks (Mining Spread also counts).

### Default Blocks and Tools
The plugin has a system for setting a normal block type to be a custom block. To set a default block use `/advmining block set-default`. E.g. `/advmining block set-default minecraft:stone stone_block` will make all stone be the `stone_block` Custom Block.<br>
The same can be done with Items and Tools. The command `/advmining tool set-default` sets an Item to always have the specified stats. E.g. `/advmining tool set-default minecraft:breeze_rod 2137 6 pickaxe` will make every breeze rod have 2137 mining speed, 6 breaking power and be the pickaxe tool type. The tool type is optional.<br>
All default blocks and tools can be overridden by placing a custom block or setting the tool with the command.

### Integrations With Other Plugins
Integrations with each of the plugins have to be enabled in the config to work!

#### PlaceholderAPI
The PlaceholderAPI integrations adds two kinds of placeholders:<br>
* `player_<stat>` - Returns the specified stat of the player. Example: `advancedmining_player_mining_speed` returns the Player's Mining Speed
* `tool_<stat>` - Returns the specified stat of the item the player is currently holding in their main hand. Example: `advancedmining_tool_breaking_power` returns the Player's Tool's Breaking Power
<br>
The `<stat>` names are the same as the names in the item edit command but all lowercase and with words separated by `_`.

#### WorldGuard
This one is simple. If It's enabled AdvancedMining will respect Build and Break permissions in WorldGuard regions.
This means that Players won't be able to even begin mining Custom Blocks if they don't have permission to Mine Blocks.

#### ExecutableEvents and ExecutableItems
If these integrations are enabled AdvancedMining will trigger `CUSTOM_TRIGGER` Activators in the respectable plugins with the id
`advancedmining_custom_block_break` when a Custom Block is broken and `advancedmining_custom_block_place` when a Custom Block is placed.<br>
The exact commands are:
* `ee run-custom-trigger trigger:advancedmining_custom_block_break [Player] [CustomBlockID] [X] [Y] [Z] [World] [IsFromMiningSpread]`
* `ei run-custom-trigger trigger:advancedmining_custom_block_break player:<Player> [CustomBlockID] [X] [Y] [Z] [World] [IsFromMiningSpread]`
* `ee run-custom-trigger trigger:advancedmining_custom_block_place [Player] [CustomBlockID] [X] [Y] [Z] [World]`
* `ei run-custom-trigger trigger:advancedmining_custom_block_place player:<Player> [CustomBlockID] [X] [Y] [Z] [World]`
  <br>
  The things in brackets are arguments that you can refer to with %argN% where N is a number starting from 0. See [The Documentation](https://splugins.net/docs/tools-for-all-plugins-score/custom-triggers) for more details.<br>
  Note that the triggers you create must be of the type `CUSTOM_TRIGGER` and what matters is their ID, so the value below the `Activators:` line (Its `Activator0` by default) needs to be either `run-custom-trigger trigger:advancedmining_custom_block_break`
  or `advancedmining_custom_block_place`. There can be multiple of them and all of them will run.

#### MMOItems
The MMOItems integration registers Custom Stats corresponding to all the stats in AdvancedMining. You can set them on items and they should just work. If they don't, make a Bug Report.<br>
This integration also requires you to add some lines to the MMOItems config. Quoting [The MMOItems Documentation](https://docs.phoenixdevt.fr/mmoitems/api/new-stats#registering-a-stat):<br>
Add your stat to your current lore format. You can do this by opening language/lore-format.yml and adding one line there; for example, - '#attack-damage#' is the line for the Attack Damage stat.
<br>
Edit your stats.yml configuration section and add the required translations here; for instance you'd add attack-damage: '&3 &7➸ Attack Damage: &f{value}' for the Attack Damage stat.
<br> The stat names should be like in the item edit command but with some modifications. E.g. mining-speed, has-silk-touch

### Custom Textures
The **Custom Texture** property you can optionally specify works by summoning an Item Display entity at the block's location. The entity displays an item with the `item_model` data component. The block property itself is just the key:value of the texture. <br>
This means that if you have a give command like this:<br>
`/give ExamplePlayer minecraft:stick[minecraft:item_model="foo:bar"]`<br>
Which gives you a stick with a block texture applied correctly, you set the `texture` property to `foo:bar`. If the property is set the entity will automatically be summoned when the block is placed and removed when the block is broken. Of course this requires a correctly made resource pack.<br>
When a custom block texture is set the **Icon Material** is used for the block break effect and giving the block to a player with the default command.<br>
If you have a custom texture applied to a block the **Material** needs to be set to something transparent (like glass), otherwise the display entity will be black and will not respond to light level changes.<br>
The summoned display entities have the following tags so you can manipulate them easily:
* `advmining_block`
* `advmining_block_{blockId}`
* `advmining_block_loc_{x}_{y}_{z}`

Example of a working custom texture:<br>
[![FTMvqk7.md.png](https://iili.io/FTMvqk7.md.png)](https://freeimage.host/i/FTMvqk7)<br>
[![FTMv3rl.md.png](https://iili.io/FTMv3rl.md.png)](https://freeimage.host/i/FTMv3rl)<br>
[![FTMvK22.md.png](https://iili.io/FTMvK22.md.png)](https://freeimage.host/i/FTMvK22)<br>


## Miscellaneous

### Other commands
There are other commands not mentioned above:<br>
`/advmining block give` gives you a placeable Custom Block<br>
`/advmining block set-hand` sets the id of the block you're holding<br>
`/advmining block place` places a Custom Block at the given location<br>
`/advmining block fill` fills a given area with the specified custom block. You can optionally specify a block to replace<br>
`/advmining reload` reloads the plugin's config, all the Blocks, Block Drops and default Tools and Blocks
`/advmining item hand update-placeholders` updates PlaceHolderAPI placeholders in the held item's lore.
`/advmining item print-stats [item/player]` prints either the Player's stats or the stats of the item the player is holding

### Planned / Considered Features
Currently, I am considering adding the following features:
* Optional keeping of the mining progress when the player stops mining a block and starts mining it again (with the same tool) [Added in v1.1]
* Optional allowing the player to mine multiple blocks at once when the above feature is enabled [Added in v1.1]
* Configurable progress bar color [Added in v1.1]

I am of course open to suggestions, so if you have any, create an Issue (with the Enhancement tag).

### Notes

Blocks that break instantly, such as TNT or slime may behave weirdly when the `break-vanilla-blocks` option is set to true.


## API For Developers

The plugin has an api that allows developers to customize the plugin's behavior. To use it for now you have to add the plugin jar as a dependency (maybe I'll make a repository at some point). I tried to document the plugin somewhat to make it understandable.
### The Main Things
The main things you will be interacting with are the **CustomBlock** class and the **BlockDrops** class.<br>
The CustomBlock class represents a Custom Block and all of its properties. It has methods to place and retrieve placed blocks and do some other things. To have a block work you need to either put it in the `CustomBlock.loadedBlocks()` map or use an Event.<br>
The BlockDrops class represents a Block Drops object and all of its properties. Among other things it has a method to roll the drops it contains. To have a block drop work you need to either put it in the `BlockDrops.loadedDrops()` map or use an Event.<br>

There also is the `BlockDataStorage` class which is used to store data about blocks in the Chunk's `PersistentDataContainer`. You can use the `getDataContainer(Block)` method to get a `PersistentDataContainer` linked to the block. Note that changes to that container aren't saved, you must use `setDataContainer()` to save the changes. There is a utility method to edit the container: `editDataContainer()` which takes a lambda. This class is useful and unrelated to this specific plugin, so you may copy and use it in your own projects, which need to store data in Blocks.

### Events
There are three events the API has:
* `CustomBlockBreakEvent` is fired when a Custom Block is broken. It has the Player, Block and Custom Block. In this event you can set the BlockDrops object used for block drops (set it to null if you don't want drops). You can also set if the block break effect should be played and if the custom block id should be removed from the physical block. If the event is canceled the block doesn't break and the breaking progress is reset.
* `CustomBlockBreakStartEvent` is fired when a Player starts mining a Custom Block. It has the Player who is breaking the block, and the physical Block which is being broken. In this event you can set the CustomBlock object of the broken block and the mining stats (Mining Speed, Breaking Power and Tool Type). If this event is canceled the block mining process doesn't start.
* `CustomBlockBreakProgressEvent` is fired every tick when a Custom Block is being mined. It has the Player, Block, Custom Block and the current Tick of the mining process. In this event you can set the overall progress of the block mining (from the block's strength to 0), the progress that will be done this tick and the block's destroy stage (the cracking animation, value from 0.0 to 1.0). If this event is canceled, the mining won't progress this tick.<br>

This example code makes the mining animation appear backwards:
```
@EventHandler
public void onBlockDamage(@NotNull CustomBlockBreakProgressEvent event) {

    event.setBreakStage(1 - event.breakStage());
    
}
```

And this example increments the Mining Speed by 420 if the mined block's id is "cinema":
```
@EventHandler
public void onCustomBlockBreakStart(@NotNull CustomBlockBreakStartEvent event) {

    if (event.getCustomBlock().id().equals("cinema"))
        event.setMiningSpeed(event.getMiningSpeed() + 420);

}
```

