# Supabase SQL

필수로 직접 실행할 SQL은 없습니다. 백엔드를 실행하면 Flyway가 아래 작업을 순서대로 자동 처리합니다.

1. V1: `portfolio` 스키마와 글·링크·사진 테이블 생성
2. V2: 이력서 이미지를 우선 기준으로 작성한 초기 글 39개 등록
3. V3: PostgreSQL 스키마 접근 제한 및 테이블 RLS 활성화

실행 방법(백엔드 폴더, Java 21):

```sh
./mvnw spring-boot:run
```

`.env`의 DB_URL, DB_USERNAME, DB_PASSWORD와 관리자·Supabase 설정을 읽습니다. DB 비밀번호를 재설정하면 `.env`에도 새 값을 저장하고 백엔드를 다시 실행하세요. Railway 배포 시에는 서비스 Variables의 DB_PASSWORD도 별도로 변경합니다.

## SQL Editor에서 확인하기

백엔드 최초 실행이 성공한 뒤, Supabase 프로젝트 → SQL Editor에서 `verify_portfolio.sql` 전체를 붙여 넣고 실행하면 됩니다. 조회 전용이므로 여러 번 실행해도 데이터를 변경하지 않습니다.

초기 글 개수는 소개 3, 수상경력 7, 대외활동 6, 리더쉽활동 3, 프로젝트 16, 기타활동 3, Contact 1입니다. 동영상과 앨범은 0개입니다. 추후 직접 작성하거나 삭제하면 개수는 달라집니다.

마이그레이션 원본은 `src/main/resources/db/migration`과 `src/main/resources/db/postgresql`에 있습니다. 원본을 SQL Editor에서 직접 실행하지 마세요. 수동 생성하면 Flyway 실행 이력과 어긋나 중복 생성 오류가 날 수 있습니다. 자동 등록은 한 번만 실행되며, 이후 수정·삭제한 글은 재시작해도 원래 자료로 덮어쓰지 않습니다.

사진은 기존 공개 버킷 `portpolio-images`를 사용합니다. 브라우저에 업로드 권한을 주는 정책은 필요하지 않습니다. 백엔드가 관리자 JWT를 확인한 뒤 서버 전용 키로 업로드·삭제합니다. 공개 사진 URL은 방문객도 열람할 수 있습니다.
