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
public class TransactionSnapshot {

    private UUID id;

    private UUID txId;
    private String description;
    private TransactionType txType;
    private BigDecimal amount;
    private Instant sentAt;

}
