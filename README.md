# aza-cosmetics

Blockbench cosmetics for Minecraft servers running CosmeticsCore, plus the small plugins that go with them. Shared in case anyone finds them useful.

## Contents

| Path | What it is |
| --- | --- |
| `cosmetics/gm-robe` | Hooded crimson robe with gold trim, body cosmetic |
| `plugins/RobeDrip` | Paper plugin that makes blood (or slime) drip from under the wearer |

## GM Robe

![GM Robe, front view](cosmetics/gm-robe/preview/front.png)

A faceless hooded robe with wide sleeves, white gloves and a floating `347Aza` name tag above the hood.

- 31 cubes, one 512x512 texture
- Java Block/Item format, every element stays inside the -16..32 model bounds
- One body from the shoulders to the hem, slanted panels on all four sides and a closed hem underneath

Files:

- `gm_robe.bbmodel` - Blockbench project, edit this one
- `gm_robe.json` - exported Java item model
- `gm_robe.png` - texture
- `preview/` - screenshots
- `backup-v4/` - the earlier, flatter version of the model

More views: [angle](cosmetics/gm-robe/preview/angle.png), [side](cosmetics/gm-robe/preview/side.png), [back](cosmetics/gm-robe/preview/back.png).

Ready-to-upload server files (ItemsAdder pack and CosmeticsCore entry, sized to the player) are in [`server-files`](server-files/INSTALL.md).

### Adding it to a server

Requirements: [CosmeticsCore](https://cosmeticscore.devs.beer/) (with ProtocolLib) and ItemsAdder.

1. Copy the `plugins` folder from [`server-files`](server-files) into the server root.
2. Run `/iazip`, then `/cosmeticsconfig cosmetics reload`.
3. Equip it from `/cosmetics`, or with `/cosmetics <player> add gm_robe`.

The entry that ends up in `plugins/CosmeticsCore/cosmetics/aza/gm_robe.yml`:

```yaml
cosmetics:
  gm_robe:
    enabled: true
    display_name: "<red>GM Robe"
    type: BODY_ITEM
    model:
      gui: aza:gm_robe
      normal: aza:gm_robe
      normal_2: aza:gm_robe_normal_2
      self: aza:gm_robe_self
      self_2: aza:gm_robe_self_2
```

CosmeticsCore has no size or height option in its config. Both come from the `display.head` block of the model files; [INSTALL.md](server-files/INSTALL.md) explains how to change them.

### Restricting it to one player

Give the permissions to a single player and to no group:

```
/lp user <player> permission set cosmeticscore.user.cosmetics.wear.gm_robe true
/lp user <player> permission set cosmeticscore.user.cosmetics.seeingui.gm_robe true
```

## RobeDrip

Drops spawn under the player, fall with gravity and splash when they hit the ground. Built for Paper 1.21.11, Java 21.

The effect is shown for players listed under `owners` in `config.yml` or holding `robedrip.use`. It does not check whether the robe is equipped.

### Commands

| Command | Description | Permission |
| --- | --- | --- |
| `/robedrip on` / `off` / `toggle` | Turn your own effect on or off | `robedrip.use` or listed owner |
| `/robedrip status` | Show whether the effect is on | `robedrip.use` or listed owner |
| `/robedrip reload` | Reload `config.yml` | `robedrip.admin` |

Alias: `/drip`.

### Configuration

```yaml
owners:
  - 347Aza
color: "#7A0C12"      # blood; try "#3FA03A" for green slime
drop-size: 1.3
drops-per-tick: 0.6   # about 12 drops per second
radius: 1.2
start-height: 0.9
gravity: 0.03
splash:
  particles: 6
  block: REDSTONE_BLOCK
```

The full file with comments is in `plugins/RobeDrip/src/main/resources/config.yml`.

### Building

With JDK 21 and Gradle installed:

```
cd plugins/RobeDrip
gradle build
```

Without JDK 21, `python build.py` compiles with `javac --release 21` against the Paper API found in the local Maven repository. The jar ends up in `build/libs/`.

## Status

Work in progress. The model and the plugin have not been tested on a live server yet.

## Author

347Aza
