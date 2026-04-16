-- ============================================================
-- Board Application Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS board_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE board_db;

-- ============================================================
-- 게시글 테이블
-- ============================================================
CREATE TABLE IF NOT EXISTS posts
(
    id         BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '게시글 PK',
    title      VARCHAR(200)    NOT NULL                 COMMENT '게시글 제목',
    content    TEXT            NOT NULL                 COMMENT '게시글 본문',
    author     VARCHAR(50)     NOT NULL                 COMMENT '작성자',
    view_count INT             NOT NULL DEFAULT 0       COMMENT '조회수 (Kafka Consumer 비동기 증가)',
    created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP  COMMENT '생성일시',
    updated_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP
                                        ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일시',
    deleted_at DATETIME                 DEFAULT NULL    COMMENT '소프트 삭제 일시 (NULL이면 정상)',
    PRIMARY KEY (id),
    INDEX idx_posts_deleted_created (deleted_at, created_at DESC) COMMENT '목록 조회 최적화'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '게시글';

-- ============================================================
-- 댓글 테이블
-- ============================================================
CREATE TABLE IF NOT EXISTS comments
(
    id         BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '댓글 PK',
    post_id    BIGINT          NOT NULL                 COMMENT '게시글 FK (posts.id 참조)',
    content    VARCHAR(500)    NOT NULL                 COMMENT '댓글 내용',
    author     VARCHAR(50)     NOT NULL                 COMMENT '작성자',
    created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP  COMMENT '생성일시',
    updated_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP
                                        ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일시',
    deleted_at DATETIME                 DEFAULT NULL    COMMENT '소프트 삭제 일시 (NULL이면 정상)',
    PRIMARY KEY (id),
    INDEX idx_comments_post_id (post_id, deleted_at) COMMENT '게시글별 댓글 조회 최적화',
    CONSTRAINT fk_comments_post_id FOREIGN KEY (post_id) REFERENCES posts (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '댓글';
