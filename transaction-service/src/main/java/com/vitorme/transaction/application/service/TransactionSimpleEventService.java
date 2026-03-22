package com.vitorme.transaction.application.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vitorme.transaction.application.mapper.TransactionEventMapper;
import com.vitorme.transaction.core.model.Transaction;
import com.vitorme.transaction.core.model.TransactionEvent;
import com.vitorme.transaction.core.model.TransactionEvent.EventStatus;
import com.vitorme.transaction.core.model.TransactionEvent.EventType;
import com.vitorme.transaction.core.port.TransactionEventRepository;
import com.vitorme.transaction.core.port.TransactionNotifier;
import com.vitorme.transaction.core.service.TransactionEventService;
import com.vitorme.transaction.infrastructure.persistence.entity.TransactionEventEntity;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TransactionSimpleEventService implements TransactionEventService {

    private Integer retryBatchSize;

    private Integer retryTimeout;

    private final TransactionNotifier notifier;
    private final TransactionEventMapper mapper;
    private final TransactionEventRepository repository;

    public TransactionSimpleEventService(
        @Value("${integration.notification.retry-batch-size:50}") Integer retryBatchSize,
        @Value("${integration.notification.retry-timeout:300000}") Integer retryTimeout,
        TransactionNotifier notifier,
        TransactionEventMapper mapper,
        TransactionEventRepository repository
    ) {
        this.retryBatchSize = retryBatchSize;
        this.retryTimeout = retryTimeout;
        this.notifier = notifier;
        this.mapper = mapper;
        this.repository = repository;
    }

    @Override
    public void transactionCreated(Transaction model) {
        var type = EventType.CREATED;
        log.debug("Triggering Event {}: {}", type, model);
        TransactionEvent event = TransactionEvent.from(model, type);
        save(event);
        notifyEvent(event);
    }

    @Override
    public void transactionUpdated(Transaction model) {
        var type = EventType.UPDATED;
        log.debug("Triggering Event {}: {}", type, model);
        TransactionEvent event = TransactionEvent.from(model, type);
        save(event);
        notifyEvent(event);
    }

    @Override
    public void transactionDeleted(UUID id) {
        var type = EventType.DELETED;
        log.debug("Triggering Event {}: {}", type, id);
        TransactionEvent event = TransactionEvent.deleted(id);
        save(event);
        notifyEvent(event);
    }

    @Async
    public void notifyEvent(TransactionEvent event) {
        if (notifier.notify(event)) {
            event.setStatus(EventStatus.SENT);
            save(event);
        }
    }

    private TransactionEvent save(TransactionEvent event) {
        var entity = mapper.toEntity(event);
        entity = repository.save(entity);
        return mapper.toModel(entity);
    }

    @Scheduled(cron = "${integration.notification.retry-cron:*/30 * * * * *}")
    public void processPendingEvents() {
        log.debug("Processing pending transaction events. Batch size: {}", retryBatchSize);
        var batch = PageRequest.of(0, retryBatchSize);
        var page = repository.findByStatus(EventStatus.PENDING, batch);
        if (page.isEmpty()) {
            return;
        }
        for (var entity : page.getContent()) {
            processEvent(entity);
        }
    }

    @Transactional
    public void processEvent(TransactionEventEntity entity) {
        try {
            var model = mapper.toModel(entity);
            if (notifier.notify(model)) {
                entity.setStatus(EventStatus.SENT);
            } else if (Instant.now().isAfter(entity.getCreatedAt().plusSeconds(retryTimeout))) {
                entity.setStatus(EventStatus.FAILED);
            }
            repository.save(entity);

        } catch (Exception ex) {
            log.error("Unexpected error processing event {}: {}", entity.getId(), ex.getMessage(), ex);
            entity.setStatus(EventStatus.FAILED);
            repository.save(entity);
        }
    }

}
