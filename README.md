# Potpolio Backend

Java 21 + Spring Boot 4.0.10 + Spring Security 기반 Google 로그인 및 포트폴리오 콘텐츠 API입니다. Spring Security OAuth2 Resource Server와 Nimbus JWT를 사용하여 Google ID 토큰을 검증하고 자체 HS256 JWT를 발급·검증합니다.

## 로컬 실행

```sh
cp .env.example .env
openssl rand -base64 32
# JWT_SECRET, GOOGLE_CLIENT_ID와 아래 관리자·Supabase·DB 설정을 채웁니다.
./mvnw spring-boot:run
```

Maven은 Wrapper가 내려받습니다. Java 21 이상이 필요합니다. macOS 기본 Java가 오래된 경우 `export JAVA_HOME=$(/usr/libexec/java_home -v 21)`을 먼저 실행하세요. 프로젝트 루트의 `.env`를 자동으로 읽습니다. 값에 따옴표나 `export`를 쓰지 마세요. Railway 서비스 환경변수가 우선합니다.

PDF 압축에는 Ghostscript가 필요합니다. macOS는 `brew install ghostscript`로 설치하고 `gs --version`으로 확인합니다. PATH에 없는 경우 `PDF_GHOSTSCRIPT_COMMAND` 환경변수에 실행 파일의 절대 경로를 지정할 수 있습니다. Railway Docker 이미지에는 자동으로 설치됩니다.

| 환경변수 | 설명 |
| --- | --- |
| `GOOGLE_CLIENT_ID` | Google 웹 애플리케이션 Client ID. 프론트와 동일 |
| `JWT_SECRET` | `openssl rand -base64 32`로 생성한 비밀키. 최소 32바이트의 Base64 값. 필수 |
| `JWT_ISSUER` | 자체 JWT 발급자. 기본 `potpolio-api` |
| `JWT_ACCESS_TOKEN_TTL` | 기본 `15m`, 허용 `1m`~`1h` |
| `SESSION_IDLE_TIMEOUT` | 활동 없이 유지되는 시간. 기본 `30m` |
| `SESSION_ABSOLUTE_TIMEOUT` | 최초 로그인부터 최대 유지 시간. 기본 `12h` |
| `SESSION_COOKIE_SAME_SITE` | 기본 `Auto`. 로컬 HTTP는 `Lax`, 프로덕션은 `None`과 `Secure`, `Partitioned` |
| `CORS_ALLOWED_ORIGINS` | 쉼표로 구분한 프론트 원본. 경로·끝 슬래시 제외. 기본 `http://localhost:5173` |
| `PORT` | 기본 `8080`. Railway가 자동 주입 |

필수값 누락, 짧은 JWT 비밀키, 잘못된 CORS 원본은 시작 시 실패합니다. 프로덕션 원본은 HTTPS여야 합니다(localhost HTTP 예외). JWT 비밀키는 저장소나 프론트 변수에 넣지 않습니다.

## Google Console

Google Auth Platform에서 동의 화면을 설정하고 **웹 애플리케이션** OAuth 클라이언트를 생성합니다. 테스트 상태라면 로그인 계정을 테스트 사용자로 등록합니다.

승인된 JavaScript 원본:

- 개발: `http://localhost:5173`
- GitHub Pages: `https://YOUR_USERNAME.github.io`
- 커스텀 도메인 사용 시 해당 HTTPS 원본

Google Identity Services 팝업에서 ID 토큰을 받아 서버로 전달하는 방식입니다. **Client Secret과 리디렉션 URI는 사용하지 않습니다.** 프론트와 백엔드에 같은 Client ID를 설정합니다.

## API

| 메서드 | 경로 | 인증 | 동작 |
| --- | --- | --- | --- |
| GET | `/api/health` | 공개 | Railway 상태 확인 |
| POST | `/api/auth/google` | 공개 | Google ID 토큰 검증 후 JWT 발급 |
| POST | `/api/auth/refresh` | HttpOnly 세션 쿠키 + Origin/헤더 검증 | 세션 갱신·JWT 재발급 |
| POST | `/api/auth/logout` | Origin/헤더 검증 | 세션·쿠키 폐기 |
| GET | `/api/auth/me` | 자체 Bearer JWT | 현재 사용자 조회 |

로그인 요청:

```json
{ "credential": "GOOGLE_ID_TOKEN_FROM_GIS" }
```

성공 응답:

```json
{
  "accessToken": "APP_JWT",
  "tokenType": "Bearer",
  "expiresAt": "2026-12-05T06:15:00Z",
  "user": { "id": "GOOGLE_SUB", "email": "user@example.com", "name": "User", "role": "VISITOR" }
}
```

이후 요청에 `Authorization: Bearer APP_JWT`를 보냅니다. Google 토큰을 API Bearer 토큰으로 사용할 수 없습니다. 미인증·잘못된 토큰은 401, 잘못된 로그인 JSON은 400입니다. URL 쿼리로 토큰을 받지 않습니다. 인증 요청·응답과 Authorization 헤더를 로그에 남기지 마세요.

## 인증 설계

- Google 공개 JWKS로 RS256 서명을 확인하며 Nimbus가 키 회전을 처리합니다. 발급자(`accounts.google.com` 또는 `https://accounts.google.com`), Client ID 수신 대상, `azp`, 만료, 발급 시간, 이메일 인증 상태, `sub`를 검증합니다.
- 이메일 대신 Google `sub`를 사용자 ID로 사용합니다. 로그인은 관리자 권한을 부여하지 않습니다.
- 자체 JWT는 별도 비밀키로 서명하며 발급자, 대상, 용도(`access`), 만료, 서명을 검증합니다. Google 토큰 검증기와 분리했습니다.
- 일반 API는 Bearer JWT를 사용합니다. Spring Security의 HTTP 세션·폼 로그인·HTTP Basic은 비활성화합니다.
- Google 로그인 시 256비트 무작위 세션 토큰을 HttpOnly·host-only 쿠키(`Path=/api/auth`)로 발급합니다. DB에는 원문 대신 SHA-256 해시와 사용자·만료 정보만 저장합니다. 이 쿠키는 유효기간 안에서 재사용하고, 새 Google 로그인 시 이전 쿠키의 세션을 교체합니다.
- 액세스 JWT는 기본 15분, 비활동 만료는 30분, 절대 만료는 로그인 후 12시간입니다. 갱신은 비활동 만료만 연장하며 절대 만료를 넘지 않습니다. JWT에 세션 ID를 넣고 모든 인증 요청에서 서버 세션의 만료·폐기를 확인합니다.
- 프론트는 활동 중 최대 1분 간격으로 `POST /api/auth/refresh`를 호출하고 새로고침 시에도 쿠키로 복원합니다. 보이지만 활동 없는 탭이나 숨겨진 탭은 자동 연장하지 않습니다. 액세스 JWT는 메모리에만 둡니다.
- 쿠키를 발급·소비하는 `/api/auth/google`, `/api/auth/refresh`, `/api/auth/logout`의 POST는 허용 목록의 `Origin`과 `X-Session-Request: true` 헤더가 모두 있어야 합니다. 일반 폼 제출이나 외부 출처는 거부합니다. CORS는 명시된 원본에만 credentials와 이 헤더를 허용합니다.
- `POST /api/auth/logout`은 서버 세션을 삭제하고 쿠키를 만료시킵니다. 이미 발급한 해당 세션의 JWT도 즉시 거부됩니다. 만료된 세션 행은 다음 로그인 때 정리합니다.
- `SESSION_COOKIE_SAME_SITE=Auto`가 기본입니다. 허용 원본이 로컬 HTTP뿐이면 `Lax`와 Secure=false, 프로덕션 원본이 하나라도 있으면 `None`과 Secure=true를 사용합니다. `None` 쿠키에는 `Partitioned`도 설정해 최상위 사이트별로 쿠키를 보관합니다. 쿠키 삭제 시에도 같은 속성을 사용합니다. [MDN 쿠키 속성](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Headers/Set-Cookie).
- `sungcheol.com` → Railway처럼 서로 다른 사이트의 fetch 요청에 `Lax`를 쓰면 로그인 갱신과 새로고침 복원에 쿠키가 전달되지 않습니다. Railway Variables에 명시적인 `Lax`가 남아 있으면 새 백엔드 배포 후 `Auto`로 바꾸세요. 같은 사이트로만 운영할 때는 명시적으로 `Lax`를 선택할 수 있습니다. 로컬도 `localhost`와 `127.0.0.1`을 섞지 마세요.
- 갱신 요청에 쿠키가 없으면 `SESSION_COOKIE_MISSING`, 전달된 세션이 만료·폐기됐으면 `SESSION_EXPIRED`를 반환합니다. 쿠키가 없는 요청은 삭제용 Set-Cookie를 보내지 않습니다. 프론트는 누락과 만료를 구분해 유효한 메모리 토큰을 불필요하게 폐기하지 않습니다.
- 세션 API를 curl 등으로 확인할 때도 `Origin`과 `X-Session-Request` 헤더를 보내야 합니다. Swagger에서 쿠키 기반 로그인/갱신을 실행하려면 Swagger 원본도 허용 목록에 있어야 하며 이 헤더가 필요합니다. 일반 Bearer API의 Authorize 사용법은 같습니다.
- 프론트와 백엔드를 함께 업데이트하세요. V4는 세션 테이블, PostgreSQL용 V5는 RLS와 접근 제한을 추가합니다. 기존 세션 ID 없는 JWT는 거부되므로 업데이트 후 한 번 다시 로그인합니다. 실제 DB 마이그레이션은 백엔드를 시작할 때 실행됩니다.

## Railway 배포

1. 백엔드 저장소를 Railway GitHub 서비스에 연결합니다.
2. 루트 `Dockerfile`을 자동 사용하여 Java 21로 빌드·실행합니다. `railway.json`이 `/api/health` 헬스체크를 설정합니다.
3. Variables에 `.env.example`의 Google/JWT/CORS/관리자/Supabase/DB 변수를 설정합니다. `.env`는 이미지에 포함하지 않습니다.
4. Networking에서 공개 HTTPS 도메인을 생성합니다.
5. 프론트 GitHub Actions Variables의 `VITE_API_BASE_URL`에 해당 도메인을 입력하고 프론트를 배포합니다.
6. CORS 원본과 Google 승인된 JavaScript 원본이 프론트 실제 원본과 일치하는지 확인합니다.

원격 push와 실제 배포는 별도로 진행합니다. 실행 시 PostgreSQL 연결이 필요합니다. Flyway가 portfolio 스키마와 초기 글을 생성합니다.

## 검증

```sh
./mvnw verify
```

테스트는 실제 Google 계정이나 비밀키 없이 실행됩니다. 로컬 RSA 서명으로 정상/위조 Google 서명, 잘못된 발급자·대상·발급 시간·만료·미인증 이메일을 검증합니다. 통합 테스트는 Google 검증기를 모킹하고 자체 JWT 발급→보호 API 조회, 위조·만료 토큰 거부, CORS, 입력 검증을 확인합니다. 실제 Google 공개키 서버 연결과 팝업 로그인은 본인 Client ID 설정 후 확인해야 합니다.

공식 참고: [Google ID 토큰 검증](https://developers.google.com/identity/gsi/web/guides/verify-google-id-token), [Spring Security JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html), [Railway Dockerfile](https://docs.railway.com/builds/dockerfiles).

## Swagger UI

백엔드 재시작 후 브라우저에서 http://localhost:8080/swagger-ui/index.html 을 엽니다.
`/swagger-ui.html`도 같은 화면으로 연결되며 OpenAPI JSON은 `/v3/api-docs`입니다.
포트를 바꿨다면 URL의 8080을 실제 포트로 바꿉니다.

- `GET /api/health`는 **Try it out → Execute**로 바로 실행할 수 있습니다.
- 보호 API를 테스트하려면 프론트에서 Google 로그인 후 브라우저 개발자 도구의 Network에서 `POST /api/auth/google` 응답의 `accessToken`을 복사합니다. Network 탭을 먼저 연 상태에서 로그인하세요.
- Swagger 우측 상단 **Authorize**에 `accessToken` 값만 넣고 승인합니다. `Bearer `는 자동으로 붙습니다. Google ID 토큰이나 JWT_SECRET을 넣는 곳이 아닙니다.
- 이제 `GET /api/auth/me`를 실행하면 로그인 사용자를 조회할 수 있습니다. JWT가 만료되면 다시 로그인해 새 토큰을 입력합니다.
- Swagger에서 Google 팝업 로그인을 직접 시작하지는 않습니다. `POST /api/auth/google`를 직접 테스트하려면 유효한 Google ID 토큰을 credential에 넣어야 합니다.
- 문서 조회는 공개이며 보호 API의 JWT 인증은 그대로 적용됩니다. `.env` 또는 Railway 환경변수에서 `SWAGGER_ENABLED=false`로 설정하고 재시작하면 UI와 OpenAPI 문서가 비활성화됩니다.

의존성은 [springdoc 호환성 표](https://springdoc.org/#what-is-the-compatibility-matrix-of-springdoc-openapi-with-spring-boot)에 따라 Spring Boot 4.0용 3.0.x를 사용합니다.

## 콘텐츠 관리와 Supabase

- `ADMIN_GOOGLE_SUB`: `/api/auth/me`의 본인 `id`. 서버는 검증된 JWT의 subject와 이 값을 매 요청 비교합니다. 이메일이나 클라이언트가 보낸 role로 관리자 권한을 부여하지 않습니다. 빈 값은 관리자 없음입니다.
- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`: Supabase Connect → Session pooler 값. JDBC URL과 사용자명, 원래 DB 비밀번호를 각각 입력합니다. URL 인코딩한 비밀번호가 아닙니다. `.env`는 Java properties 형식이므로 비밀번호에 역슬래시가 있으면 `\\`로 이스케이프합니다.
- `SUPABASE_URL`, `SUPABASE_SECRET_KEY`, `SUPABASE_STORAGE_BUCKET`: 프로젝트 URL, 서버 전용 Secret API key(또는 legacy service_role), 공개 사진 버킷 이름. 실제 버킷은 `portpolio-images`입니다. 프론트에는 비밀키를 넣지 않습니다.
- Storage 버킷은 공개 읽기용으로 설정합니다. 브라우저 업로드 정책은 만들지 않습니다. 업로드/삭제는 관리자 JWT를 검증한 백엔드만 수행합니다. 공개 버킷의 파일은 URL을 아는 누구나 읽을 수 있습니다.
- DB 테이블은 Data API 기본 공개 스키마와 분리된 `portfolio` 스키마에 저장하며 RLS를 켜고 PUBLIC 스키마 접근 권한을 제거합니다. JDBC 연결 계정이 생성한 테이블에 서버가 접근합니다.
- Flyway V1은 테이블, V2는 이력서 우선 기준의 39개 초기 글, V3는 PostgreSQL 접근 제한입니다. V2는 최초 한 번만 실행되므로 수정·삭제한 글이 재시작 후 복원되지 않습니다. 이미 적용된 마이그레이션 파일을 변경하지 말고 새 버전을 추가하세요.
- 동영상과 앨범의 초기 글은 없습니다. 동영상은 관련 링크를 넣은 글을 작성하며, 사진은 첨부합니다. 동영상 파일 업로드는 지원하지 않습니다.
- 첨부 파일은 JPEG/PNG/WebP 사진과 PDF를 지원합니다. 파일당 최대 5MB, 글당 합계 20개이며 수상경력·프로젝트를 포함한 모든 분류에서 첨부할 수 있습니다. PDF는 PDFBox로 실제 문서 구조와 페이지 유무를 확인하고, 암호화된 문서는 거부합니다. 저장 시 `application/pdf`와 `.pdf` 확장자를 사용합니다.
- 글 삭제는 첨부 원본을 지우지 않습니다. 파일 보관함에서 사용하지 않는 사진·PDF를 별도로 삭제할 수 있습니다. 메인 캐러셀의 기존 `main/` 파일은 관리 대상에서 제외됩니다.
- 새 PDF는 검증 후 Ghostscript `pdfwrite`의 `/ebook` 설정으로 압축하고 Supabase에 저장합니다. 스캔·이미지는 해상도가 낮아질 수 있으며, 텍스트 위주 문서는 용량이 거의 줄지 않을 수 있습니다. 압축 결과가 더 작고 유효하며 페이지 수가 같을 때만 사용하고 DB/API의 파일 크기도 저장된 바이트 기준입니다. [Ghostscript 압축 설정](https://ghostscript.readthedocs.io/en/latest/VectorDevices.html#controls-and-features-specific-to-postscript-and-pdf-input).
- 전자서명·입력 양식이 있는 PDF는 원본을 보존합니다. 압축 실패·20초 초과·압축 작업 중복 시에도 원본을 저장합니다. 서버당 압축 프로세스는 하나만 실행하며 임시 파일은 종료 시 삭제합니다. 원본 업로드 한도는 계속 5MB이고 기존 업로드 파일은 변경하지 않습니다.
- 압축 분기와 오류·시간 초과·임시 파일 정리는 일반 테스트에서 검증합니다. Ghostscript가 설치된 환경에서는 `PDF_TEST_GHOSTSCRIPT=$(command -v gs) ./mvnw verify`로 실제 이미지 PDF의 압축률·텍스트·페이지 보존 테스트도 실행합니다.
- 기존 API와 DB 연결을 유지하기 위해 `images`/`imageIds` 필드에 사진과 PDF를 함께 담습니다. `contentType`으로 구분하며 PDF는 목록·상세에서 열기/다운로드 링크로 표시합니다. PDF 지원 자체에는 별도 DB 마이그레이션이 없습니다.
- Supabase 버킷의 허용 MIME 유형을 제한했다면 `application/pdf`도 포함하세요. 실제 버킷 이름은 `portpolio-images`이며 `portfolio-images`와 다릅니다. 다운로드 링크는 Supabase의 `?download=파일명` 형식을 사용합니다. [Supabase 다운로드 문서](https://supabase.com/docs/guides/storage/serving/downloads).

| 메서드 | 경로 | 권한 |
| --- | --- | --- |
| GET | `/api/posts`, `/api/posts/{id}` | 로그인 없이 공개 |
| POST | `/api/admin/posts` | 관리자 |
| PUT | `/api/admin/posts/{id}` | 관리자, 본문 version 필요 |
| DELETE | `/api/admin/posts/{id}?version=0` | 관리자, 현재 version 필요 |
| GET/POST | `/api/admin/media` | 관리자, 업로드는 multipart file |
| DELETE | `/api/admin/media/{id}` | 관리자, 미사용 사진만 |

글은 section/title/subtitle/summary/body/period/sortDate/inProgress/links/imageIds/version으로 저장합니다. 상세 필드는 Swagger에서 확인할 수 있습니다. 동시 수정은 version을 검사하여 409로 차단합니다. 저장 성공 후에만 화면에 반영합니다.

검증은 테스트 전용 H2 DB를 사용해 실제 Supabase 데이터를 변경하지 않습니다. 익명 401, 방문객 403, 임의 ADMIN claim 무시, 관리자 CRUD, 동시 수정, 악성 링크, 이미지 연결 및 삭제 제한을 검사합니다.
