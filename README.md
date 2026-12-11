# SOCCER CAM AI — Android starter 0.1.0

Galaxy S24 FE(128GB)를 우선 대상으로 만든 첫 단계 Android 프로젝트입니다.

## 현재 포함된 기능
- 후면 카메라 미리보기
- CameraX 기반 FHD 우선 영상 녹화
- MP4 파일을 `Movies/SoccerCamAI`에 저장
- 녹화 시작/종료 및 저장 상태 표시

## 아직 구현되지 않은 기능
- AI 축구공/선수 인식 및 자동 크롭 추적
- 자동 하이라이트, 경기 분석, 클라우드 공유
- 장시간 경기 발열/저장 안정성 검증

## 빌드 방법
1. PC에 Android Studio를 설치합니다: https://developer.android.com/studio
2. Android Studio에서 이 프로젝트 폴더를 엽니다.
3. Gradle 동기화가 끝나면 Build > Build Bundle(s) / APK(s) > Build APK(s)를 선택합니다.
4. 생성된 APK를 S24 FE에 옮겨 설치합니다. 최초 설치 시 출처를 알 수 없는 앱 설치 권한을 허용해야 할 수 있습니다.

## Android Studio 설치가 어려운 경우
프로젝트를 GitHub 저장소에 올리면 포함된 GitHub Actions 워크플로가 APK 빌드를 시도하도록 구성되어 있습니다. GitHub 계정 및 저장소 업로드는 필요합니다.

## 주의
이 저장소는 소스 코드 프로젝트이며, 아직 서명된 APK가 아닙니다. 실제 S24 FE에서 빌드/설치/녹화 테스트를 거쳐야 합니다. 첫 실험은 10~15분 단위로 진행하고 기기 온도와 저장 공간을 확인하세요.
