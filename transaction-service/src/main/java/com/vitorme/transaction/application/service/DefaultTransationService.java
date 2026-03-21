package com.vitorme.transaction.application.service;

import static java.util.Objects.isNull;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vitorme.transaction.application.exception.ResourceAlreadyExistsException;
import com.vitorme.transaction.application.mapper.TransactionMapper;
import com.vitorme.transaction.core.model.Transaction;
import com.vitorme.transaction.core.port.TransactionRepository;
import com.vitorme.transaction.core.service.TransactionEventService;
import com.vitorme.transaction.core.service.TransactionService;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@AllArgsConstructor
public class DefaultTransationService implements TransactionService {

    private final TransactionMapper mapper;
    private final TransactionRepository repository;
    private final TransactionEventService eventService;

    @Transactional(readOnly = true)
    public List<Transaction> find(Integer page, Integer size) {
        log.debug("Finding {}: from {} to {}", modelName(), page*size, ((page+1)*size)-1);
        var pageResult = repository.findAll(PageRequest.of(page, size));
        return pageResult.map(mapper::toModel).getContent();
    }

    @Transactional(readOnly = true)
    public Transaction get(UUID id) {
        log.debug("Getting {}: {}", modelName(), id);
        var entity = repository.findById(id).orElseThrow();
        return mapper.toModel(entity);
    }

    @Transactional
    public Transaction create(Transaction model) {
        log.debug("Creating {}: {}", modelName(), model);
        if (isNull(model)) {
            throw new RuntimeException("Some future nullpointer handling...");
        } else if (isNull(model.getId())) {
            model.setId(UUID.randomUUID());
        } else if (repository.findById(model.getId()).isPresent()) {
            throw new ResourceAlreadyExistsException("Transaction already exists with id: " + model.getId());
        }
        if (isNull(model.getSentAt())) {
            model.setSentAt(Instant.now());
        }
        var entity = mapper.toEntity(model);
        entity = repository.save(entity);
        var updatedModel = mapper.toModel(entity);
        eventService.transactionCreated(updatedModel);
        return updatedModel;
    }

    @Transactional
    public Transaction update(Transaction model) {
        log.debug("Updating {}: {}", modelName(), model);
        repository.findById(model.getId()).orElseThrow(() -> new NoSuchElementException(
            String.format("Transaction not found: " + model.getId())
        ));
        var entity = mapper.toEntity(model);
        entity = repository.save(entity);
        var updatedModel = mapper.toModel(entity);
        eventService.transactionCreated(updatedModel);
        return updatedModel;
    }

    @Transactional
    public void delete(UUID id) {
        log.debug("Deleting {}: {}", modelName(), id);
        repository.deleteById(id);
        eventService.transactionDeleted(id);
    }

    public String modelName() {
        return Transaction.class.getSimpleName();
    }

}
