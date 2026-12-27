# HydroDrop — 配管摩擦損失 ＆ DFU/WSFUサイizer

**HydroDrop** (`com.northfield.hydrodrop`) は、配管工、水理技術者、設備積算士向けのオフライン商用Android水理ワークベンチです。

## 主な機能
- **IPC/UPC WSFU & DFUマトリックス**: フラッシュタンクおよびフラッシュバルブ器具を集計し、ハンター曲線需要換算（`GPM`）、冷温水/DWV分岐サイジング、静的勾配調整を行います。
- **ハーゼン・ウィリアムズ ライザーテレメトリーキャンバス**: カラーFPS流速エージョン警告（温水`5 ft/s`、冷水`8 ft/s`）とPEX-A、PEX-B、L/M型銅管、CPVC対応のタッチ式公称口径スクラバーを備えたインタラクティブライザー。
- **テイクオフ＆シェアターゲット**: Androidシェアシート経由でCSV/テキストメモを取り込み、式安全なCSVスケジュールを出力し、Glanceホームウィジェットで即座に確認できます。
- **Proスイート**: Google Play Billing v8 (`月額`, `年間`, `買い切り`), Firebase AI Logic (`gemini-2.5-flash`), 検査用PDF計算書、材料比較マトリックス、カスタムバルブ`Cv`プリセット、オプションのCloud Firestoreバックアップ。