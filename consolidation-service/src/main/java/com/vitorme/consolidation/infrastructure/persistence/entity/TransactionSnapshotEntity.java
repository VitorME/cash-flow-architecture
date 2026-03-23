package com.vitorme.consolidation.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.vitorme.consolidation.core.model.TransactionType;

import jakarta.persistence.Entity;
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
public class TransactionSnapshotEntity extends BaseEntity {

    private UUID txId;

    private String description;

    private TransactionType txType;

    private BigDecimal amount;

    private Instant sentAt;

}
