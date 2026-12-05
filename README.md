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

| 환경변수 | 설명 |
| --- | --- |
| `GOOGLE_CLIENT_ID` | Google 웹 애플리케이션 Client ID. 프론트와 동일 |
| `JWT_SECRET` | `openssl rand -base64 32`로 생성한 비밀키. 최소 32바이트의 Base64 값. 필수 |
| `JWT_ISSUER` | 자체 JWT 발급자. 기본 `potpolio-api` |
| `JWT_ACCESS_TOKEN_TTL` | 기본 `15m`, 허용 `1m`~`1h` |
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
- Spring Security는 stateless이며 폼 로그인·HTTP Basic은 비활성화합니다. 로그인·상태·글 조회 API와 Swagger 문서 조회 경로를 제외한 모든 경로는 인증이 필요합니다.
- 쿠키/세션 인증 없이 명시적인 Bearer 헤더만 받으므로 CSRF를 비활성화했습니다. 나중에 인증 쿠키를 추가하면 CSRF 방어도 함께 추가해야 합니다.
- CORS는 지정된 원본만 허용하고 credentials는 허용하지 않습니다.
- 프론트는 JWT를 메모리에 보관합니다. 새로고침 또는 기본 15분 만료 후 재로그인이 필요합니다. refresh token과 회원 DB 영속화는 현재 포함하지 않습니다.
- 로그아웃은 클라이언트 메모리에서 JWT를 지웁니다. 개별 토큰 즉시 폐기는 없으며 발급된 JWT는 만료까지 유효합니다. 비밀키 교체는 기존 토큰 전체를 무효화합니다.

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
- 사진은 JPEG/PNG/WebP, 최대 5MB, 글당 최대 20장입니다. 글 삭제는 사진 원본을 지우지 않습니다. 사진 보관함에서 사용하지 않는 사진을 별도로 삭제할 수 있습니다. 메인 캐러셀의 기존 `main/` 파일은 관리 대상에서 제외됩니다.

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
