package com.myapp.board.kafka.consumer;

import com.myapp.board.kafka.event.BoardEvent;
import com.myapp.board.post.mapper.PostMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BoardEventConsumer {

    private final PostMapper postMapper;

    /**
     * 게시글 Command 이벤트 처리 (생성/수정/삭제 감사 로그)
     */
    @KafkaListener(
            topics = "${kafka.topics.post-events}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumePostEvent(@Payload BoardEvent event) {
        log.info("[Kafka Consumer] 게시글 이벤트 수신 | eventId={}, eventType={}, postId={}, occurredAt={}",
                event.getEventId(), event.getEventType(), event.getDomainId(), event.getOccurredAt());

        switch (event.getEventType()) {
            case POST_CREATED ->
                    log.info("[Audit] 게시글 생성 | postId={}, payload={}", event.getDomainId(), event.getPayload());
            case POST_UPDATED ->
                    log.info("[Audit] 게시글 수정 | postId={}, payload={}", event.getDomainId(), event.getPayload());
            case POST_DELETED ->
                    log.info("[Audit] 게시글 삭제 | postId={}", event.getDomainId());
            default ->
                    log.warn("[Kafka Consumer] 알 수 없는 게시글 이벤트 타입 | eventType={}", event.getEventType());
        }
    }

    /**
     * 게시글 조회 이벤트 처리 - 조회수 비동기 증가
     */
    @KafkaListener(
            topics = "${kafka.topics.post-view}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumePostViewEvent(@Payload BoardEvent event) {
        Long postId = event.getDomainId();
        log.debug("[Kafka Consumer] 게시글 조회 이벤트 수신 | postId={}", postId);
        try {
            postMapper.incrementViewCount(postId);
            log.debug("[Kafka Consumer] 조회수 증가 완료 | postId={}", postId);
        } catch (Exception e) {
            log.error("[Kafka Consumer] 조회수 증가 실패 | postId={}, error={}", postId, e.getMessage());
        }
    }

    /**
     * 댓글 Command 이벤트 처리 (생성/수정/삭제 감사 로그)
     */
    @KafkaListener(
            topics = "${kafka.topics.comment-events}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeCommentEvent(@Payload BoardEvent event) {
        log.info("[Kafka Consumer] 댓글 이벤트 수신 | eventId={}, eventType={}, commentId={}, occurredAt={}",
                event.getEventId(), event.getEventType(), event.getDomainId(), event.getOccurredAt());

        switch (event.getEventType()) {
            case COMMENT_CREATED ->
                    log.info("[Audit] 댓글 생성 | commentId={}, payload={}", event.getDomainId(), event.getPayload());
            case COMMENT_UPDATED ->
                    log.info("[Audit] 댓글 수정 | commentId={}, payload={}", event.getDomainId(), event.getPayload());
            case COMMENT_DELETED ->
                    log.info("[Audit] 댓글 삭제 | commentId={}", event.getDomainId());
            default ->
                    log.warn("[Kafka Consumer] 알 수 없는 댓글 이벤트 타입 | eventType={}", event.getEventType());
        }
    }
}
