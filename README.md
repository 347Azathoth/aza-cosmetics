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

- 16 cubes, one 256x256 texture
- Java Block/Item format, every element stays inside the -16..32 model bounds
- `head` display scale is set to 4, which works out to roughly 12 blocks tall in game

Files:

- `gm_robe.bbmodel` - Blockbench project, edit this one
- `gm_robe.json` - exported Java item model
- `gm_robe.png` - texture
- `preview/` - screenshots

More views: [angle](cosmetics/gm-robe/preview/angle.png), [back](cosmetics/gm-robe/preview/back.png).

### Adding it to a server

Requirements: [CosmeticsCore](https://cosmeticscore.devs.beer/), ItemsAdder and the CosmeticsCore Editor extension for Blockbench.

1. Open `gm_robe.bbmodel` in Blockbench.
2. Use the `CosmeticsCore` menu to preview the model on the player and adjust its position. Keep the scale equal on all three axes (4 is the maximum).
3. Export the body cosmetic variants into your `plugins` folder.
4. Run `/iazip`, send the resource pack to players, then `/cosmeticsconfig cosmetics reload`.

Example entry in `plugins/CosmeticsCore/cosmetics/`:

```yaml
cosmetics:
  cosmetics_gm_robe:
    enabled: true
    display_name: "<red>GM Robe"
    type: BODY_ITEM
    model:
      wear: cosmetics:gm_robe
      gui: cosmetics:gm_robe
```

CosmeticsCore has no size or height option in its config. Both come from the model, so change them in Blockbench and export again.

### Restricting it to one player

Give the permissions to a single player and to no group:

```
/lp user <player> permission set cosmeticscore.user.cosmetics.wear.cosmetics_gm_robe true
/lp user <player> permission set cosmeticscore.user.cosmetics.seeingui.cosmetics_gm_robe true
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
