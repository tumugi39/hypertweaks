# Hyper Tweaks

**Hyper Tweaks** is a MultiLoader (**Fabric** & **NeoForge**) collection of cheat and quality-of-life (QoL) tweaks designed for **singleplayer** and **permission-controlled multiplayer servers**.

> **Multiplayer Safety First:** Every single feature — including client-side visuals like Fullbright and X-Ray — is strictly gated by server-side consent and permissions. If a server does not have Hyper Tweaks installed, **all features are automatically locked**.
>
> **Feedback & Support:** Bug reports and feature suggestions are welcome on [GitHub Issues](https://github.com/tumugi39/hypertweaks/issues).

---

## Key Features

Manage every tweak from a dark-themed in-game GUI (**`H`** by default) with category tabs, ON/OFF toggles, parameter sliders, and optional per-tweak keybinds.

### Movement
- **Survival Flight (`flight`)**: Creative-style flying in Survival mode with adjustable flight speed (`x1.0` – `x6.0`), also adjusting Creative flying speed when enabled (5s fall damage immunity when disabled).
- **Speed Boost (`speed_boost`)**: Multiplies walking and sprinting movement speed (`x1.0` – `x4.0`).
- **No Fall Damage (`no_fall`)**: Completely negates all fall damage.
- **Step Assist (`step_assist`)**: Automatically step up blocks without jumping (`1.0` – `3.0` blocks).
- **Teleport (`teleport`)**: Press the trigger key to blink to a safe spot along your sightline (`8` – `128` blocks max distance).

### Combat
- **Attack Damage (`attack_damage`)**: Multiplies attack damage (`x1.5` – `x10.0`).
- **Attack Speed (`attack_speed`)**: Multiplies attack cooldown speed (`x1.5` – `x5.0`).
- **Fast Ranged Charge (`fast_charge`)**: Speeds up drawing/loading bows, crossbows, and tridents (`x1.5` – `x5.0`).
- **XP Boost (`xp_boost`)**: Multiplies experience points gained from XP orbs (`x2` – `x10`).
- **Drop Boost (`drop_boost`)**: Multiplies mob loot table drops (`x2` – `x5`).
- **Mob Stealth (`mob_stealth`)**: Prevents hostile mobs from seeing or targeting you (clears existing targets when enabled).
- **No Knockback (`no_knockback`)**: Completely negates knockback from attacks and explosions.

### Player
- **God Mode (`god_mode`)**: Invulnerability against all incoming damage.
- **No Hunger (`no_hunger`)**: Keeps food and saturation permanently full.
- **Keep Inventory (`keep_inventory`)**: Keeps your items and experience on death (unlocked from start).
- **Fullbright (`fullbright`)**: Eliminates darkness evenly without potion effects.
- **X-Ray (`xray`)**: Renders non-target terrain (including foliage and water) transparent with color-coded ore outlines, automatic full lighting, and an in-game **X-Ray Target Blocks** GUI to search and toggle any block.
- **Clear Fluid Vision (`clear_vision`)**: Removes fog and overlays while submerged in water or lava.
- **Unbreakable (`unbreakable`)**: Prevents durability loss on tools, weapons, and armor.

### Utility
- **Item Magnet (`item_magnet`)**: Pulls nearby dropped items and XP orbs toward you (`4` – `24` blocks; avoids freshly dropped items and pauses while sneaking or when inventory is full).
- **Extended Reach (`extended_reach`)**: Extends block interaction and entity attack reach (`+1` – `+15` blocks).
- **Fast Break (`fast_break`)**: Boosts block mining and breaking speed (`x1.5` – `x10.0`).
- **Vein Mine (`vein_mine`)**: Chain-mines connected ores and logs (`8` – `128` blocks max; pauses while sneaking).
- **Vein Mine: All Blocks (`vein_mine_all`)**: Expands Vein Mine to match any connected identical block.
- **Area Mine (`area_mine`)**: Breaks identical blocks in a `3x3`, `5x5`, or `7x7` plane around the mined face (pauses while sneaking).
- **Right-Click Harvest (`right_click_harvest`)**: Harvests mature crops with right-click and automatically replants them (unlocked from start).
- **Auto-Smelt (`auto_smelt`)**: Automatically smelts all drops from mined Copper, Iron, and Gold Ores (including Deepslate variants) as well as Ancient Debris with smelting XP (Silk Touch takes priority).
- **Auto-Refill (`auto_refill`)**: Automatically refills depleted or broken items (blocks, food, tools, etc.) from your inventory in both main hand and offhand.
- **Smelting Boost (`smelting_boost`)**: Speeds up Furnaces, Blast Furnaces, and Smokers within 16 blocks (`x2` – `x10`).
- **Growth Boost (`growth_boost`)**: Accelerates growth of crops, saplings, sugar cane, nether wart, and more within 16 blocks (`x2` – `x10`).
- **Direct Crafting Table / Anvil / Ender Chest (`direct_crafting_table`, `direct_anvil`, `direct_ender_chest`)**: Open a Crafting Table, non-breaking Anvil, or your Ender Chest directly from the GUI or optional keybinds without carrying the block.
- **Environment Control (`environment_control`)** *(Singleplayer Only)*: Change and lock world time and weather from a dedicated menu. Automatically locked (and active locks released) on multiplayer servers or when opening to LAN.

### Special Blocks
- **Item Duplicator (`hypertweaks:item_duplicator`)**:
  - Place in the world and right-click to open its GUI. Place a template item in the source slot to take unlimited copies or use the **`+1` / `+1 Stack` / `Fill`** buttons.
  - Obtainable from the **Functional Blocks** creative tab or via a Survival crafting recipe (4 Diamonds in corners, 4 Eyes of Ender on edges, 1 Netherite Ingot in the center). Mineable with a pickaxe.
  - Respects server permissions and can be disabled individually via `disabledTweaks` (`"item_duplicator"`).
- **Trash Can (`hypertweaks:trash_can`)**:
  - 27-slot disposal block whose contents are immediately deleted as soon as you close the GUI (also includes a **Clear** button). Supports hopper insertion for automatic item voiding.
  - Obtainable from **Functional Blocks** or crafted with 3 Iron Ingots + 5 Cobblestone. Respects server permissions and `"trash_can"` in `disabledTweaks`.
- **Disenchanting Table (`hypertweaks:disenchanting_table`)**:
  - Styled as a 3/4-height Enchanting Table color variant; extracts enchantments from tools, armor, weapons, or multi-enchant books onto regular books (toggleable **One by One** / **Extract All** modes, plus **`<` / `>`** target selection) while refunding XP orbs. Curses cannot be removed in Survival by default (`allowCurseDisenchantInSurvival: false`).
  - Crafted with a Grindstone, 2 Books, an Enchanting Table, and 3 Obsidian. Respects server permissions and `"disenchanting_table"` in `disabledTweaks`.
- **XP Storage (`hypertweaks:xp_storage`)**:
  - Dedicated UI to store and withdraw exact **total XP points** without level conversion loss (`100` / `1000` / `1 Lv` / `All`). Preserves stored XP when mined and re-placed and displays stored XP in the item tooltip.
  - Crafted with 4 Iron Ingots, 4 Glass, and 1 Emerald. Respects server permissions and `"xp_storage"` in `disabledTweaks`.
- **Spawn Blocker (`hypertweaks:spawn_blocker`)**:
  - Disables natural hostile mob spawning (including pack spills from neighboring chunks) in the chunk where it is placed and persists across world restarts. Right-click to inspect status and display temporary chunk border highlights; piston-immovable.
  - Crafted with Lapis Lazuli, Glowstone Dust, Amethyst Shards, a Diamond, and Iron Ingots. Respects server permissions and `"spawn_blocker"` in `disabledTweaks`.
- **Chunk Loader (`hypertweaks:chunk_loader`)**:
  - Force-loads its chunk while the world/server is running, automatically re-applying on restart and cleanly unloading on break, explosion, `/setblock`, or config reload (piston-immovable). Right-click to display temporary chunk border highlights.
  - Crafted with Obsidian, a Netherite Ingot, Eyes of Ender, and a Lodestone (Top: Obsidian + Netherite Ingot + Obsidian, Middle: Eye of Ender + Lodestone + Eye of Ender, Bottom: 3 Obsidian). Supports server-wide per-player limits (`maxChunkLoadersPerPlayer`, default `4`, `-1` for unlimited) and `"chunk_loader"` in `disabledTweaks`.

### Survival Unlock Progression (Phase 1–4)
- Starter QoL tweaks are available immediately (**Phase 0**: `step_assist`, `keep_inventory`, `fullbright`, `item_magnet`, `vein_mine`, `right_click_harvest`), while stronger Survival tweaks unlock progressively per world upon reaching milestone items, advancements, or End completion (fully customizable via `tweakPhases` and `phaseConditions` in `hypertweaks-server.json`):
  - **Phase 1** (Cobblestone/Stone): `speed_boost`, `xray`, `vein_mine_all`, `auto_refill`, `direct_crafting_table` *(also requires crafting/obtaining a Crafting Table)*
  - **Phase 2** (Iron Ingot): `flight`, `no_fall`, `attack_damage`, `fast_charge`, `no_knockback`, `no_hunger`, `clear_vision`, `extended_reach`, `fast_break`, `area_mine`, `auto_smelt`, `smelting_boost`, `growth_boost`
  - **Phase 3** (Diamond): `teleport`, `attack_speed`, `xp_boost`, `drop_boost`, `mob_stealth`, `direct_anvil` *(also requires crafting/obtaining an Anvil)*, `direct_ender_chest` *(also requires crafting/obtaining an Ender Chest)*
  - **Phase 4** (Netherite Ingot or Ender Dragon defeat & return): `god_mode`, `unbreakable`, `environment_control` *(Singleplayer only)*
- Reaching a higher Phase automatically unlocks all lower Phases as well; Creative mode and `requireUnlockInSurvival: false` bypass this. Admin commands (`/hypertweaks reload`, `phase list`, `phase reset`, `status`, `reset`, `unlock`) are available for server operators.

---

## Controls & GUI

- **Open Menu**: Press **`H`** (rebindable under *Controls → Hyper Tweaks*), or click **Config** from NeoForge's **Mods** screen or Fabric's **Mod Menu** (optional). Each card clearly indicates why any locked tweak is unavailable (Not in World, Not Installed on Server, No Permission, Singleplayer Only, Disabled by Server Config, or Progression/Item requirements).
- **Unlocked Filter (`Unlocked: ON / OFF`)**: Filter each category tab to show only currently unlocked tweaks.
- **Individual Toggle Keys**: Every tweak has its own optional toggle keybind with action bar feedback.
- **Disable All**: Quickly turn off all active tweaks from the bottom bar.
- **Auto Restore**: Choose whether your enabled tweaks automatically restore when rejoining a world or permitted server.
- **Localization**: Built-in **English (`en_us`)** and **Japanese (`ja_jp`)** support.

---

## Server Permissions & Configuration

Hyper Tweaks validates permissions on the server in real time:
- **Server without Hyper Tweaks**: Players can still join normally, but all features are locked.
- **Live Permission Checks**: Revoking OP (e.g., `/deop`) immediately disables active tweaks.
- **Clean Disconnect**: Client permission state resets immediately upon leaving a world or server.

### Server Config (`config/hypertweaks-server.json`)
Automatically generated on first launch:

```json
{
  "allowSingleplayerOwner": true,
  "requireUnlockInSurvival": true,
  "allowCurseDisenchantInSurvival": false,
  "requiredPermissionLevel": 2,
  "maxChunkLoadersPerPlayer": 4,
  "allowedPlayers": [],
  "disabledTweaks": []
}
```

- `allowSingleplayerOwner`: Automatically allow the world owner in singleplayer (default: `true`).
- `requireUnlockInSurvival`: Require item/advancement unlock progression in Survival mode (default: `true`).
- `allowCurseDisenchantInSurvival`: Allow removing curse enchantments in Survival via the Disenchanting Table (default: `false`).
- `requiredPermissionLevel`: Minimum OP permission level required (`0` – `4`, default: `2`; set to `0` to allow all players).
- `maxChunkLoadersPerPlayer`: Maximum Chunk Loaders each player can place (`4` by default, `-1` for unlimited).
- `allowedPlayers`: List of player UUIDs or usernames allowed to use tweaks without OP.
- `disabledTweaks`: List of tweak IDs or special block IDs (`"item_duplicator"`, `"spawn_blocker"`, `"chunk_loader"`, etc.) disabled server-wide.
- `tweakPhases` & `phaseConditions`: Customize each tweak's assigned Phase (`0`–`4`) and unlock requirements (`items`, `itemTags`, `advancements`, `requireEndReturn`, `description`) with `/hypertweaks reload` live reload support, `/hypertweaks phase list` to inspect current assignments/conditions, and `/hypertweaks phase reset` to restore current version defaults.

### Client Config (`config/hypertweaks-client.json`)
Stores your toggle states, slider values, `autoRestoreOnJoin` preference, and custom `xrayBlocks` list.

---

## Requirements & Installation

| Minecraft | Support Status | Java | Fabric (Fabric API required) | NeoForge |
| :--- | :--- | :--- | :--- | :--- |
| **`26.4.1`** | **Active (Latest)** | Java `25+` | Fabric Loader `0.20.1+` | NeoForge `26.4.1+` |
| **`1.21.1`** | **Active** | Java `21+` | Fabric Loader `0.16.9+` | NeoForge `21.1.80+` |
| `26.4` | Maintenance Ended | Java `25+` | Fabric Loader `0.20.1+` | NeoForge `26.4+` |

- **Update Policy**: Actively maintained for the **latest Minecraft version** (currently `26.4.1`) and **`1.21.1`**. Older versions (such as `26.4`) remain available for download but no longer receive updates.
- **Fabric**: Requires **Fabric API** matching your Minecraft version. 
- **NeoForge**: No extra dependencies required.
- **Multiplayer**: Must be installed on **both Client and Server**.

---

## 日本語概要 (Japanese Overview)

**Hyper Tweaks** は、シングルプレイや権限管理されたマルチサーバー向けのチート＆QoL 機能集 MOD です（Minecraft `26.4.1`（最新）・`1.21.1` 対応／`26.4` は更新終了・Fabric／NeoForge 両対応）。

- **移動**: サバイバル飛行、移動速度ブースト、落下ダメージ無効、ステップアシスト、瞬間移動
- **戦闘**: 攻撃力増加、攻撃速度ブースト、遠距離武器の高速チャージ、経験値ブースト、ドロップ増加、モブステルス、ノックバック無効
- **プレイヤー**: 無敵モード、空腹なし、キープインベントリ、フルブライト、対象ブロックを GUI から自由に設定できる X-Ray、水中・溶岩視界クリア、耐久値無限
- **便利**: アイテムマグネット、リーチ延長、高速採掘、一括破壊（鉱石・原木／全ブロック）、範囲破壊（`3x3`〜`7x7`）、右クリック収穫＆再植え付け、採掘時自動精錬、自動補充、精錬速度ブースト、成長速度ブースト、ダイレクト作業台／金床／エンダーチェスト、環境コントロール（シングル限定）
- **専用ブロック**: アイテム複製機 (`hypertweaks:item_duplicator`)、簡易ゴミ箱 (`hypertweaks:trash_can`)、アンエンチャントテーブル (`hypertweaks:disenchanting_table`)、経験値貯蔵庫 (`hypertweaks:xp_storage`)、湧き潰しブロック (`hypertweaks:spawn_blocker`)、チャンクローダー (`hypertweaks:chunk_loader`)
- **サバイバル段階解放 (Phase 1〜4)**: 初期解放に加え、石 (Phase 1)・鉄 (Phase 2)・ダイヤ (Phase 3)・ネザライトまたはエンドラ討伐＆帰還 (Phase 4) に応じて強力機能を段階解放（サーバー設定で割り当てや条件を自由に変更可能、`/hypertweaks` 管理コマンド対応）
- **安心の権限管理**: シングルプレイまたはサーバー導入＋OP/ホワイトリスト許可制。MOD 未導入のサーバーでは全機能が自動でロックされます。
- **AI 利用の開示**: 方向性の決定とブロックテクスチャ・アイコン以外は Google Antigravity（生成 AI）を用いて開発しています。

---

## AI Disclosure

While the mod's concept, direction, block textures, and mod icon were created by the author, most of the implementation — including code, translations, and documentation — was generated with **Google Antigravity** (generative AI). All screenshots shown on this page are real in-game captures.

---

## License

Released under **CC0-1.0**. Source code and issue tracker are available on [GitHub](https://github.com/tumugi39/hypertweaks).