# Wayfarer Potions

Wayfarer Potions 2.0 adds four brewable teleportation potions to Minecraft on Fabric and NeoForge.

| Potion | Brew an Awkward Potion with | Destination |
| --- | --- | --- |
| Home | Compass | Your last bed |
| Returning | Ender Pearl | Your last death |
| Wanderlust | Chorus Fruit | A random destination in the current dimension |
| Friendship (Unlinked) | Eye of Ender | An online player who accepts your request, after linking with a player head |

Brew Home, Returning, or Wanderlust with gunpowder for splash variants. These three potions have a three-second countdown before teleportation.

In Creative, find the potions under **Food & Drinks** or search by potion name. The `wayfarer:` namespace also finds them. Use `/give @s wayfarer:splash_home`, `/give @s wayfarer:splash_returning`, or `/give @s wayfarer:splash_wanderlust` to get the splash variants directly.

Wayfarer potions cannot be crafted into tipped arrows.

Splash potions affect players in the splash area, including the thrower if they are close enough. Each player hit by Home goes to their own recorded bed. Returning uses each player's own last death location, and Wanderlust selects a random destination separately for each player. A player without a recorded bed or death location stays in place when hit by the corresponding potion.

The group modes are off by default. Set `home.splashToThrowerBed` to `true`
to send players hit by a Home splash to the thrower's recorded bed. The splash
requires a player thrower with a recorded bed. Set
`wanderlust.splashSharedDestination` to `true` to send eligible players hit by
one splash to the same random destination. This uses Wayfarer's destination
search and cooldown, even with FTB Essentials installed. Returning stays
personal.

## Install

**Minecraft 26.4.1 is the main version for Wayfarer Potions 2.0.2** on both **Fabric** and **NeoForge**. Compatibility builds are also available for 26.4, 26.3, 1.21.11, and 1.21.1. Install the JAR for your Minecraft version and loader on both the client and server. Fabric requires Fabric Loader 0.20.1 or later and the Fabric API build for your Minecraft version.

See the [latest changes](CHANGELOG.md#202) and [download 2.0.2](https://github.com/ellireese/wayfarer-potions/releases/tag/v2.0.2).

| Minecraft | Java | Fabric API | NeoForge |
| --- | --- | --- | --- |
| 1.21.1 | 21 | 0.116.19+1.21.1 | 21.1.269 or later in the 21.1 series |
| 1.21.11 | 21 | 0.141.7+1.21.11 | 21.11.48 or later in the 21.11 series |
| 26.3 | 25 | 0.168.0+26.3 | 26.3.0.118 or later in the 26.3 series |
| 26.4 | 25 | 0.169.4+26.4 | 26.4.0.34-beta |
| 26.4.1 | 25 | 0.170.1+26.4.1 | 26.4.1.7-beta |

The 26.3 downloads have no Minecraft version suffix. The other downloads end in `-mc<version>.jar`.

To use the alternate bottle art, enable **Custom Wayfarer Potion Sprite** under **Options > Resource Packs**. Look for the Wayfarer Potions logo. The bundled pack starts disabled and includes updated sprites for the drinkable and splash versions of all four potions. With the pack off, both Friendship bottles use pink vanilla-style art. Linked Friendship bottles glint with either appearance.

When switching loaders on an existing world, player waypoint and cooldown data use the original loader's attachment storage. Record new bed and death waypoints after switching. Item, effect, and potion IDs are the same on both builds.

## Potion of Friendship

Brew an Awkward Potion with an Eye of Ender to make a Potion of Friendship
(Unlinked). Shapelessly craft it with a player head to bind the potion. A
profiled head binds by player UUID. A head renamed in an anvil binds by the
exact username written on it.

Use the linked potion while its target is online. The target gets a centered
**Teleport Request** dialog with **Accept**, **Decline**, and **Block** buttons.
The requester sees a 30-second countdown. An unanswered request expires. Keep
the bottle in the same hand while waiting. Only a successful teleport spends the
potion. The **Block** hover tooltip explains that blocking declines the current
request and prevents new requests from that player for 30 minutes, even if they
reconnect or the world restarts. Linked Friendship bottles glint. Friendship
has no cleric variant.

Set `friendship.splashEnabled` to `true` to brew Friendship with gunpowder.
You can convert a linked bottle or bind an unlinked splash bottle with a head
after brewing. The bottle is spent on throw. If the linked player is online,
they receive one request listing the eligible players caught in the splash.
Accepting teleports those players near them. **Block** applies to the thrower,
and players the recipient already blocked are excluded from the request.

Player head drops are off by default. Set `playerHeadDropsEnabled` to `true`
to allow players killed by another player to drop their named head with their
skin. `playerHeadDropChance` accepts a number from `0` (never) to `1` (every
eligible kill) and defaults to `0.5` (50%). Keep Inventory prevents the drop.

## Configure Potions

The first launch creates `config/wayfarer-potions.json`. On a dedicated server,
edit the server's file. In single-player, edit the file in your game instance.
Restart Minecraft or the server after editing.

The generated config uses `//` comments and groups each potion's notes above
its section. The file is still named `wayfarer-potions.json`. Select **JSON with
Comments (JSONC)** in your editor to highlight the comments. On startup, Wayfarer
reformats older configs and keeps existing setting values.
The settings below show the defaults.

```jsonc
{
  // Allows named heads to drop when one player kills another.
  "playerHeadDropsEnabled": false,
  // Chance per eligible kill when head drops are enabled. 0.5 means 50%.
  "playerHeadDropChance": 0.5,
  // Allows stacks of up to 16.
  "potionStackingEnabled": false,
  "home": {
    "enabled": true,
    "basePotion": "minecraft:awkward",
    "reagent": "minecraft:compass",
    "disabledDimensions": [],
    "clericTradeEnabled": true,
    "splashToThrowerBed": false
  },
  // Teleports each affected player to their last recorded death location.
  // enabled - Allows brewing, use, and cleric trades.
  // basePotion and reagent - Set the brewing ingredients.
  // disabledDimensions - Lists dimensions where the potion cannot be used.
  // clericTradeEnabled - Allows the Expert cleric trade.
  "returning": {
    "enabled": true,
    "basePotion": "minecraft:awkward",
    "reagent": "minecraft:ender_pearl",
    "disabledDimensions": [],
    "clericTradeEnabled": true
  },
  "wanderlust": {
    "enabled": true,
    "basePotion": "minecraft:awkward",
    "reagent": "minecraft:chorus_fruit",
    "disabledDimensions": [],
    "clericTradeEnabled": true,
    "splashSharedDestination": false
  },
  "friendship": {
    "enabled": true,
    "basePotion": "minecraft:awkward",
    "reagent": "minecraft:ender_eye",
    "disabledDimensions": [],
    "clericTradeEnabled": true,
    "splashEnabled": false
  }
}
```

Wayfarer potions are unstackable by default. Set `potionStackingEnabled` to
`true` to allow stacks of up to 16 for the drinkable and supported splash
variants. Existing stacks keep their contents and can be split. In multiplayer,
match the server setting in each client's config so inventory previews agree.

Use a registered potion ID for `basePotion` and a registered item ID for
`reagent`. Changes apply to the drinkable recipe and any direct splash recipe.
Gunpowder converts Home, Returning, Wanderlust, and (when enabled) Friendship
into their splash variants. Invalid recipe IDs fall back to the default recipe
and log a warning.

Set an entry's `enabled` to `false` to block brewing, cleric purchases,
Friendship linking where applicable, and teleportation for that potion. Existing
bottles remain in inventories and work again when the potion is re-enabled.

An Expert cleric can offer Home, Returning, or Wanderlust for 12 emeralds each.
Set `clericTradeEnabled` to `false` to stop clerics from selling that potion,
including in existing offers, while leaving brewing and use available. The
Friendship entry includes the same field and has no cleric offer.

`disabledDimensions` lists dimension IDs where the potion cannot be thrown,
drunk, or take effect. It checks the starting dimension and leaves travel into
that dimension available. Wanderlust retains its existing End restriction when
using its built-in random teleport.

## Build from Source

Install JDK 25 and set `JAVA_HOME` to it before running the Gradle wrapper. Also install JDK 21 to build the 1.21.x targets. Gradle finds it through Java toolchain discovery. The first build downloads Minecraft and the loader dependencies.

```sh
./gradlew build
./gradlew -PminecraftVersion=1.21.1 build
./gradlew -PminecraftVersion=1.21.11 build
./gradlew -PminecraftVersion=26.3 build
./gradlew -PminecraftVersion=26.4 build
```

The default target follows the newest supported Minecraft version, currently **26.4.1**. Use the version argument to build an older target. In PowerShell, use `./gradlew.bat` and quote each version argument, for example `'-PminecraftVersion=1.21.11'`. Find the release JARs in `fabric/build/libs/` and `neoforge/build/libs/`.

## Credits and License

Wayfarer Potions is by **Elli Reese** (ellireese@protonmail.me). Wayfarer Potions is licensed under the [MIT License](LICENSE). Reuse and redistribution require keeping the copyright and permission notices.
