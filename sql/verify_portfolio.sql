-- 선택 사항: Supabase 프로젝트 > SQL Editor에서 실행하세요.
-- 이 파일은 조회만 합니다. 테이블/글을 생성하거나 수정하지 않습니다.
-- 백엔드 최초 실행 후 확인용입니다. 앱의 마이그레이션 SQL을 직접 실행하지 마세요.

-- 1. Flyway 적용 기록: V1, V2, V3가 모두 success = true여야 합니다.
SELECT installed_rank, version, description, installed_on, success
FROM portfolio.flyway_schema_history
ORDER BY installed_rank;

-- 2. 글 개수: 초기 등록 직후 39개입니다. 이후 작성/삭제하면 달라집니다.
SELECT count(*) AS total_posts FROM portfolio.posts;

-- 3. 분류별 글 개수: 동영상(video), 앨범(photos)은 처음에는 0개입니다.
WITH sections(section, label, display_order) AS (
  VALUES ('about', '소개', 1), ('awards', '수상경력', 2),
         ('activities', '대외활동', 3), ('leadership', '리더쉽활동', 4),
         ('projects', '프로젝트', 5), ('etc', '기타활동', 6),
         ('contact', 'Contact', 7), ('video', '동영상', 8), ('photos', '앨범', 9)
)
SELECT s.section, s.label, count(p.id) AS post_count
FROM sections s
LEFT JOIN portfolio.posts p ON p.section = s.section
GROUP BY s.section, s.label, s.display_order
ORDER BY s.display_order;

-- 4. 진행중 목록: 홈페이지의 진행중에 표시할 글입니다.
SELECT title, period, sort_date
FROM portfolio.posts
WHERE in_progress = true
ORDER BY sort_date DESC, created_at DESC, id;

-- 5. 테이블 RLS: 네 테이블의 rowsecurity가 true여야 합니다.
SELECT tablename, rowsecurity
FROM pg_tables
WHERE schemaname = 'portfolio'
  AND tablename IN ('posts', 'post_links', 'media', 'post_images')
ORDER BY tablename;

-- 6. 사진 버킷: 이미 있는 portpolio-images 버킷을 사용합니다.
SELECT id, name, public
FROM storage.buckets
WHERE id = 'portpolio-images';
