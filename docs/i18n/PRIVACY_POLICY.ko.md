# 개인정보 처리방침 — HydroDrop

**시행일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (Maani Singh)  
**주소:** 89 Queens Head Road, Birmingham, UK  
**문의 이메일:** maanindersinghsidhu@gmail.com  
**온라인 정책:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hydrodrop

## 1. 오프라인 우선 아키텍처
HydroDrop은 모든 IPC/UPC WSFU/DFU 수요 환산, 하젠-윌리엄스 배관 마찰 손실 계산, CSV/PDF 내보내기, 로컬 Room 데이터베이스 저장을 기기 내에서 직접 수행하며, 강제 로그인이나 타사 광고 SDK를 사용하지 않습니다.

## 2. 선택적 클라우드 동기화 및 AI 기능 (Pro)
- **Google 로그인 및 Cloud Firestore:** Google Credential Manager를 통해 선택적으로 로그인하면, 저장된 유압 작업이 사용자 ID로 격리된 테넌트 데이터베이스(`hydrodrop`)에 안전하게 저장됩니다.
- **AI 스케치 및 사양 추출기:** Firebase AI Logic (`gemini-2.5-flash`)을 사용하여 스케치나 메모를 분석할 때, 선택한 이미지나 텍스트만 TLS를 통해 전송되어 피팅 개수를 생성합니다.
- **Google Play Billing:** 구독 및 평생 구매는 Google Play에서 안전하게 처리되며, HydroDrop은 결제 카드 번호를 수집하거나 저장하지 않습니다.

## 3. 권한 및 데이터 삭제
HydroDrop은 민감한 런타임 권한(카메라, 연락처, 위치 등)을 요구하지 않으며, 선택적인 스케치 가져오기를 위해 안드로이드 포토 피커를 사용합니다. 언제든지 앱 내에서 로컬 작업을 삭제하거나 `maanindersinghsidhu@gmail.com`으로 이메일을 보내 클라우드 계정 삭제를 요청할 수 있습니다.