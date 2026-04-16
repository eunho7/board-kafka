package com.myapp.board.kafka.producer;

import com.myapp.board.kafka.event.BoardEvent;
import com.myapp.board.kafka.event.EventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class BoardEventProducer {

    private final KafkaTemplate<String, BoardEvent> kafkaTemplate;

    @Value("${kafka.topics.post-events}")
    private String postEventsTopic;

    @Value("${kafka.topics.comment-events}")
    private String commentEventsTopic;

    @Value("${kafka.topics.post-view}")
    private String postViewTopic;

    public void publishPostEvent(EventType eventType, Long postId, Map<String, Object> payload) {
        BoardEvent event = BoardEvent.of(eventType, "POST", postId, payload);
        send(postEventsTopic, String.valueOf(postId), event);
    }

    public void publishCommentEvent(EventType eventType, Long commentId, Map<String, Object> payload) {
        BoardEvent event = BoardEvent.of(eventType, "COMMENT", commentId, payload);
        send(commentEventsTopic, String.valueOf(commentId), event);
    }

    public void publishPostViewEvent(Long postId) {
        BoardEvent event = BoardEvent.of(EventType.POST_VIEWED, "POST", postId, Map.of("postId", postId));
        send(postViewTopic, String.valueOf(postId), event);
    }

    private void send(String topic, String key, BoardEvent event) {
        CompletableFuture<SendResult<String, BoardEvent>> future = kafkaTemplate.send(topic, key, event);
        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("[Kafka] 이벤트 발행 실패 | topic={}, eventType={}, domainId={}, error={}",
                        topic, event.getEventType(), event.getDomainId(), ex.getMessage());
            } else {
                log.info("[Kafka] 이벤트 발행 성공 | topic={}, partition={}, offset={}, eventType={}, domainId={}",
                        topic,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset(),
                        event.getEventType(),
                        event.getDomainId());
            }
        });
    }
}
