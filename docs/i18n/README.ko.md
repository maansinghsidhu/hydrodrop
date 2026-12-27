# HydroDrop — 배관 마찰 손실 및 DFU/WSFU 사이저

**HydroDrop** (`com.northfield.hydrodrop`)은 배관 기사, 수리 엔지니어, 설비 적산사를 위해 제작된 오프라인 상용 Android 유압 워크벤치입니다.

## 주요 기능
- **IPC/UPC WSFU & DFU 매트릭스**: 플러시 탱크 및 플러시 밸브 피팅을 집계하고, 헌터 커브 수요 환산(`GPM`), 냉온수/DWV 분기 사이ジング, 정수압 보정을 수행합니다.
- **하젠-윌리엄스 라이저 텔레메트리 캔버스**: 컬러 FPS 유속 침식 경고(온수 `5 ft/s`, 냉수 `8 ft/s`)와 PEX-A, PEX-B, L/M형 동관, CPVC를 지원하는 터치 드래그 공칭 구경 스크러버가 포함된 대화형 라이저.
- **테이크오프 및 공유 타겟**: Android 공유 시트를 통해 CSV/텍스트 메모를 직접 가져오고, 수식 안전한 CSV 스케줄을 내보내며, Glance 홈 위젯을 통해 WSFU 조회를 수행합니다.
- **Pro 스위트**: Google Play Billing v8 (`월간`, `연간`, `평생 소장`), Firebase AI Logic (`gemini-2.5-flash`), 검사관용 PDF 계산서, 자재 비교 매트릭스, 커스텀 밸브 `Cv` 프리셋, 선택적 Cloud Firestore 백업.