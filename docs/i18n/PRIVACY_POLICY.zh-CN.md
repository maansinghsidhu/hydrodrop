# 隐私政策 — HydroDrop

**生效日期：** 2026年12月27日  
**开发者：** Northfield Software LTD (Maani Singh)  
**地址：** 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** maanindersinghsidhu@gmail.com  
**在线政策：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hydrodrop

## 1. 离线优先架构
HydroDrop 在您的设备上直接执行所有 IPC/UPC WSFU/DFU 需求换算、Hazen-Williams 管道摩阻计算、CSV/PDF 导出以及本地 Room 数据库存储，无需强制登录，且不包含任何第三方广告 SDK。

## 2. 可选云端同步与 AI 功能 (Pro)
- **Google 登录与 Cloud Firestore：** 如果您通过 Google Credential Manager 选择登录，HydroDrop 会将保存的水力工程保存至专属您用户 ID 的隔离租户数据库 (`hydrodrop`) 中。
- **AI 草图与规格提取器：** 当您选择使用 Firebase AI Logic (`gemini-2.5-flash`) 分析草图或规格备忘录时，仅有您选定的图像或文本会通过 TLS 传输以生成器具数量。
- **Google Play Billing：** 订阅和买断购买由 Google Play 安全处理。HydroDrop 不会收集或存储您的支付卡号。

## 3. 权限与数据删除
HydroDrop 不请求任何敏感的运行时权限（如相机、联系人或位置），并使用 Android 照片选择器（Photo Picker）进行可选的草图导入。您随时可以在应用内删除本地工程，或通过发送邮件至 `maanindersinghsidhu@gmail.com` 请求删除云端账号。