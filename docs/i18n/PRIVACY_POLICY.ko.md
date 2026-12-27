# 개인정보 처리방침 — FXPouch

**최종 수정일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**등록 주소:** 89 Queens Head Road, Birmingham, United Kingdom  
**패키지 ID:** `com.northfield.fxpouch`

## 1. 오프라인 로컬 저장소
FXPouch는 완전히 오프라인에서 작동하도록 설계되었습니다. 모든 여행, 통화 봉투, 환율, ATM 인출 계산 및 지출 내역은 기기 내 암호화된 Room 데이터베이스 및 Jetpack DataStore에 로컬로 저장됩니다.

## 2. 사용되는 권한
- **카메라 (`android.permission.CAMERA`):** Pro 영수증 및 ATM 전표 스캐너를 열어 종이 영수증을 촬영할 때만 사용됩니다.
- **인터넷 (`android.permission.INTERNET`):** Google Play 결제 확인, 선택적 Gemini 2.5 Flash OCR, 그리고 선택적 Google 로그인 / Cloud Firestore 백업에 사용됩니다.

## 3. 선택적 계정 및 클라우드 동기화
FXPouch를 사용하는 데 계정이 필수가 아닙니다. 설정에서 Google 로그인을 선택하면 Google Credential Manager와 Firebase Authentication을 통해 Cloud Firestore에 개인 백업이 안전하게 저장됩니다.

## 4. AI 영수증 추출
Pro 사용자로서 영수증 스캔을 실행하면 이미지 또는 텍스트가 Firebase AI Logic (`gemini-2.5-flash`)으로 전송되어 가맹점, 통화, 총액, 수수료 등의 필드가 추출됩니다.

## 5. 데이터 내보내기 및 삭제
언제든지 CSV, JSON 또는 PDF 형식으로 데이터를 내보내거나, 로컬 데이터를 삭제하거나, `maanindersinghsidhu@gmail.com`으로 연락하여 클라우드 백업 삭제를 요청할 수 있습니다.

## 6. 문의
개인정보 관련 문의는 **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`)로 연락해 주세요.
