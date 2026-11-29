# SpectatorPlus

SpectatorPlus is a Minecraft mod designed to enhance the spectator mode experience by providing additional information
about the player being spectated. With SpectatorPlus, you can gain insights into the spectated player's held item,
health, hotbar contents, food level, and experience points. Additionally, it fixes a few longstanding Minecraft bugs
with spectator mode.

![Screenshot showing two Minecraft instances, one spectating the other](img/demo.png?raw=true)

## Credits

SpectatorPlus was created by [hpfxd](https://github.com/hpfxd). This repository is a fork of the original
[hpfxd/SpectatorPlus](https://github.com/hpfxd/SpectatorPlus), updated for Minecraft 26.3. All credit for the original
mod goes to them.

## Features

- Show the held item, hands, and health of the spectated player
  - Hands follow the spectated player's skin, main arm, swing and item use animations, view bobbing, and lighting
  - Also works with shader packs when [Iris](https://modrinth.com/mod/iris) is installed
- Use the spectated player's held item for the crosshair and attack indicator, including the longer attack range of
  items such as spears
- Show the hotbar, health, food, and experience of the spectated player *(Server-side required)*
- Show the currently open screen of the spectated player, such as when opening a chest, furnace, crafting table, or crafter *(Server-side required)*
  - If the spectated player has the client-side mod installed as well, it can also show when they open their inventory
  - Additionally, when pressing the normal inventory keybind, the spectated player's inventory will be opened
  - Currently this feature is only supported on servers running Paper
- Allow continuing to spectate even when the player teleports far away or between worlds *(Server-side required)*
    - This is a fix for [MC-107113](https://bugs.mojang.com/browse/MC-107113)
    - Even works for clients without the mod installed!

In order for all of the mod's features to be enabled, the mod needs to be installed on the server side as well.
This is because Minecraft normally does not send some needed data to clients. Fabric and Paper are supported for the
server-side.

## Requirements

SpectatorPlus currently targets **Minecraft 26.3** and requires **Java 25**.

### Fabric

- [Fabric Loader](https://fabricmc.net/) 0.20.1 or newer
- [Fabric API](https://modrinth.com/mod/fabric-api)
- Optional: [Cloth Config](https://modrinth.com/mod/cloth-config) and [Mod Menu](https://modrinth.com/mod/modmenu)
  for the in-game configuration screen

### Paper

- [Paper](https://papermc.io/) 26.3

## Building

```sh
./gradlew build
```

The Fabric mod and Paper plugin jars are written to `fabric/build/libs/` and `paper/build/libs/`.

To start a local Paper 26.3 test server with the plugin installed, run `./gradlew :spectatorplus-paper:runServer`. The
server runs in `paper/run/`. For a Fabric development client, run `./gradlew :spectatorplus-fabric:runClient`.

## Permissions

SpectatorPlus has permissions included that you can use to control which players receive extra information about the
player they are spectating. **By default, all players have access to all information and no setup is required.** If you
would like to change this, you can use a permissions plugin/mod such as [LuckPerms](https://luckperms.net/). On Fabric,
SpectatorPlus uses [fabric-permissions-api](https://github.com/lucko/fabric-permissions-api/) to check permissions.

| Permission                      | Description                                                                                   |
|---------------------------------|-----------------------------------------------------------------------------------------------|
| `spectatorplus.sync.experience` | Allows the player to receive the experience value of the spectated target                     |
| `spectatorplus.sync.food`       | Allows the player to receive the food value of the spectated target                           |
| `spectatorplus.sync.hotbar`     | Allows the player to receive the hotbar items and selected slot of the spectated target       |
| `spectatorplus.sync.inventory`  | Allows the player to receive the full inventory of the spectated target when a screen is open |
| `spectatorplus.sync.screen`     | Allows the player to receive the open screen of the spectated target (e.g. a chest)           |
