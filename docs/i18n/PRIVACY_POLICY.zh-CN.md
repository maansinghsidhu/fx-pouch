# 隐私政策 — FXPouch

**最后更新日期：** 2026年12月27日  
**开发者：** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**注册地址：** 89 Queens Head Road, Birmingham, United Kingdom  
**软件包 ID：** `com.northfield.fxpouch`

## 1. 离线本地存储
FXPouch 旨在完全离线运行。所有旅行、货币信封、汇率、ATM 取现计算及支出账本均本地存储在设备中受加密保护的 Android Room 数据库和 Jetpack DataStore 首选项中。

## 2. 使用的权限
- **相机 (`android.permission.CAMERA`)：** 仅当您打开可选的 Pro 收据与 ATM 小票扫描仪拍摄纸质收据时使用。图像按需处理，除非触发 Gemini AI 提取，否则不会上传。
- **网络 (`android.permission.INTERNET`)：** 仅用于可选的 Google Play 计费验证、可选的 Gemini 2.5 Flash 收据提取以及可选的 Google 登录 / Cloud Firestore 备份。

## 3. 可选账号与云端同步
您无需账号即可使用 FXPouch. 如果您选择在设置中通过 Google 登录，FXPouch 将使用 Google Credential Manager 和 Firebase Authentication 在 Cloud Firestore 中安全存储个人备份。

## 4. AI 收据提取
当您作为 Pro 用户主动扫描收据时，收据图像或文本将发送至 Firebase AI Logic (`gemini-2.5-flash`)，仅用于提取商户、币种、总额及手续费字段。

## 5. 数据导出与删除
您可以随时导出 CSV、JSON 或 PDF 格式的数据，删除本地记录，或通过邮件联系 `maanindersinghsidhu@gmail.com` 请求删除云端备份。

## 6. 联系方式
如有隐私相关垂询或数据删除请求，请联系 **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`)。
