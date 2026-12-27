# HydroDrop — 管道摩阻损失与 DFU/WSFU 计算器

**HydroDrop** (`com.northfield.hydrodrop`) 是一款专为水暖工、水力工程师和机电造价师设计的离线商用 Android 水力工作台。

## 核心功能
- **IPC/UPC WSFU & DFU 矩阵**：统计冲洗水箱和冲洗阀器具，通过亨特曲线需求换算（`GPM`）、冷热水/DWV 分支尺寸计算及静态高程调整。
- **Hazen-Williams 立管遥测画布**：交互式多分支立管原理图，配备彩色 FPS 流速警告（热水 `5 ft/s`、冷水 `8 ft/s`）以及 PEX-A、PEX-B、L/M型铜管、CPVC 的触控管径调节器。
- **料单导出与共享目标**：通过 Android 共享面板导入 CSV/文本备忘录，导出符合规范的 CSV 清单，并通过 Glance 主屏幕小组件进行即时 WSFU 查询。
- **Pro 套件**：Google Play Billing v8 (`月付`, `年付`, `买断`), Firebase AI Logic (`gemini-2.5-flash`), 检查员专业 PDF 计算书, 材料对比矩阵, 自定义阀门 `Cv` 预设及可选的 Cloud Firestore 云端备份。