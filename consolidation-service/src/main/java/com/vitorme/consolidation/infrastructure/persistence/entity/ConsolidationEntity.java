package com.vitorme.consolidation.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.vitorme.consolidation.core.model.TransactionSnapshot;

import jakarta.persistence.Column;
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
public class ConsolidationEntity extends BaseEntity {

    @Column(unique = true)
    private LocalDate date;

    private Boolean closed;

    private BigDecimal finalBalance;

    private BigDecimal previousBalance;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column
    // @Column(columnDefinition = "jsonb")
    private List<TransactionSnapshot> transactions;

}
