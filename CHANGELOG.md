# Changelog

このプロジェクトのすべての重要な変更はこのファイルに記録されます。  
フォーマットは [Keep a Changelog](https://keepachangelog.com/ja/1.1.0/) に基づき、バージョン番号は `<MAJOR>.<MINOR>.<PATCH>+<MC_VERSION>`（例: `0.1.0+26.4`）の形式で管理します。

## [Unreleased]

### Added
- **一括破壊 (`vein_mine` / `vein_mine_all`)**: 隣接する鉱石・原木（設定で全ブロック対象に拡張可能）を最大 8〜128 ブロックまで連鎖破壊。
- **範囲破壊 (`area_mine`)**: 掘った面を中心に `3x3` / `5x5` / `7x7` の範囲を一括採掘。
- **X-Ray (`xray`)**: 鉱石・スポナー・チェスト・溶岩等以外を透過表示（ON 時は自動明視化、`config/hypertweaks-client.json` の `xrayBlocks` で対象カスタマイズ対応）。
- **アイテム複製機 (`hypertweaks:item_duplicator`)**: 右クリックで専用 GUI を開き、原本スロットから無限取り出し＆`+1` / `+1スタック` / `満タン` ボタンで複製可能。クリエイティブタブおよびサバイバルクラフトレシピを追加（サーバー権限・`disabledTweaks` による禁止対応）。

## [0.1.0+26.4] - 2026-12-10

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
