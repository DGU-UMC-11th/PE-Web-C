-- 8주차 즐겨찾기 테이블. member/rating과 같은 DB에 추가해요.
-- (member_id, movie_id) 복합 UNIQUE라서 한 회원이 같은 영화를 두 번 담을 수 없어요.
-- movie_id만 UNIQUE면 한 영화를 서비스 전체에서 한 명만 담을 수 있게 되니 꼭 한 쌍으로 묶어요.

CREATE TABLE IF NOT EXISTS favorite (
    favorite_id BIGINT      NOT NULL AUTO_INCREMENT,
    member_id   BIGINT      NOT NULL,
    movie_id    BIGINT      NOT NULL,
    created_at  DATETIME(6) NOT NULL,
    updated_at  DATETIME(6) NOT NULL,
    PRIMARY KEY (favorite_id),
    UNIQUE KEY uk_favorite_member_movie (member_id, movie_id),
    CONSTRAINT fk_favorite_member FOREIGN KEY (member_id) REFERENCES member (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
