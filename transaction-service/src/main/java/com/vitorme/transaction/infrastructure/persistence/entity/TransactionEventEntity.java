package com.vitorme.transaction.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.vitorme.transaction.core.model.TransactionType;
import com.vitorme.transaction.core.model.TransactionEvent.EventStatus;
import com.vitorme.transaction.core.model.TransactionEvent.EventType;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Entity
public class TransactionEventEntity extends BaseEntity {

    @Enumerated(EnumType.STRING)
    private EventStatus status;

    @Enumerated(EnumType.STRING)
    private EventType type;

    private UUID txId;

    private String description;

    private TransactionType txType;

    private BigDecimal amount;

    private Instant sentAt;

}
