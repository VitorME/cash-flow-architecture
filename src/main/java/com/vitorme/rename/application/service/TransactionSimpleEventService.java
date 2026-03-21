package com.vitorme.rename.application.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vitorme.rename.application.mapper.TransactionEventMapper;
import com.vitorme.rename.core.model.Transaction;
import com.vitorme.rename.core.model.TransactionEvent;
import com.vitorme.rename.core.model.TransactionEvent.EventStatus;
import com.vitorme.rename.core.model.TransactionEvent.EventType;
import com.vitorme.rename.core.port.TransactionEventRepository;
import com.vitorme.rename.core.port.TransactionNotifier;
import com.vitorme.rename.core.service.TransactionEventService;
import com.vitorme.rename.infrastructure.persistence.entity.TransactionEventEntity;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionSimpleEventService implements TransactionEventService {

    @Value("${integration.notification.retry-batch-size:50}")
    private Integer retryBatchSize;

    @Value("${integration.notification.retry-timeout:300000}")
    private Integer retryTimeout;

    private final TransactionNotifier notifier;
    private final TransactionEventMapper mapper;
    private final TransactionEventRepository repository;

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
        log.debug("Processing pending transaction events. Batch size: ", retryBatchSize);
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
