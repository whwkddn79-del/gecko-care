# 도마뱀 케어 Android 프로젝트 (내부 테스트 준비본)

- 최신 피클 원본 2026-12-11 (MD5: 9ce7bcde7eaeb1dc22fdcaa4efc19306)를 수정 없이 내장.
- 패키지명 후보: `com.jangwoo.geckocare` (Play Console 등록 전 확인 필요, 확정 아님)
- 버전 후보: 1.0.0 / versionCode 1, 최소 Android 6(API 23), 대상 Android 16(API 36)
- AGP 8.13.2 / Gradle 8.13 / JDK 17 이상. 외부 SDK 의존성 없음.
- 네트워크 권한 없이 내장 HTML을 WebView의 고정 HTTPS 가상 출처에서 읽음. DOM 저장소 사용, 시스템 인셋 처리. 기기 간 동기화/자동 데이터 이전 없음.
- 1마리 기록만 지원. 여러 마리 관리, 인앱 결제, 앱인토스 결제 연동, 7일 그래프는 미탑재. Google Play판의 결제 정책 확정 전에는 공개하지 않음.
- 원본 기록은 수정하지 않았음. 피클 앱에서 저장된 실제 데이터는 이 앱으로 자동 이전되지 않음.

## 빌드 방법
1. Android Studio (https://developer.android.com/studio) 설치. SDK Manager에서 Android 16(API 36), Build Tools 및 JDK를 설치.
2. 이 폴더를 Android Studio에서 열고 Gradle 8.13으로 동기화. 이 ZIP에는 Gradle wrapper 실행 파일/JAR가 없으므로 로컬 Gradle 8.13을 지정하거나 설치 후 `gradle wrapper --gradle-version 8.13` 실행.
3. 테스트 APK: `gradle :app:assembleDebug`. 실기기에 설치해 먹이, 청소, 달력, 새로고침/종료 후 기록 보존, 시스템 바/뒤로가기/다크모드 테스트.
4. 출시용 AAB: Android Studio 메뉴 Build > Generate Signed App Bundle or APK > Android App Bundle. 개발자 소유 업로드 키를 선택/생성하고 안전하게 백업. 개인 키나 비밀번호는 공유하지 않음.
5. 빌드와 서명 완료 후 Play Console에서 내부 테스트. 패키지명·배포 국가·개인정보처리방침·데이터 보안·앱 콘텐츠·스토어 등록정보를 실제 상태에 맞춰 검증. 공개 제출은 별도 승인.

## 검증 범위
현재 환경에는 Android SDK/Gradle이 없고 인터넷 다운로드가 차단됨. Android 컴파일, APK/AAB, 실제 WebView 기기 테스트, Play Console 등록 모두 미완료. 별도 브라우저 기능 테스트 결과는 tests/RESULTS.txt 참조.

## 출시 전 결정 및 점검
- 패키지명은 임시 후보. 실제 출시 후 변경 불가하므로 등록 전 개발자 확인.
- 앱인토스판에서 논의된 두 번째 개체 1,000원 일회성 구매는 Google Play판에 자동 적용되지 않음. 복수 개체/결제 적용은 출시 전 별도 확정 및 구현·검증 필요.
- 사육 상식의 종별 적합성과 영양·온습도 안내는 출시 전 전문가 자료로 재검토 필요.
- 브라우저 실행 차단으로 UI 자동 검증은 미완료. `node tests/test_storage.cjs`로 문법·저장 로직 단위 검사 가능. 결과는 `tests/RESULTS.txt`.
