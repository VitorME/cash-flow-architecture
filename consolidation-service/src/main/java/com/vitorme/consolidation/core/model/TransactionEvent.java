package com.vitorme.consolidation.core.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TransactionEvent {

    private UUID id;
    private EventStatus status;
    private EventType type;

    private UUID txId;
    private String description;
    private TransactionType txType;
    private BigDecimal amount;
    private Instant sentAt;

    public static enum EventStatus {
        PENDING,
        SENT,
        FAILED,
        DEAD;
    }

    public static enum EventType {
        CREATED,
        UPDATED,
        DELETED;
    }

    public static TransactionEvent from(Transaction model, EventType type) {
        return new TransactionEvent(
            UUID.randomUUID(),
            EventStatus.PENDING,
            type,
            model.getId(),
            model.getDescription(),
            model.getType(),
            BigDecimal.valueOf(model.getAmount()),
            model.getSentAt()
        );
    }

    public static TransactionEvent deleted(UUID txId) {
        return new TransactionEvent(
            UUID.randomUUID(),
            EventStatus.PENDING,
            EventType.DELETED,
            txId,
            null,
            null,
            null,
            Instant.now()
        );
    }

}
