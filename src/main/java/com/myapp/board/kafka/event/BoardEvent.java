package com.myapp.board.kafka.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BoardEvent {

    private String eventId;
    private EventType eventType;
    private String domainType;   // "POST" or "COMMENT"
    private Long domainId;
    private Map<String, Object> payload;
    private LocalDateTime occurredAt;

    public static BoardEvent of(EventType eventType, String domainType, Long domainId, Map<String, Object> payload) {
        return BoardEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .domainType(domainType)
                .domainId(domainId)
                .payload(payload)
                .occurredAt(LocalDateTime.now())
                .build();
    }
}
