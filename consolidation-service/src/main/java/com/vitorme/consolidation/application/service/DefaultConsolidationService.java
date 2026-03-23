package com.vitorme.consolidation.application.service;

import static java.util.Objects.isNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vitorme.consolidation.application.mapper.ConsolidationMapper;
import com.vitorme.consolidation.application.mapper.TransactionSnapshotMapper;
import com.vitorme.consolidation.core.model.Consolidation;
import com.vitorme.consolidation.core.model.Transaction;
import com.vitorme.consolidation.core.model.TransactionEvent;
import com.vitorme.consolidation.core.model.TransactionSnapshot;
import com.vitorme.consolidation.core.model.TransactionEvent.EventType;
import com.vitorme.consolidation.core.port.ConsolidationRepository;
import com.vitorme.consolidation.core.port.TransactionSnapshotRepository;
import com.vitorme.consolidation.core.service.ConsolidationService;
import com.vitorme.consolidation.infrastructure.persistence.entity.ConsolidationEntity;
import com.vitorme.consolidation.infrastructure.persistence.entity.TransactionSnapshotEntity;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class DefaultConsolidationService implements ConsolidationService {

    private final ConsolidationRepository consolidationRepository;
    private final TransactionSnapshotRepository txnSnapRepository;
    private final ConsolidationMapper consolidationMapper;
    private final TransactionSnapshotMapper txnSnapMapper;

    @Cacheable(
        value = "consolidations",
        key = "#date",
        condition = "#date.isBefore(T(java.time.LocalDate).now())"
    )
    @Transactional(readOnly = true)
    @Override
    public Consolidation get(LocalDate date) {
        LocalDate today = LocalDate.now();
        log.debug("Getting consolidation for {}", date);
        // FUTURE -> Error:
        if (date.isAfter(today)) {
            throw new IllegalArgumentException("Cannot get consolidation for future date: " + date);
        }
        // TODAY -> dynamic
        if (date.equals(today)) {
            return consolidate(date);
        }
        // PAST -> cached or build
        return consolidationRepository.findByDate(date)
            .map(consolidationMapper::toModel)
            .orElseGet(() -> {
                Consolidation consolidation = consolidate(date);
                consolidation.setClosed(true);
                saveConsolidation(consolidation);
                return consolidation;
            });
    }

    @CacheEvict(value = "consolidations", key = "#yesterday")
    @Transactional
    @Override
    public void closeLastDay() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        log.debug("Closing consolidation for {}", yesterday);
        if (consolidationRepository.findByDate(yesterday).isPresent()) {
            log.info("Consolidation already exists for {}", yesterday);
            return;
        }
        Consolidation consolidation = consolidate(yesterday);
        consolidation.setClosed(true);
        saveConsolidation(consolidation);
    }

    @Transactional
    @Override
    public void updateTransaction(TransactionEvent event) {
        if (event.getType() == EventType.DELETED) {
            txnSnapRepository.deleteByTxId(event.getTxId());
            return;
        }
        var snapshot = txnSnapMapper.toModel(event);
        var existing = txnSnapRepository.findByTxId(snapshot.getTxId());
        var entity = txnSnapMapper.toEntity(snapshot);
        if (existing.isPresent()) {
            var id = existing.get().getId();
            entity.setId(id);
            log.debug("Updating snapshot for txId={}", snapshot.getTxId());
        } else {
            entity.setId(UUID.randomUUID());
            log.debug("Creating snapshot for txId={}", snapshot.getTxId());
        }
        txnSnapRepository.save(entity);
    }

    public Consolidation consolidate(LocalDate date) {
        Instant start = startOfDay(date);
        Instant end = endOfDay(date);

        List<TransactionSnapshotEntity> snapshotEntities = txnSnapRepository.findBySentAtBetween(start, end);
        List<TransactionSnapshot> snapshots = txnSnapMapper.toModels(snapshotEntities);
        List<Transaction> dtos = txnSnapMapper.toDtos(snapshots);

        BigDecimal previousBalance = getPreviousBalance(date);
        BigDecimal balance = snapshots.stream()
            .map(this::toBalanceValue)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        Consolidation consolidation = new Consolidation();
        consolidation.setDate(date);
        consolidation.setClosed(false);
        consolidation.setPreviousBalance(previousBalance.doubleValue());
        consolidation.setFinalBalance(previousBalance.doubleValue() + balance.doubleValue());
        consolidation.setTransactions(dtos);
        return consolidation;
    }

    @Scheduled(cron = "${consolidation.daily-close.cron:0 0 0 * * *}")
    public void scheduledCloseLastDay() {
        closeLastDay();
    }

    // Auxiliary //

    private BigDecimal toBalanceValue(TransactionSnapshot snapshot) {
        return snapshot.getAmount().multiply(BigDecimal.valueOf(snapshot.getTxType().signal()));
    }

    private BigDecimal getPreviousBalance(LocalDate date) {
        return consolidationRepository.findByDate(date.minusDays(1))
            .map(c -> c.getFinalBalance())
            .orElse(BigDecimal.ZERO);
    }

    private void saveConsolidation(Consolidation model) {
        ConsolidationEntity entity = consolidationMapper.toEntity(model);
        if (isNull(entity.getId())) {
            entity.setId(UUID.randomUUID());
        }
        consolidationRepository.save(entity);
    }

    private Instant startOfDay(LocalDate date) {
        return date.atStartOfDay(ZoneId.systemDefault()).toInstant();
    }

    private Instant endOfDay(LocalDate date) {
        return date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
    }

    public String modelName() {
        return Consolidation.class.getSimpleName();
    }

}
