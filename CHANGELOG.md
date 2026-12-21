# Changelog

このプロジェクトのすべての重要な変更はこのファイルに記録されます。  
フォーマットは [Keep a Changelog](https://keepachangelog.com/ja/1.1.0/) に基づき、バージョン番号は `<MAJOR>.<MINOR>.<PATCH>+<MC_VERSION>`（例: `0.1.0+26.4`）の形式で管理します。

## [1.1.0+26.4.1] - 2026-12-21

Minecraft `26.4.1`（Fabric / NeoForge MultiLoader・Java 25）向けの新機能追加・改善アップデートです。

### Added
- **新機能 6 種**:
  - **瞬間移動 (`teleport`)**（移動 / Phase 3 / 最大距離 `8`〜`128` ブロック）: 実行キーを押すと照準先の安全な空間（溶岩・炎・壁内部を回避）へ瞬間移動します。
  - **遠距離武器の高速チャージ (`fast_charge`)**（戦闘 / Phase 2 / 倍率 `x1.5`〜`x5.0`）: 弓・クロスボウ・トライデントの引き絞り／装填速度を倍率強化します。
  - **ノックバック無効 (`no_knockback`)**（戦闘 / Phase 2）: 攻撃や爆発によるノックバックを完全に無効化します。
  - **水中・溶岩視界クリア (`clear_vision`)**（プレイヤー / Phase 2）: 水中および溶岩内の霧・オーバーレイを取り除き、視界をクリアにします。
  - **耐久値無限 (`unbreakable`)**（プレイヤー / Phase 4）: ツール・武器・防具の耐久値が減らなくなります。
  - **成長速度ブースト (`growth_boost`)**（便利 / Phase 2 / 倍率 `x2`〜`x10`）: 周囲 16 ブロック以内の作物・苗木・サトウキビ・ネザーウォート等の成長を加速します。
- **稼働チャンク範囲の可視化**:
  - **湧き潰しブロック** および **チャンクローダー** を右クリックした際、稼働チャンクの四隅と外周に数秒間枠線を表示します（Gizmos 描画・フェードアウト付き）。
- **経験値貯蔵庫ツールチップ**:
  - アイテムのツールチップに貯蔵中の総経験値ポイントと相当レベルを表示します。
- **簡易ゴミ箱のホッパー搬入対応**:
  - ホッパーからのアイテム搬入を受け付け、即時破棄できるようになりました（`disabledTweaks` の `"trash_can"` 時は搬入拒否）。
- **アンエンチャントテーブルの抽出対象選択**:
  - `<` / `>` ボタンで抽出するエンチャントを個別に選択できるようになりました（1つずつ抽出モード時、ホバーでフル名ツールチップ表示）。

### Changed
- **一括破壊・範囲破壊のスニーク一時無効化**: `vein_mine` / `area_mine` ON 時でもスニーク中は通常の 1 ブロック採掘になります。
- **アイテムマグネットの改善**: スニーク中およびインベントリ満杯時（空きスロット・スタック余地ともになし）はアイテム吸引を一時停止します。
- **サバイバル飛行の落下ダメージ猶予**: サバイバル飛行が無効になった直後の 5 秒間、落下ダメージを無効化します。
- **モブステルスの既存ターゲット解除**: `mob_stealth` を ON にした瞬間に、すでにプレイヤーを狙っている周辺モブのターゲット・敵対状態を解除します。
- **「ブロック自動補充」を「自動補充」へ名称変更＆全アイテム対応**: ブロックだけでなく食料・投擲物・ツール破損時など、あらゆる手元アイテムの自動補充に対応しました（オフハンド対応）。

## [1.1.0+1.21.1] - 2026-12-21

Minecraft `1.21.1`（Fabric / NeoForge MultiLoader・Java 21）向けの新機能追加・改善アップデートです。`1.1.0+26.4.1` と同等の新機能 6 種・改善 9 項目を実装しています。

## [1.0.1+26.4.1] - 2026-12-18

Minecraft `26.4.1`（Fabric / NeoForge MultiLoader・Java 25）向けのアップデート版です。

### Added
- **Phase 設定の一覧表示コマンド (`/hypertweaks phase list`)**:
  - 現在のサーバー設定（`config/hypertweaks-server.json`）に基づき、サバイバル段階解放の有効／無効、各 Phase（Phase 0〜4）の解放条件、および各 Phase に割り当てられている機能一覧を表示する `/hypertweaks phase list` コマンドを追加しました（`disabledTweaks` に含まれる機能は取り消し線で表示）。
- **Phase 設定のデフォルト復元コマンド (`/hypertweaks phase reset`)**:
  - `config/hypertweaks-server.json` の Phase 設定（`tweakPhases`・`phaseConditions`）を現バージョンのデフォルト値へ戻して保存し、オンライン中の全プレイヤーへ即時同期する管理コマンド `/hypertweaks phase reset` を追加しました。
  - 権限設定・`allowedPlayers`・`disabledTweaks`・`maxChunkLoadersPerPlayer` など Phase 以外の設定は維持されます。

## [1.0.1+1.21.1] - 2026-12-18

Minecraft `1.21.1`（Fabric / NeoForge MultiLoader・Java 21）向けのアップデート版です。

### Added
- **Phase 設定の一覧表示コマンド (`/hypertweaks phase list`)**:
  - 現在のサーバー設定（`config/hypertweaks-server.json`）に基づき、サバイバル段階解放の有効／無効、各 Phase（Phase 0〜4）の解放条件、および各 Phase に割り当てられている機能一覧を表示する `/hypertweaks phase list` コマンドを追加しました（`disabledTweaks` に含まれる機能は取り消し線で表示）。
- **Phase 設定のデフォルト復元コマンド (`/hypertweaks phase reset`)**:
  - `config/hypertweaks-server.json` の Phase 設定（`tweakPhases`・`phaseConditions`）を現バージョンのデフォルト値へ戻して保存し、オンライン中の全プレイヤーへ即時同期する管理コマンド `/hypertweaks phase reset` を追加しました。
  - 権限設定・`allowedPlayers`・`disabledTweaks`・`maxChunkLoadersPerPlayer` など Phase 以外の設定は維持されます。

## [1.0.0+26.4.1] - 2026-12-18

Minecraft `26.4.1` (Fabric / NeoForge MultiLoader・Java 25) 向けの正式リリース版です。
`1.0.0-rc.1+26.4.1` を出した直後に Mod Menu が対応するのは何？
ちなみにNeoForge版は何にも変わってません。

### Changed
- **Mod Menu 連携の再有効化**:
  - Mod Menu が Minecraft `26.4.1` に正式対応したため、Mod Menu 連携を再有効化しました。

## [1.0.0-rc.1+26.4.1] - 2026-12-18 (Beta)

Minecraft `26.4.1` (Fabric / NeoForge MultiLoader・Java 25) 向けの一時対応版です。
基本的に `1.0.0+26.4` と同じ機能が使えます。
ちなみに珍しく変更部分はほぼ自力でコーディングしました

### Changed
- **Mod Menu 対応の一時停止**
  - 現時点で Minecraft `26.4.1` に Mod Menu が対応していないため、一時的に Mod Menu への連携を無効化しました。

## [1.0.0+1.21.1] - 2026-12-17

Minecraft `1.21.1`（Fabric / NeoForge MultiLoader・Java 21）向けの正式リリース版です。

### Added
- **Minecraft `1.21.1` 対応（Fabric / NeoForge）**:
  - `1.0.0` 相当の全 28 種チート＆QoL 機能、専用ブロック 6 種（アイテム複製機・簡易ゴミ箱・アンエンチャントテーブル・経験値貯蔵庫・湧き潰しブロック・チャンクローダー）、4 Phase サバイバル段階解放システム、および `/hypertweaks` 管理コマンドを実装。
  - Sodium / Iris Shaders 環境対応 X-Ray（3D 枠線ハイライト・自動明視含む）、Fabric Mod Menu / NeoForge Mods 画面からの設定 GUI 連携、および Fabric / NeoForge 共通 GameTest（7 項目）に対応。

## [1.0.0+26.4] - 2026-12-17

Minecraft `26.4`（Fabric / NeoForge MultiLoader）向けの正式リリース版です。

### Added
- **GUI 解放済み機能フィルター**:
  - 設定画面のカテゴリタブ列に **`解放済み: ON / OFF`**（英語: `Unlocked: ON / OFF`）トグルボタンを追加（`hypertweaks-client.json` の `showUnlockedOnly` に保存）。現在の解放状態に応じて利用可能な機能のみを表示でき、0 件時の空状態メッセージも表示。
- **Gradle GameTest・GitHub Actions CI**:
  - Fabric (`:fabric:runGameTest`)・NeoForge (`:neoforge:runGameTestServer`) 共通のサーバー自動テスト（7 項目）と統合タスク (`runGametests`)、および自動テスト／ビルド CI ワークフロー (`.github/workflows/ci.yml`) を追加（本番用 JAR には非同梱）。

### Changed
- **サバイバル解放段階を 4 Phase 制へ整理・再編**:
  - 旧 Phase 5（エリトラ条件）を廃止して **Phase 1〜4** に統一（Phase 4 は「ネザライトインゴット入手 または エンドラ討伐＆帰還」）。
  - デフォルト `tweakPhases` の再調整: `vein_mine_all` (`0` → `1`)、`area_mine` (`0` → `2`)、`extended_reach` (`0` → `2`)、`direct_ender_chest` (`4` → `3`・エンダーチェスト所持/クラフト条件は継続)、`environment_control` (`5` → `4`・シングルプレイ限定は継続)。
  - `/hypertweaks unlock <targets> phase <1..4>` の引数範囲を `1`〜`4` に統一。
  - **後方互換対応**: 旧 `hypertweaks-server.json` の `phase_5` や `tweakPhases` 値 `5`、および `hypertweaks-unlocks.json` の到達済み Phase `5` を読み込んだ場合はエラーにせず Phase 4 扱いへ安全マイグレーションし、既存の `0`〜`4` 個別設定値は上書きせず維持。
- **専用ブロックのクラフトレシピ＆解放進捗見直し**:
  - **アイテム複製機 (`hypertweaks:item_duplicator`)**: ダイヤモンド×4・エンダーアイ×4・ネザライトインゴット×1 へ改定し、レシピブック解放進捗 (`advancement/recipe/item_duplicator.json`) をネザライトインゴット取得連動へ変更。
  - **チャンクローダー (`hypertweaks:chunk_loader`)**: 上段 黒曜石＋ネザライトインゴット＋黒曜石、中段 エンダーアイ＋ロードストーン＋エンダーアイ、下段 黒曜石×3 へ改定。
- **範囲破壊 (`area_mine`) の同種ブロック限定化**:
  - 掘った元のブロックと同一種類のブロックのみを 3x3〜7x7 範囲破壊するよう変更（`vein_mine` 併用時の不要な周囲ブロック破壊を防止）。
- **テクスチャ・アイコン刷新**:
  - 全 6 種の専用ブロックテクスチャ（18 面）および MOD アイコンを自作画像へ差し替え、`README.md`・`docs/STORE_DESCRIPTION.md` の AI 開示文を更新。

### Fixed
- **Sodium + Iris Shaders 環境での X-Ray 互換性改善**:
  - `MixinBlockStateBase` とスレッド役割判定 (`XRayRenderContext`) により、Sodium / Iris 環境（シェーダーパック ON/OFF 共通）でも非対象ブロックおよび水を正しく透過し地中鉱石が暗くならないよう修正（統合サーバー処理・ワールド生成・クライアント水中物理には非干渉）。

## [0.9.7+26.4] - 2026-12-17 (Beta)

### Added
- **新専用ブロック 2 種**:
  - **湧き潰しブロック (`hypertweaks:spawn_blocker`)**（Phase 3 相当クラフト: 鉄インゴット・ラピスラズリ・グロウストーンダスト・アメジスト・ダイヤモンド）: 設置したチャンク内の敵対モブ自然スポーン（および隣接チャンクからの集団スポーンはみ出し）を停止し、ワールド再起動後も維持・破壊／爆発時は即座に解除。右クリックで稼働チャンクを確認でき、`disabledTweaks` (`"spawn_blocker"`)・サーバー権限チェック・ピストン移動不可に対応。
  - **チャンクローダー (`hypertweaks:chunk_loader`)**（Phase 4 相当クラフト: 黒曜石・エンダーアイ・ネザライトインゴット・ロードストーン）: 設置したチャンクをサーバー／ワールド稼働中に強制ロードし、再起動後の自動再適用・複数設置時の参照カウント管理・破壊／爆発／`/setblock` 時の確実な解除・200 tick ごとの整合性検証を実行。`hypertweaks-server.json` の `maxChunkLoadersPerPlayer`（デフォルト `4`、`-1` で無制限、旧設定との後方互換あり）によるプレイヤー別上限管理および `disabledTweaks` (`"chunk_loader"`)＋`/hypertweaks reload` の即時反映に対応。
- **レシピブック自動解放進捗 (`advancement/recipe/`)**:
  - 全 6 種の専用ブロック（`item_duplicator`, `trash_can`, `disenchanting_table`, `xp_storage`, `spawn_blocker`, `chunk_loader`）について、主要素材入手時にレシピブックへ自動登録される進捗を追加。

### Improved
- **GUI のロック理由表示・ボタン表記の整理**:
  - トグルボタンおよびカード下部の説明行で「ワールド未参加」「サーバー未導入」「権限なし」「サーバー設定で無効化 (`DISABLED` / `無効化`)」「シングルプレイ限定」「Phase／アイテム未解放」を色分けして明確に表示。
- **翻訳キー総点検 (`en_us.json` / `ja_jp.json`)**:
  - 全 260 キーの日英一致・未使用／未定義キーなし・プレースホルダー整合を確認。

## [0.9.3+26.4] - 2026-12-17 (Beta)

### Added
- **新機能 5 種（便利カテゴリ）**:
  - **精錬速度ブースト (`smelting_boost`)**（Phase 2 解放）: 周囲 16 ブロック以内にあるかまど・溶鉱炉・燻製器の精錬速度を `x2` 〜 `x10` 倍（デフォルト `x4`）に高速化。
  - **ダイレクト作業台 (`direct_crafting_table`)**（Phase 1 ＋ 作業台クラフト/入手で解放）: 所持不要で設定 GUI の「開く」または個別キー（デフォルト未割り当て）から作業台を直接オープン。
  - **ダイレクト金床 (`direct_anvil`)**（Phase 3 ＋ 金床クラフト/入手で解放）: 所持不要・破損なしで金床を直接オープン。
  - **ダイレクトエンダーチェスト (`direct_ender_chest`)**（Phase 4 ＋ エンダーチェストクラフト/入手で解放）: 所持不要でエンダーチェストを直接オープン。
  - **環境コントロール (`environment_control`)**（Phase 5 解放 / **シングルプレイ限定**）: 専用画面から時間プリセット／時刻スライダー／時間固定（`advance_time`）および天気切替／天気固定（`advance_weather`）を操作可能。専用サーバー・LAN 公開ではモードや設定に関係なく完全使用不可（LAN 公開時・機能 OFF 時・リセット時は固定を即時解除）。
- **追加解放条件（アイテム取得履歴＋バニラ統計参照）**:
  - ダイレクト系 3 機能に、Phase 到達に加えて該当アイテムのクラフト／取得履歴（インベントリ・バニラ統計・`hypertweaks-unlocks.json`）を条件として追加（0.9.0 / 0.9.1 との後方互換維持）。

### Changed
- **サバイバル飛行 (`flight`) のクリエイティブ対応**:
  - クリエイティブモード中も `flight` を ON にすることで、設定した速度倍率でクリエイティブ飛行スピードを調整できるように改善（OFF／権限剥奪時はクリエイティブ飛行状態を維持したまま通常速度 `0.05F` に復元）。
- **リーチ延長 (`extended_reach`) の上限調整**:
  - 延長距離の最大値を `+16` ブロックから **`+15`** ブロックに変更。

## [0.9.1+26.4] - 2026-12-16 (Beta)

### Added
- **Phase 4・Phase 5 を追加**:
  - **Phase 4**: ネザライトインゴット獲得、またはエンダードラゴン討伐＆エンドポータル帰還（`seenCredits`）で到達。
  - **Phase 5**: エリトラ獲得（または進捗 `minecraft:end/elytra`「空はどこまでも高く」）で到達。
- **サーバー側での Phase データ駆動カスタマイズ (`hypertweaks-server.json`)**:
  - `tweakPhases`（各機能の割り当て Phase `0`〜`5`）および `phaseConditions`（各 Phase の対象アイテム・アイテムタグ・進捗・エンド帰還判定・カスタム表示文）を追加。0.9.0 以前の設定ファイルを読み込んだ場合はデフォルト値を自動補完して後方互換を維持し、変更内容はクライアントへリアルタイム同期されます。
- **OP 向け管理コマンド (`/hypertweaks`)**:
  - `/hypertweaks reload`: `hypertweaks-server.json` を再読み込みしてオンライン中の全プレイヤーへ即時同期。
  - `/hypertweaks status [<player>]`: 対象プレイヤーの権限状態・到達済み最高 Phase・解放済み／未解放機能の一覧を表示。
  - `/hypertweaks reset <targets>`: 対象プレイヤーの解放状態をリセット（既存の達成済み進捗／エンド帰還で即座に再解放されないよう抑制記録し、インベントリ所有分や再達成分には反応）。
  - `/hypertweaks unlock <targets> <all|phase <1..5>|tweak <id>|recheck>`: 全解放、指定 Phase まで解放、個別機能解放、条件の再判定を実行。
- **MOD リストからの設定画面連携**:
  - NeoForge 標準の Mods 画面の「設定」ボタン、および Fabric の **Mod Menu**（任意導入・未導入時もそのまま動作）の設定ボタンから Hyper Tweaks の設定 GUI を開けるように対応。

### Changed
- **一部既存機能のデフォルト解放 Phase を見直し**:
  - X-Ray (`xray`): 初期解放 → **Phase 1**
  - サバイバル飛行 (`flight`): Phase 1 → **Phase 2**
  - 高速採掘 (`fast_break`): Phase 1 → **Phase 2**
  - 攻撃速度ブースト (`attack_speed`): Phase 2 → **Phase 3**
  - 無敵モード (`god_mode`): Phase 3 → **Phase 4**
- **採掘時自動精錬 (`auto_smelt`) の対象を鉱石 4 種に限定**:
  - 対象を「銅鉱石・鉄鉱石・金鉱石（深層岩バリアントを含む）・古代の残骸」に固定化し、幸運や複数ドロップを含むドロップ数すべてを精錬する仕様に変更。

## [0.9.0+26.4] - 2026-12-16 (Beta)

### Added
- **Beta フェーズへ移行**: Alpha から Beta (`0.9.0+26.4`) へアップデート。GitHub Actions のデフォルトリリース種別も `beta` に変更。
- **新機能 3 種（便利カテゴリ）**:
  - **右クリック収穫＆再植え付け (`right_click_harvest`)**（初期解放）: 成熟した作物・ネザーウォート・カカオを右クリックで収穫して自動植え直し。
  - **採掘時自動精錬 (`auto_smelt`)**（Phase 2 解放）: ブロック採掘時のドロップを自動精錬し、精錬経験値も生成（シルクタッチ付ツール使用時はシルクタッチを優先）。
  - **ブロック自動補充 (`auto_refill`)**（Phase 1 解放）: ブロック設置でスタックを使い切った際にインベントリから自動補充（メインハンド・オフハンド両対応）。
- **アンエンチャントテーブル (`hypertweaks:disenchanting_table`)**:
  - エンチャントテーブルの色違い（3/4 高さモデル＋紫系クロス＆水色ジェムテクスチャ）として実装。エンチャント付きアイテム／本から通常の本へエンチャントを抽出可能（「1つずつ抽出」／「すべて一括」切替対応）で、抽出時には経験値オーブも返還されます。
  - サバイバルでは呪い (`#minecraft:curse`) 解除をデフォルト禁止（サーバー設定 `allowCurseDisenchantInSurvival` で変更可、クリエイティブでは常に可能）。
  - レシピ: 砥石 ×1 + 本 ×2 + エンチャントテーブル ×1 + 黒曜石 ×3。`disabledTweaks` の `"disenchanting_table"` による無効化に対応。
- **経験値貯蔵庫 (`hypertweaks:xp_storage`)**:
  - 総経験値ポイント単位で損失なく出し入れできる専用 UI を実装（`+100` / `+1000` / `1 Lv` / `すべて`）。ブロックを破壊して回収しても貯蔵経験値を保持。
  - レシピ（Phase 2 相当・鉄インゴット ×4 + ガラス ×4 + エメラルド ×1）。`disabledTweaks` の `"xp_storage"` による無効化に対応。

### Changed
- **段階解放システムを Phase 制（Phase 1〜3）へ改称・上位達成時の一括解放に対応**: 石段階／鉄段階／ダイヤ段階をそれぞれ `Phase 1` / `Phase 2` / `Phase 3` に変更し、上位 Phase を達成した際に下位 Phase の機能もまとめて一括解放されるように改善。

## [0.8.3+26.4] - 2026-12-16 (Alpha Release)

### Added
- **「戦闘 (Combat)」カテゴリと戦闘系・快適系機能 6 種を追加**:
  - **攻撃力増加 (`attack_damage`)**（鉄段階解放）: 攻撃ダメージを `x1.5` 〜 `x10.0` 倍に強化。
  - **攻撃速度ブースト (`attack_speed`)**（鉄段階解放）: 攻撃クールダウン速度を `x1.5` 〜 `x5.0` 倍に強化。
  - **経験値ブースト (`xp_boost`)**（ダイヤ段階解放）: 経験値オーブ取得量を `x2` 〜 `x10` 倍に増加。
  - **ドロップ増加 (`drop_boost`)**（ダイヤ段階解放）: モブ討伐時のルートテーブルドロップ抽選を `x2` 〜 `x5` 倍に増加。
  - **モブステルス (`mob_stealth`)**（ダイヤ段階解放）: 敵対モブに視認・ターゲットされなくなる。
  - **キープインベントリ (`keep_inventory`)**（初期解放）: 死亡時にインベントリと経験値を保持。
- **簡易ゴミ箱ブロック (`hypertweaks:trash_can`)**:
  - 27 スロットの GUI に入れ、画面を閉じると即時削除（「今すぐ削除」ボタン付き）。
  - 機能ブロックタブおよび鉄段階のレシピ（鉄インゴット ×3 + 丸石 ×5）で入手可能。`disabledTweaks` に `"trash_can"` を追加して無効化可能。

## [0.8.2+26.4] - 2026-12-16 (Alpha Release)

### Added
- **サバイバル段階解放システム**: サバイバルモードでは以下の強力機能が初期状態「未解放（OFF）」となり、ワールド内で指定アイテム（または該当進捗）を取得するとそのワールドで恒久解放され、以降いつでも ON/OFF 可能になる仕組みを追加（クリエイティブモードでは即時解放）。解放状態は `<world>/data/hypertweaks-unlocks.json` に保存され、サーバー設定 `requireUnlockInSurvival` で無効化も可能。
  - **石段階（丸石・石 / 進捗「石器時代」）**: サバイバル飛行 (`flight`)、移動速度ブースト (`speed_boost`)、高速採掘 (`fast_break`)
  - **鉄段階（鉄インゴット / 進捗「金属を手に入れる」）**: 落下ダメージ無効 (`no_fall`)、空腹なし (`no_hunger`)
  - **ダイヤ段階（ダイヤモンド / 進捗「ダイヤモンド！」）**: 無敵モード (`god_mode`)

### Changed
- **アイテム複製機のクラフトレシピ軽量化**: 四隅「金インゴット」・上下左右「ダイヤモンド」・中央「エンダーパール」から、四隅「鉄インゴット」・上下左右「レッドストーンダスト」・中央「ダイヤモンド」へ変更。

## [0.8.0+26.4] - 2026-12-14 (Alpha Release)

### Fixed
- **X-Ray 設定画面・メイン GUI のスクロール端ボタン表示修正**: スクロールリストの上下端に掛かった行のトグルボタン・スライダーが消えてしまう不具合を修正し、リスト領域内で正しくクリッピング描画・クリック判定されるように改善。
- **機能説明文の折り返し表示**: メイン GUI で長い項目説明文が途中で切れていた問題を修正し、パネル幅拡大および複数行折り返し＋可変カード高さに対応。

### Changed
- **Mod アイコン同梱**: `assets/hypertweaks/icon.png` を参照するよう `fabric.mod.json` / `neoforge.mods.toml` を更新。

## [0.7.0+26.4] - 2026-12-14 (Internal Develop Ver)

### Added
- **一括破壊 (`vein_mine` / `vein_mine_all`)**: 隣接する鉱石・原木（設定で全ブロック対象に拡張可能）を最大 8〜128 ブロックまで連鎖破壊。
- **範囲破壊 (`area_mine`)**: 掘った面を中心に `3x3` / `5x5` / `7x7` の範囲を一括採掘。
- **X-Ray (`xray`)**: 鉱石・スポナー・チェスト・溶岩等以外（草・花・水含む）を完全透過表示。鉱石種類ごとの色分け枠線ハイライト、自動明視化、およびゲーム内から任意のブロックを検索・ON/OFFできる専用「X-Ray 対象ブロック設定」GUIを追加。
- **アイテム複製機ブロック (`hypertweaks:item_duplicator`)**: ワールドに設置して右クリックで専用 GUI を開き、原本スロットから無限取り出し＆`+1` / `+1スタック` / `満タン` ボタンで複製可能。機能ブロックタブ・サバイバルクラフトレシピ・ルートテーブル・ツルハシ適正タグを追加（サーバー権限・`disabledTweaks` による禁止対応）。

### Changed
- **メタデータ整備**: `fabric.mod.json` および `neoforge.mods.toml` に GitHub リポジトリ・Issue トラッカー URL を追加。

## [0.1.0+26.4] - 2026-12-10 (Internal Develop Ver)

### Added
- **MultiLoader 対応 (Minecraft 26.4)**: Fabric および NeoForge 両対応の基盤を構築。
- **全 10 種のチート・QoL 機能**:
  - **移動**: サバイバル飛行 (`flight`)、移動速度ブースト (`speed_boost`)、落下ダメージ無効 (`no_fall`)、ステップアシスト (`step_assist`)
  - **プレイヤー**: 無敵モード (`god_mode`)、空腹なし (`no_hunger`)、フルブライト (`fullbright`)
  - **便利**: アイテムマグネット (`item_magnet`)、リーチ延長 (`extended_reach`)、高速採掘 (`fast_break`)
- **専用カスタム GUI & キーバインド**:
  - `H` キーで開閉できるダークテーマの設定画面（カテゴリタブ、スクロール、ON/OFF トグル、パラメータスライダー、権限ステータス表示、「すべて OFF」「参加時に自動復元」ボタン）。
  - 全 10 機能の個別トグルキーとアクションバー通知。
- **サーバー許可・権限管理システム**:
  - すべての機能をシングルプレイまたはサーバー側導入＋権限許可制に統一（サーバー未導入時は全機能ロック）。
  - サーバー側設定 `config/hypertweaks-server.json`（シングルオーナー許可、必要 OP レベル、プレイヤーホワイトリスト、機能別無効化リスト）とクライアント設定 `config/hypertweaks-client.json` を追加。
- **ローカライズ**: 日本語 (`ja_jp`) および英語 (`en_us`) に対応。
