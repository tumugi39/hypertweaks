# Hyper Tweaks

[![CurseForge](https://img.shields.io/badge/CurseForge-Hyper%20Tweaks-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/hypertweaks)

**Hyper Tweaks** は、シングルプレイや権限管理されたマルチプレイサーバー向けに作られた、チート＆便利（QoL）機能集 MOD です。  
Minecraft **26.4.1 / 1.21.1** の **Fabric** および **NeoForge** の両方に対応しています。

すべての機能は「シングルプレイ」または「サーバー側導入＋権限許可制」で動作するため、未導入のマルチサーバーに誤ってチート効果が適用されることはありません。

---

## 機能一覧

専用 GUI からカテゴリ別に ON/OFF や数値調整ができます。

### 移動 (Movement)
| 機能名 | ID | 説明 | 調整パラメータ |
| :--- | :--- | :--- | :--- |
| **サバイバル飛行** | `flight` | サバイバルモードでも飛行でき、クリエイティブ中の飛行速度も調整できます（無効化後 5 秒間は落下ダメージ無効） | 速度倍率 (`x1.0` 〜 `x6.0`) |
| **移動速度ブースト** | `speed_boost` | 歩行およびダッシュ時の移動速度を強化します | 倍率 (`x1.0` 〜 `x4.0`) |
| **落下ダメージ無効** | `no_fall` | 落下によるダメージを完全に無効化します | なし |
| **ステップアシスト** | `step_assist` | ジャンプせずに段差を自動で登れるようにします | 高さ (`1.0` 〜 `3.0` ブロック) |
| **瞬間移動** | `teleport` | 実行キーを押すと照準先の安全な空間へ瞬間移動します（個別実行キー割り当て可） | 最大距離 (`8` 〜 `128` ブロック) |

### 戦闘 (Combat)
| 機能名 | ID | 説明 | 調整パラメータ |
| :--- | :--- | :--- | :--- |
| **攻撃力増加** | `attack_damage` | プレイヤーの攻撃ダメージを倍率強化します | 倍率 (`x1.5` 〜 `x10.0`) |
| **攻撃速度ブースト** | `attack_speed` | 武器の攻撃クールダウン速度を倍率強化します | 倍率 (`x1.5` 〜 `x5.0`) |
| **遠距離武器の高速チャージ** | `fast_charge` | 弓・クロスボウ・トライデントの引き絞り／装填速度を倍率強化します | 倍率 (`x1.5` 〜 `x5.0`) |
| **経験値ブースト** | `xp_boost` | 経験値オーブ回収時の獲得経験値を倍率増加します | 倍率 (`x2` 〜 `x10`) |
| **ドロップ増加** | `drop_boost` | モブ討伐時のアイテムドロップ抽選回数を増やします | 倍率 (`x2` 〜 `x5`) |
| **モブステルス** | `mob_stealth` | 敵対モブに視認・ターゲットされなくなります（ON 時に既存ターゲットも解除） | なし |
| **ノックバック無効** | `no_knockback` | 攻撃や爆発によるノックバックを完全に無効化します | なし |

### プレイヤー (Player)
| 機能名 | ID | 説明 | 調整パラメータ |
| :--- | :--- | :--- | :--- |
| **無敵モード** | `god_mode` | あらゆるダメージを無効化します | なし |
| **空腹なし** | `no_hunger` | 満腹度と隠し満腹度を常に最大で維持します | なし |
| **キープインベントリ** | `keep_inventory` | 死亡時にアイテムと経験値を失わなくなります（初期解放） | なし |
| **フルブライト** | `fullbright` | ポーションエフェクトなしで暗闇をなくし、視界を明るく保ちます | なし |
| **X-Ray** | `xray` | 対象ブロック以外（草・花・水含む）を完全透過し、鉱石種類別の色分け枠線と自動明視で分かりやすく表示します | なし（GUI の「対象設定」ボタンから自由に追加・ON/OFF・枠線切替可） |
| **水中・溶岩視界クリア** | `clear_vision` | 水中および溶岩内の霧・オーバーレイを取り除き、視界をクリアにします | なし |
| **耐久値無限** | `unbreakable` | 使用しているツール・武器・防具の耐久値が減らなくなります | なし |

### 便利 (Utility)
| 機能名 | ID | 説明 | 調整パラメータ |
| :--- | :--- | :--- | :--- |
| **アイテムマグネット** | `item_magnet` | 周囲のドロップアイテムと経験値オーブを自動回収します（捨てた直後・スニーク中・インベントリ満杯時は停止） | 半径 (`4` 〜 `24` ブロック) |
| **リーチ延長** | `extended_reach` | ブロック操作とエンティティ攻撃の射程を延長します | 延長距離 (`+1` 〜 `+15` ブロック) |
| **高速採掘** | `fast_break` | ブロックの採掘・破壊速度を大幅に上げます | 倍率 (`x1.5` 〜 `x10.0`) |
| **一括破壊** | `vein_mine` | 隣接する鉱石や原木をまとめて連鎖破壊します（スニーク中は一時無効） | 最大数 (`8` 〜 `128` ブロック) |
| **一括破壊: 全ブロック対象** | `vein_mine_all` | ON にすると鉱石・原木以外の任意の同種ブロックも一括破壊対象にします | なし |
| **範囲破壊** | `area_mine` | 掘った面を中心に周囲の平面にある同種ブロックをまとめて破壊します（スニーク中は一時無効） | 範囲 (`3x3` / `5x5` / `7x7`) |
| **右クリック収穫＆再植え付け** | `right_click_harvest` | 成熟した作物を右クリックで収穫し、自動で植え直します（初期解放） | なし |
| **採掘時自動精錬** | `auto_smelt` | 銅・鉄・金鉱石（深層岩含む）と古代の残骸のドロップをすべて自動精錬し経験値も生成します（シルクタッチ優先） | なし |
| **自動補充** | `auto_refill` | ブロック・食料・ツール等の手元アイテムを使い切ったり破損した際、インベントリから自動補充します（オフハンド対応） | なし |
| **精錬速度ブースト** | `smelting_boost` | 周囲 16 ブロック以内のかまど・溶鉱炉・燻製器の精錬速度を強化します | 倍率 (`x2` 〜 `x10`) |
| **成長速度ブースト** | `growth_boost` | 周囲 16 ブロック以内の作物・苗木・サトウキビ・ネザーウォート等の成長を加速します | 倍率 (`x2` 〜 `x10`) |
| **ダイレクト作業台** | `direct_crafting_table` | 作業台を持たずに設定 GUI や個別キーから直接開けます | なし |
| **ダイレクト金床** | `direct_anvil` | 壊れない金床を設定 GUI や個別キーから直接開けます | なし |
| **ダイレクトエンダーチェスト** | `direct_ender_chest` | エンダーチェストを持たずに設定 GUI や個別キーから直接開けます | なし |
| **環境コントロール** | `environment_control` | 専用メニューから時間・天気の変更と固定ができます（**シングルプレイ限定**） | なし |

### 専用ブロック
- **アイテム複製機 (`hypertweaks:item_duplicator`)**
  - ワールドに設置して右クリックで専用 GUI を開き、左の原本スロットに置いたアイテムを右スロットから無限取り出し、または **`+1` / `+1スタック` / `満タン`** ボタンで複製できます。
  - クリエイティブタブ「機能ブロック」またはサバイバルのクラフトレシピ（四隅にダイヤモンド ×4、上下左右にエンダーアイ ×4、中央にネザライトインゴット ×1）から入手可能。破壊して回収できます（適正ツール: ツルハシ）。
  - サーバー側で権限チェックが行われ、`disabledTweaks` に `"item_duplicator"` を追加すると無効化できます。
- **簡易ゴミ箱 (`hypertweaks:trash_can`)**
  - ワールドに設置して右クリックで 27 スロットの専用 GUI を開き、入れたアイテムを **GUI を閉じた瞬間に即時削除**（「今すぐ削除」ボタンでの即時消去も可能）できます。ホッパーからの搬入による自動破棄にも対応しています。
  - クリエイティブタブ「機能ブロック」または鉄取得段階でクラフト可能（上段に鉄インゴット ×3、中段左右＋下段に丸石 ×5）。破壊して回収できます（適正ツール: ツルハシ）。
  - サーバー側で権限チェックが行われ、`disabledTweaks` に `"trash_can"` を追加すると無効化できます。
- **アンエンチャントテーブル (`hypertweaks:disenchanting_table`)**
  - エンチャントテーブル風の 3/4 高さブロック。装備・ツール・エンチャント本と通常の本を入れて、付与されたエンチャントを本へ抽出できます（「1つずつ抽出」／「すべて一括」切替および **`<` / `>` ボタンによる抽出対象エンチャントの選択**が可能）。
  - 抽出時にはバニラの砥石相当の**経験値オーブが返還**され、GUI に返還予定量が表示されます。
  - サバイバルモードでは呪い系エンチャント (`#minecraft:curse`) の解除はデフォルトで無効化されています（クリエイティブまたは `allowCurseDisenchantInSurvival: true` で許可）。
  - クリエイティブタブ「機能ブロック」またはクラフトレシピ（上中央: 砥石、中段: 本＋エンチャントテーブル＋本、下段: 黒曜石 ×3）で入手可能。`disabledTweaks` に `"disenchanting_table"` を追加すると無効化できます。
- **経験値貯蔵庫 (`hypertweaks:xp_storage`)**
  - レベルではなく**総経験値ポイント**単位で損失なく経験値を出し入れできる専用 UI を備えています（`+100` / `+1000` / `1 Lv` / `すべて` による預け・引き出し）。破壊しても貯蔵中の経験値を保持し、アイテムのツールチップに貯蔵量が表示されます。
  - クリエイティブタブ「機能ブロック」またはクラフトレシピ（鉄インゴット ×4 + ガラス ×4 + 中央にエメラルド ×1）で入手可能。`disabledTweaks` に `"xp_storage"` を追加すると無効化できます。
- **湧き潰しブロック (`hypertweaks:spawn_blocker`)**
  - 設置したチャンク内の敵対モブの自然スポーン（隣接チャンクからの集団スポーンはみ出し含む）を停止します。右クリックで現在の稼働チャンクを確認でき、四隅と外周に数秒間枠線を表示します。ワールド再起動後も維持されます。
  - クラフトレシピ（上段: ラピスラズリ＋グロウストーンダスト＋ラピスラズリ、中段: アメジストのかけら＋ダイヤモンド＋アメジストのかけら、下段: 鉄インゴット ×3）で入手可能。ピストン移動不可、`disabledTweaks` (`"spawn_blocker"`)・サーバー権限チェック対応。
- **チャンクローダー (`hypertweaks:chunk_loader`)**
  - 設置したチャンクをワールド／サーバー稼働中に強制ロードし続けます（破壊・爆発時は即時解除、複数個設置時の参照カウント管理および定期整合性検証あり）。右クリックで稼働チャンクの四隅と外周に数秒間枠線を表示します。
  - クラフトレシピ（上段: 黒曜石＋ネザライトインゴット＋黒曜石、中段: エンダーアイ＋ロードストーン＋エンダーアイ、下段: 黒曜石 ×3）で入手可能。ピストン移動不可、`maxChunkLoadersPerPlayer` による 1 人あたりの設置上限管理および `disabledTweaks` (`"chunk_loader"`) に対応しています。

---

## サバイバル解放条件

サバイバルモードではバランス調整のため、一部の強力な機能は初期状態で「未解放（OFF）」となっており、ワールド内で該当アイテム（または進捗）を取得するとそのワールドで恒久的に解放され、以降はいつでも ON/OFF できるようになります（クリエイティブモードでは最初からすべて解放されます）。

| 解放 Phase | デフォルト条件（アイテムまたは進捗など） | デフォルトで解放される機能 |
| :--- | :--- | :--- |
| **Phase 0（初期解放）** | 条件なし（ワールド開始時から利用可能） | ステップアシスト (`step_assist`)、キープインベントリ (`keep_inventory`)、フルブライト (`fullbright`)、アイテムマグネット (`item_magnet`)、一括破壊 (`vein_mine`)、右クリック収穫＆再植え付け (`right_click_harvest`) |
| **Phase 1** | 丸石・石を入手（または進捗「石器時代」） | 移動速度ブースト (`speed_boost`)、X-Ray (`xray`)、一括破壊: 全ブロック対象 (`vein_mine_all`)、自動補充 (`auto_refill`)、ダイレクト作業台 (`direct_crafting_table`※) |
| **Phase 2** | 鉄インゴットを入手（または進捗「金属を手に入れる」） | サバイバル飛行 (`flight`)、落下ダメージ無効 (`no_fall`)、攻撃力増加 (`attack_damage`)、遠距離武器の高速チャージ (`fast_charge`)、ノックバック無効 (`no_knockback`)、空腹なし (`no_hunger`)、水中・溶岩視界クリア (`clear_vision`)、リーチ延長 (`extended_reach`)、高速採掘 (`fast_break`)、範囲破壊 (`area_mine`)、採掘時自動精錬 (`auto_smelt`)、精錬速度ブースト (`smelting_boost`)、成長速度ブースト (`growth_boost`) |
| **Phase 3** | ダイヤモンドを入手（または進捗「ダイヤモンド！」） | 瞬間移動 (`teleport`)、攻撃速度ブースト (`attack_speed`)、経験値ブースト (`xp_boost`)、ドロップ増加 (`drop_boost`)、モブステルス (`mob_stealth`)、ダイレクト金床 (`direct_anvil`※)、ダイレクトエンダーチェスト (`direct_ender_chest`※) |
| **Phase 4** | ネザライトインゴットを入手 **または** エンドラ討伐＆帰還 | 無敵モード (`god_mode`)、耐久値無限 (`unbreakable`)、環境コントロール (`environment_control`・シングルプレイ限定) |

※ダイレクト系機能は各 Phase 到達に加え、該当アイテムを最低 1 回クラフトまたは入手している必要があります（既存ワールド向けにバニラ統計も参照します）。  
上位の Phase を達成すると、下位の Phase（例: Phase 4 達成時は Phase 1〜3 を含む）も一括で解放されます。解放状態および到達済み Phase はワールドごとに `<world>/data/hypertweaks-unlocks.json` へ保存されます。サーバー設定 `requireUnlockInSurvival` を `false` にすると条件なしで解放できます。また、`hypertweaks-server.json` の `tweakPhases` と `phaseConditions` から各機能の割り当て Phase や条件をサーバーごとにカスタマイズ可能です。

---

## 操作方法

- **専用設定画面を開く**: デフォルト **`H`** キー（ゲーム内の「操作設定」→「Hyper Tweaks」から変更可能）、または NeoForge の「Mods」画面／Fabric の「Mod Menu」（任意導入）の設定ボタンから開けます。
- **解放済みフィルター**: カテゴリタブ列右端の **`解放済み: ON / OFF`** ボタンで、現在のワールドで解放済みの機能のみに絞り込んで表示できます。
- **個別トグルキー**: 各機能それぞれにトグル用キーバインドが用意されています（デフォルト未割り当て）。キーで切り替えるとアクションバーに状態が表示されます。
- **すべて OFF**: GUI 下部のボタンから有効中の機能を一括で OFF にできます。
- **参加時に自動復元**: 前回の設定をワールド／許可サーバー参加時に自動で復元するかどうかを GUI 下部から切り替えられます。

---

## マルチプレイ・権限仕様

Hyper Tweaks はサーバー同意・権限管理を前提とした設計になっています。

- **サーバー未導入時**: サーバーへの接続自体は通常通り可能ですが、フルブライトを含む**すべての機能が自動ロック**されます。
- **権限のリアルタイム検証**: クライアントからの設定変更や毎 tick の処理でサーバー側でも権限を検証します。途中で `/deop` などにより権限を失った場合は即座に効果が解除されます。
- **ログアウト時のリセット**: サーバー切断・ワールド退出時にクライアント側の許可状態は即座にクリアされます。

### サーバー設定 (`config/hypertweaks-server.json`)
初回起動時に自動生成されます。

```json
{
  "allowSingleplayerOwner": true,
  "requireUnlockInSurvival": true,
  "allowCurseDisenchantInSurvival": false,
  "requiredPermissionLevel": 2,
  "maxChunkLoadersPerPlayer": 4,
  "allowedPlayers": [],
  "disabledTweaks": [],
  "tweakPhases": {
    "flight": 2,
    "god_mode": 4
  },
  "phaseConditions": {
    "phase_1": {
      "items": ["minecraft:stone"],
      "itemTags": ["minecraft:stone_tool_materials", "minecraft:stone_crafting_materials"],
      "advancements": ["minecraft:story/mine_stone"],
      "requireEndReturn": false,
      "description": ""
    }
  }
}
```
（※実際には全機能分の `tweakPhases` と `phase_1`〜`phase_4` の `phaseConditions` が自動生成されます。0.9.x 以前の設定ファイルを読み込んだ場合も不足分を自動補完し、`phase_5` / 値 `5` は Phase 4 扱いで安全に読み込んで後方互換を維持します。）

- `allowSingleplayerOwner`: シングルプレイのワールドオーナーに無条件で許可するか（デフォルト: `true`）。`false` にするとシングルプレイでも権限レベル判定に従います。
- `requireUnlockInSurvival`: サバイバルモードで対象機能の段階的解放条件を必須にするか（デフォルト: `true`）。`false` にすると最初から全機能が解放されます。
- `allowCurseDisenchantInSurvival`: サバイバルモードでアンエンチャントテーブルによる呪い系エンチャントの抽出を許可するか（デフォルト: `false`）。
- `requiredPermissionLevel`: 使用に必要な OP 権限レベル（`0` 〜 `4`、デフォルト: `2`）。`0` にするとサーバー内の全員が使用可能になります。
- `maxChunkLoadersPerPlayer`: プレイヤー 1 人あたりが設置できるチャンクローダーの上限数（デフォルト: `4`、`-1` で無制限）。
- `allowedPlayers`: OP 権限がなくても使用を許可するプレイヤーの UUID またはプレイヤー名（MCID）のリスト。
- `disabledTweaks`: サーバー全体で個別禁止したい機能の ID リスト（例: `["god_mode", "flight"]`）。
- `tweakPhases`: 各機能 ID に割り当てる解放 Phase（`0` = 初期解放、`1` 〜 `4` = Phase 1〜4）。
- `phaseConditions`: `phase_1` 〜 `phase_4` の解放条件（所持アイテム `items`、アイテムタグ `itemTags`、進捗 `advancements`、エンドラ討伐＆帰還判定 `requireEndReturn`、GUI 表示用の任意テキスト `description`）。

### 管理コマンド (OP 権限レベル 2 以上)
- `/hypertweaks reload`: `config/hypertweaks-server.json` を再読み込みし、オンライン中の全プレイヤーへ即時同期します。
- `/hypertweaks phase list`: 現在のサーバー設定における各 Phase（Phase 0〜4）の解放条件と、各 Phase に割り当てられている機能の一覧を表示します。
- `/hypertweaks phase reset`: `config/hypertweaks-server.json` の Phase 設定（`tweakPhases`・`phaseConditions`）のみを現バージョンのデフォルトへ戻して保存し、オンライン中の全プレイヤーへ即時同期します（Phase 以外の設定は維持）。
- `/hypertweaks status [<player>]`: 指定プレイヤー（省略時は自分）の権限・到達済み Phase・解放済み／未解放機能を確認します。
- `/hypertweaks reset <targets>`: 対象プレイヤーの解放状態をリセットします。
- `/hypertweaks unlock <targets> all`: 対象プレイヤーの全機能・全 Phase を解放します。
- `/hypertweaks unlock <targets> phase <1..4>`: 対象プレイヤーの指定 Phase までを一括解放します。
- `/hypertweaks unlock <targets> tweak <tweak_id>`: 対象プレイヤーの指定機能のみを個別解放します。
- `/hypertweaks unlock <targets> recheck`: 対象プレイヤーの解放条件を現在の進捗・インベントリから再判定します。

### クライアント設定 (`config/hypertweaks-client.json`)
GUI やキーバインドで変更した各機能の ON/OFF 状態、スライダーの数値、`autoRestoreOnJoin` の設定、および X-Ray で表示するブロック ID リスト（`xrayBlocks`）が保存されます。

---

### 対応バージョン・更新方針

| Minecraft | サポート状況 | 動作要件 | 備考 |
| :--- | :--- | :--- | :--- |
| **`26.4.1`** | **Latest（更新対象）** | Java 25 / Fabric Loader 0.20.1+ / NeoForge 26.4.1+ | 最新版向けブランチ。次の Minecraft バージョンが出次第、新しい最新版へ移行します |
| **`1.21.1`** | **更新対象** | Java 21+ / Fabric Loader 0.16.9+ / NeoForge 21.1.80+ | しばらく継続してアップデートを行います |
| `26.4` | 更新終了 | Java 25 / Fabric Loader 0.20.1+ / NeoForge 26.4+ | 既存リリース版の配布のみ（新規アップデートは行いません） |

[CurseForge](https://www.curseforge.com/minecraft/mc-mods/hypertweaks) からダウンロードしたローダーに対応する JAR ファイルを `mods` フォルダに入れて起動してください。マルチプレイで使用する場合は、クライアントとサーバーの両方に導入する必要があります。

Fabric版は [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) が必須です。

---

## 開発・ビルド方法

本プロジェクトは MultiLoader 構成を採用しています。

- `common/`: Fabric / NeoForge 共通の本体コード・Mixin・翻訳リソース（開発用モジュールのため配布不要）
- `fabric/`: Fabric 向けエントリーポイント・イベント・ネットワーキング結線
- `neoforge/`: NeoForge 向けエントリーポイント・イベント・ネットワーキング結線

### ビルドコマンド
```bash
# Fabric / NeoForge 両方ビルド
./gradlew build

# キャッシュを削除した後にビルド
./gradlew clean build
```

### 自動テストコマンド (GameTest)
```bash
# Fabric GameTest 実行
./gradlew :fabric:runGameTest

# NeoForge GameTest 実行
./gradlew :neoforge:runGameTestServer

# Fabric / NeoForge 両方の GameTest を一括実行
./gradlew runGametests
```

ビルドが成功すると、配布用の JAR ファイルが以下に出力されます。
- `fabric/build/libs/hypertweaks-fabric-<version>.jar`（例: `hypertweaks-fabric-1.0.0+26.4.1.jar`）
- `neoforge/build/libs/hypertweaks-neoforge-<version>.jar`（例: `hypertweaks-neoforge-1.0.0+26.4.1.jar`）

---

## 更新履歴

変更履歴は [CHANGELOG.md](CHANGELOG.md) をご覧ください。

---

## 生成 AI の利用について

本 MOD のコンセプト・方向性の決定・ブロックテクスチャおよび MOD アイコンは作者が作成していますが、コード・翻訳・ドキュメントなどの実装の大半は生成 AI（**Google Antigravity**）を用いて開発しています。

---

## ライセンス

このプロジェクトは **CC0-1.0** ライセンスの下で公開されています。詳細は [LICENSE](LICENSE) をご覧ください。
