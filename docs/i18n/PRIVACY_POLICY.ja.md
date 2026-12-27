# プライバシーポリシー — FXPouch

**最終更新日:** 2026年12月27日  
**開発者:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**登録住所:** 89 Queens Head Road, Birmingham, United Kingdom  
**パッケージID:** `com.northfield.fxpouch`

## 1. オフラインローカルストレージ
FXPouchは完全にオフラインで動作するように設計されています。すべての旅行、通貨エンベロープ、為替レート、ATM出金計算、および経費台帳は、デバイス内の暗号化されたRoomデータベースとJetpack DataStoreにローカル保存されます。

## 2. 使用する権限
- **カメラ (`android.permission.CAMERA`):** オプションのProレシートおよびATM票スキャナーを開き、紙の領収書を撮影するときにのみ使用されます。
- **インターネット (`android.permission.INTERNET`):** Google Play課金確認、Gemini 2.5 Flash OCR、およびオプションのGoogleサインイン / Cloud Firestoreバックアップに使用されます。

## 3. オプションのアカウントとクラウド同期
FXPouchを使用するためにアカウントは必須ではありません。Googleサインインを選択した場合、Google Credential ManagerとFirebase Authenticationを使用してCloud Firestoreに安全にバックアップが保存されます。

## 4. AIレシート抽出
Proユーザーとしてレシートスキャンを実行すると、画像またはテキストがFirebase AI Logic (`gemini-2.5-flash`) に送信され、加盟店、通貨、合計額、手数料などが抽出されます。

## 5. データのエクスポートと削除
いつでもCSV、JSON、PDF形式でデータをエクスポートしたり、ローカルデータを削除したり、クラウドバックアップの削除を `maanindersinghsidhu@gmail.com` までご依頼いただけます。

## 6. お問い合わせ
プライバシーに関するお問い合わせは、**Northfield Software LTD** (`maanindersinghsidhu@gmail.com`) までご連絡ください。
