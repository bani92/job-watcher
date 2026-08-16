# Finance Job Watcher

사람인 채용정보 API에서 DB증권·신한투자증권의 IT 신입·인턴·신입/경력 공고를 수집하고, 새 공고만 Slack으로 알려주는 Spring Boot CLI입니다.

## 현재 범위

- 사람인 공식 채용정보 API 사용
- 대상 회사: DB증권, 신한투자증권
- IT 키워드 및 신입·인턴·신입/경력 필터
- `data/seen-jobs.json` 기반 중복 알림 방지
- Slack Incoming Webhook 알림
- GitHub Actions 수동 실행 및 매일 한국시간 오전 8시 실행

잡코리아는 공식 API 사용 조건을 확인한 뒤 별도 Collector로 추가합니다. V1에서는 채용사이트 HTML을 직접 크롤링하지 않습니다.

## 사전 준비

사람인 API는 access key 발급과 이용 신청이 필요합니다. [사람인 API 사용 안내](https://oapi.saramin.co.kr/guide/info)에서 신청할 수 있습니다.

로컬 실행 전 다음 환경변수를 설정합니다.

```powershell
$env:SARAMIN_ACCESS_KEY = '발급받은 access key'
$env:SLACK_WEBHOOK_URL = 'Slack Incoming Webhook URL'
```

사람인 API 키 없이 Slack 연결만 확인하려면 smoke 모드를 사용할 수 있습니다. 이 모드는 실제 공고 대신 테스트 공고 1건을 보내며, `data/smoke-seen-jobs.json`에 별도로 상태를 저장합니다.

```powershell
$env:SLACK_WEBHOOK_URL = 'Slack Incoming Webhook URL'
./gradlew.bat bootRun --args="--watcher.mode=smoke --watcher.seen-file=data/smoke-seen-jobs.json"
```

첫 실행에서 Slack 메시지가 오고, 같은 명령을 다시 실행했을 때 메시지가 오지 않으면 Webhook·중복 방지 연결이 정상입니다. 실제 수집 모드는 `SARAMIN_ACCESS_KEY`가 필요합니다.

## 실행

```powershell
./gradlew.bat test
./gradlew.bat bootRun
```

실행이 성공하면 신규 공고별로 Slack 메시지를 보내고 `data/seen-jobs.json`에 식별자를 저장합니다. 수집·Slack·상태 저장 중 오류가 있으면 프로세스가 실패 상태로 종료됩니다.

## GitHub Actions Secrets

저장소 Settings → Secrets and variables → Actions에 다음 두 값을 등록합니다.

- `SARAMIN_ACCESS_KEY`
- `SLACK_WEBHOOK_URL`

Workflow 스케줄은 UTC 기준 `23:00`이며 한국시간 오전 8시에 해당합니다.
