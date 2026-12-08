# Installing the GM Robe on a server

Target setup: CosmeticsCore 1.3.12 with ItemsAdder 4.0.16 on Paper 1.21.11. ProtocolLib is required by CosmeticsCore.

The files in this folder have not been tried on a live server yet, so expect to adjust the position (see below).

## Steps

1. Copy the `plugins` folder from here into the server root and merge it with the existing `plugins` folder. It only adds new files:
   - `plugins/ItemsAdder/contents/aza/` - models, texture and item config
   - `plugins/CosmeticsCore/cosmetics/aza/gm_robe.yml` - the cosmetic entry
2. Run `/iazip` and wait for ItemsAdder to finish building the resource pack.
3. Run `/cosmeticsconfig cosmetics reload`.
4. Give yourself the permissions (LuckPerms example):

   ```
   /lp user <player> permission set cosmeticscore.user.cosmetics.wear.gm_robe true
   /lp user <player> permission set cosmeticscore.user.cosmetics.seeingui.gm_robe true
   ```

5. Equip it from `/cosmetics`, or force it with `/cosmetics <player> add gm_robe`.

To keep the robe private, give those permissions to one player only and to no group. Operators and players with `*` will have it as well.

## Adjusting height and size

CosmeticsCore has no size or height option. Both live in the `display.head` block of each model in `plugins/ItemsAdder/contents/aza/resourcepack/assets/aza/models/body/`:

```json
"head": {"rotation": [0, 0, 0], "translation": [0, -41.6, 0], "scale": [1.3, 1.3, 1.3]}
```

- `translation[1]` moves the robe up (higher number) or down. 16 units are one block before scaling.
- `scale` is the size, same value on all three axes, 4 at most.
- If the robe faces backwards, set `rotation` to `[0, 180, 0]`.

There are four files because CosmeticsCore uses a different model depending on the client version and on who is looking:

| File | Used for |
| --- | --- |
| `gm_robe.json` | other players, client 1.20.1 and older |
| `gm_robe_normal_2.json` | other players, client 1.20.2 and newer |
| `gm_robe_self.json` | the wearer, client 1.20.1 and older |
| `gm_robe_self_2.json` | the wearer, client 1.20.2 and newer |

On a 1.21.11 server the two that matter are `gm_robe_normal_2.json` and `gm_robe_self_2.json`. After every edit run `/iazip` again.

## Player scale attribute

CosmeticsCore 1.3.12 does not read the player's `scale` attribute, so the robe keeps its size when the player is made bigger or smaller. Matching it needs either a model per size or a small companion plugin.
