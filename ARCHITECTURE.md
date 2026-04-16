# Board Application Architecture

## 목차
1. [DB 스키마 명세](#1-db-스키마-명세)
2. [전체 프로젝트 구조](#2-전체-프로젝트-구조)
3. [API 엔드포인트 요약](#3-api-엔드포인트-요약)
4. [Kafka 아키텍처](#4-kafka-아키텍처)

---

## 1. DB 스키마 명세

### 1-1. posts (게시글)

| 컬럼명 | 데이터 타입 | 제약조건 | 기본값 | 설명 |
|---|---|---|---|---|
| `id` | BIGINT | PK, AUTO_INCREMENT | - | 게시글 PK |
| `title` | VARCHAR(200) | NOT NULL | - | 게시글 제목 |
| `content` | TEXT | NOT NULL | - | 게시글 본문 |
| `author` | VARCHAR(50) | NOT NULL | - | 작성자 |
| `view_count` | INT | NOT NULL | `0` | 조회수 (Kafka Consumer 비동기 증가) |
| `created_at` | DATETIME | NOT NULL | `CURRENT_TIMESTAMP` | 생성일시 |
| `updated_at` | DATETIME | NOT NULL, ON UPDATE | `CURRENT_TIMESTAMP` | 최종 수정일시 |
| `deleted_at` | DATETIME | NULL 허용 | `NULL` | 소프트 삭제 일시 (`NULL` = 정상 게시글) |

**인덱스**

| 인덱스명 | 컬럼 | 목적 |
|---|---|---|
| `PRIMARY` | `id` | PK |
| `idx_posts_deleted_created` | `deleted_at`, `created_at DESC` | 목록 조회 최적화 |

### 1-2. comments (댓글)

| 컬럼명 | 데이터 타입 | 제약조건 | 기본값 | 설명 |
|---|---|---|---|---|
| `id` | BIGINT | PK, AUTO_INCREMENT | - | 댓글 PK |
| `post_id` | BIGINT | NOT NULL, FK → `posts.id` | - | 부모 게시글 PK |
| `content` | VARCHAR(500) | NOT NULL | - | 댓글 내용 |
| `author` | VARCHAR(50) | NOT NULL | - | 작성자 |
| `created_at` | DATETIME | NOT NULL | `CURRENT_TIMESTAMP` | 생성일시 |
| `updated_at` | DATETIME | NOT NULL, ON UPDATE | `CURRENT_TIMESTAMP` | 최종 수정일시 |
| `deleted_at` | DATETIME | NULL 허용 | `NULL` | 소프트 삭제 일시 (`NULL` = 정상 댓글) |

**인덱스**

| 인덱스명 | 컬럼 | 목적 |
|---|---|---|
| `PRIMARY` | `id` | PK |
| `idx_comments_post_id` | `post_id`, `deleted_at` | 게시글별 댓글 조회 최적화 |
| `fk_comments_post_id` | `post_id` | FK 참조 |

### 1-3. DDL

```sql
CREATE DATABASE IF NOT EXISTS board_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE board_db;

CREATE TABLE IF NOT EXISTS posts
(
    id         BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '게시글 PK',
    title      VARCHAR(200) NOT NULL                 COMMENT '게시글 제목',
    content    TEXT         NOT NULL                 COMMENT '게시글 본문',
    author     VARCHAR(50)  NOT NULL                 COMMENT '작성자',
    view_count INT          NOT NULL DEFAULT 0       COMMENT '조회수',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP           COMMENT '생성일시',
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
                                     ON UPDATE CURRENT_TIMESTAMP         COMMENT '수정일시',
    deleted_at DATETIME              DEFAULT NULL                        COMMENT '소프트 삭제 일시',
    PRIMARY KEY (id),
    INDEX idx_posts_deleted_created (deleted_at, created_at DESC)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '게시글';

CREATE TABLE IF NOT EXISTS comments
(
    id         BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '댓글 PK',
    post_id    BIGINT       NOT NULL                 COMMENT '게시글 FK',
    content    VARCHAR(500) NOT NULL                 COMMENT '댓글 내용',
    author     VARCHAR(50)  NOT NULL                 COMMENT '작성자',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP           COMMENT '생성일시',
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
                                     ON UPDATE CURRENT_TIMESTAMP         COMMENT '수정일시',
    deleted_at DATETIME              DEFAULT NULL                        COMMENT '소프트 삭제 일시',
    PRIMARY KEY (id),
    INDEX idx_comments_post_id (post_id, deleted_at),
    CONSTRAINT fk_comments_post_id FOREIGN KEY (post_id) REFERENCES posts (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '댓글';
```

---

## 2. 전체 프로젝트 구조

```
board/
├── build.gradle
├── schema.sql
├── ARCHITECTURE.md
│
└── src/main/
    ├── java/com/myapp/board/
    │   │
    │   ├── BoardApplication.java                       ← @SpringBootApplication, @MapperScan
    │   │
    │   ├── common/
    │   │   ├── response/
    │   │   │   ├── ApiResponse.java                    ← 공통 응답 래퍼
    │   │   │   └── BusinessErrorCode.java              ← 비즈니스 에러코드 Enum
    │   │   └── exception/
    │   │       ├── BusinessException.java              ← 비즈니스 예외
    │   │       └── GlobalExceptionHandler.java         ← @RestControllerAdvice
    │   │
    │   ├── post/
    │   │   ├── controller/
    │   │   │   ├── PostCommandController.java          ← POST / PUT / DELETE
    │   │   │   └── PostQueryController.java            ← GET 목록 / GET 상세
    │   │   ├── service/
    │   │   │   ├── PostCommandService.java             ← 쓰기 트랜잭션 + 이벤트 발행
    │   │   │   └── PostQueryService.java               ← 읽기 트랜잭션 + VIEW 이벤트 발행
    │   │   ├── mapper/
    │   │   │   └── PostMapper.java                     ← MyBatis Mapper 인터페이스
    │   │   ├── dto/
    │   │   │   ├── request/
    │   │   │   │   ├── PostCreateRequest.java
    │   │   │   │   ├── PostUpdateRequest.java
    │   │   │   │   └── PostSearchRequest.java          ← page, size, keyword, getOffset()
    │   │   │   └── response/
    │   │   │       ├── PostResponse.java
    │   │   │       └── PostListResponse.java           ← posts, page, size, totalCount, totalPages
    │   │   └── entity/
    │   │       └── Post.java
    │   │
    │   ├── comment/
    │   │   ├── controller/
    │   │   │   ├── CommentCommandController.java       ← POST / PUT / DELETE
    │   │   │   └── CommentQueryController.java         ← GET 목록
    │   │   ├── service/
    │   │   │   ├── CommentCommandService.java          ← 쓰기 트랜잭션 + 이벤트 발행
    │   │   │   └── CommentQueryService.java            ← 읽기 트랜잭션
    │   │   ├── mapper/
    │   │   │   └── CommentMapper.java                  ← MyBatis Mapper 인터페이스
    │   │   ├── dto/
    │   │   │   ├── request/
    │   │   │   │   ├── CommentCreateRequest.java
    │   │   │   │   └── CommentUpdateRequest.java
    │   │   │   └── response/
    │   │   │       └── CommentResponse.java
    │   │   └── entity/
    │   │       └── Comment.java
    │   │
    │   └── kafka/
    │       ├── config/
    │       │   ├── KafkaProducerConfig.java            ← JsonSerializer, acks=all
    │       │   └── KafkaConsumerConfig.java            ← @EnableKafka, JsonDeserializer<BoardEvent>
    │       ├── event/
    │       │   ├── EventType.java                      ← POST_CREATED/UPDATED/DELETED/VIEWED, COMMENT_…
    │       │   └── BoardEvent.java                     ← eventId, eventType, domainType, domainId, payload
    │       ├── producer/
    │       │   └── BoardEventProducer.java             ← publishPostEvent / publishCommentEvent / publishPostViewEvent
    │       └── consumer/
    │           └── BoardEventConsumer.java             ← 3개 토픽 리스너 (감사 로그 + 조회수 증가)
    │
    └── resources/
        ├── application.yml
        └── mapper/
            ├── PostMapper.xml                          ← 페이지네이션 (LIMIT / OFFSET), 소프트 삭제
            └── CommentMapper.xml
```

### 계층 의존 관계

```
Controller  →  Service  →  Mapper (Interface)  →  XML (SQL)
               Service  →  BoardEventProducer  →  Kafka Topic
                                                       ↓
                                               BoardEventConsumer
                                                       ↓
                                               Mapper (DB 업데이트)
```

---

## 3. API 엔드포인트 요약

### 게시글

| Method | URL | Controller | 설명 | 발행 이벤트 |
|---|---|---|---|---|
| `POST` | `/api/posts` | Command | 게시글 등록 | `POST_CREATED` |
| `PUT` | `/api/posts/{postId}` | Command | 게시글 수정 | `POST_UPDATED` |
| `DELETE` | `/api/posts/{postId}` | Command | 게시글 소프트 삭제 (하위 댓글 포함) | `POST_DELETED` |
| `GET` | `/api/posts` | Query | 게시글 목록 조회 (페이지네이션 + 키워드 검색) | - |
| `GET` | `/api/posts/{postId}` | Query | 게시글 상세 조회 | `POST_VIEWED` |

#### Query Parameter (목록 조회)

| 파라미터 | 타입 | 기본값 | 설명 |
|---|---|---|---|
| `page` | int | `1` | 페이지 번호 (1부터 시작) |
| `size` | int | `10` | 페이지당 항목 수 (최대 100) |
| `keyword` | string | - | 제목 또는 본문 키워드 검색 |

#### 공통 응답 구조

```json
{
  "statusCode": 200,
  "businessCode": "S000",
  "message": "성공",
  "data": { }
}
```

#### 에러 응답 예시

```json
{
  "statusCode": 404,
  "businessCode": "P001",
  "message": "게시글을 찾을 수 없습니다."
}
```

### 댓글

| Method | URL | Controller | 설명 | 발행 이벤트 |
|---|---|---|---|---|
| `POST` | `/api/posts/{postId}/comments` | Command | 댓글 등록 | `COMMENT_CREATED` |
| `PUT` | `/api/posts/{postId}/comments/{commentId}` | Command | 댓글 수정 | `COMMENT_UPDATED` |
| `DELETE` | `/api/posts/{postId}/comments/{commentId}` | Command | 댓글 소프트 삭제 | `COMMENT_DELETED` |
| `GET` | `/api/posts/{postId}/comments` | Query | 댓글 목록 조회 | - |

### BusinessErrorCode 정의

| 코드 | HTTP Status | 설명 |
|---|---|---|
| `S000` | 200 | 성공 |
| `S001` | 201 | 생성 완료 |
| `P001` | 404 | 게시글을 찾을 수 없음 |
| `P002` | 400 | 이미 삭제된 게시글 |
| `C001` | 404 | 댓글을 찾을 수 없음 |
| `C002` | 400 | 이미 삭제된 댓글 |
| `C003` | 400 | 해당 게시글의 댓글이 아님 |
| `G001` | 400 | 잘못된 입력값 (Validation 실패) |
| `G002` | 405 | 허용되지 않는 HTTP 메서드 |
| `G999` | 500 | 서버 내부 오류 |

---

## 4. Kafka 아키텍처

### 토픽 구성

| 토픽명 | 발행 주체 | 소비 주체 | 설명 |
|---|---|---|---|
| `board.post.events` | `PostCommandService` | `BoardEventConsumer` | 게시글 CUD 이벤트 (감사 로그) |
| `board.comment.events` | `CommentCommandService` | `BoardEventConsumer` | 댓글 CUD 이벤트 (감사 로그) |
| `board.post.view` | `PostQueryService` | `BoardEventConsumer` | 게시글 조회 이벤트 (조회수 비동기 증가) |

### 이벤트 흐름

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           COMMAND 흐름                                       │
│                                                                             │
│  Client ──► PostCommandController                                           │
│                   │                                                         │
│                   ▼                                                         │
│            PostCommandService                                               │
│              ├── postMapper.insertPost()  ──► MySQL (즉시 저장)              │
│              └── boardEventProducer  ──────► board.post.events              │
│                                                      │                      │
│                                                      ▼                      │
│                                             BoardEventConsumer              │
│                                               └── 감사 로그 기록              │
└─────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────┐
│                            QUERY 흐름                                        │
│                                                                             │
│  Client ──► PostQueryController                                             │
│                   │                                                         │
│                   ▼                                                         │
│            PostQueryService                                                 │
│              ├── postMapper.selectPostById()  ──► MySQL (즉시 응답)          │
│              └── boardEventProducer  ──────────► board.post.view            │
│                                                         │                   │
│                                                         ▼                   │
│                                               BoardEventConsumer            │
│                                                 └── postMapper              │
│                                                       .incrementViewCount() │
│                                                       (비동기 DB 업데이트)    │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 이벤트 메시지 구조 (BoardEvent)

```json
{
  "eventId": "550e8400-e29b-41d4-a716-446655440000",
  "eventType": "POST_CREATED",
  "domainType": "POST",
  "domainId": 1,
  "payload": {
    "title": "게시글 제목",
    "author": "홍길동"
  },
  "occurredAt": "2026-04-17T12:00:00"
}
```

### EventType 정의

| EventType | 토픽 | 트리거 |
|---|---|---|
| `POST_CREATED` | `board.post.events` | 게시글 등록 |
| `POST_UPDATED` | `board.post.events` | 게시글 수정 |
| `POST_DELETED` | `board.post.events` | 게시글 삭제 |
| `POST_VIEWED` | `board.post.view` | 게시글 상세 조회 |
| `COMMENT_CREATED` | `board.comment.events` | 댓글 등록 |
| `COMMENT_UPDATED` | `board.comment.events` | 댓글 수정 |
| `COMMENT_DELETED` | `board.comment.events` | 댓글 삭제 |

### Kafka 설정 요약

| 항목 | 값 | 설명 |
|---|---|---|
| `bootstrap-servers` | `localhost:9092` | Kafka 브로커 주소 |
| `group-id` | `board-consumer-group` | 컨슈머 그룹 |
| `auto-offset-reset` | `earliest` | 오프셋 없을 때 처음부터 소비 |
| `acks` | `all` | 모든 replica 확인 후 ack |
| `retries` | `3` | 발행 실패 시 재시도 횟수 |
| `concurrency` | `3` | 컨슈머 스레드 수 |
| Key Serializer | `StringSerializer` | 파티션 키 직렬화 |
| Value Serializer | `JsonSerializer` | 이벤트 JSON 직렬화 |
| Value Deserializer | `JsonDeserializer<BoardEvent>` | 이벤트 역직렬화 |
