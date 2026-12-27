# プライバシーポリシー — HydroDrop

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (マニ・シン)  
**住所:** 89 Queens Head Road, Birmingham, UK  
**連絡先メール:** maanindersinghsidhu@gmail.com  
**オンラインポリシー:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hydrodrop

## 1. オフラインファーストアーキテクチャ
HydroDropは、IPC/UPC WSFU/DFU需要換算、ハーゼン・ウィリアムズ摩擦損失計算、CSV/PDF出力、およびローカルRoomデータベースの保存をデバイス上で直接行い、強制的なログインやサードパーティの広告SDKは使用しません。

## 2. オプションのクラウド同期とAI機能 (Pro)
- **GoogleサインインとCloud Firestore:** Google Credential Manager経由で任意にサインインすると、保存された水理ジョブがユーザーIDにスコープされた独立したテナントデータベース (`hydrodrop`) に保存されます。
- **AIスケッチ＆仕様抽出:** Firebase AI Logic (`gemini-2.5-flash`) を使用してメモや仕様を分析する場合、選択した画像やテキストのみがTLS経由で送信され、フィクスチャ数が生成されます。
- **Google Play Billing:** サブスクリプションおよび買い切り購入はGoogle Playによって安全に処理されます。HydroDropは決済カード番号を収集・保存しません。

## 3. 権限とデータ削除
HydroDropは機密性の高い実行時権限（カメラ、連絡先、位置情報など）を要求せず、オプションのスケッチインポートにはAndroidフォトピッカーを使用します。アプリ内でいつでもローカルジョブを削除するか、`maanindersinghsidhu@gmail.com` までメールでクラウドアカウントの削除を依頼できます。