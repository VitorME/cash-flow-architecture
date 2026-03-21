package com.vitorme.transaction.core.service;

import java.util.List;
import java.util.UUID;

import com.vitorme.transaction.core.model.Transaction;

public interface TransactionService {

    public List<Transaction> find(Integer page, Integer size);
    public Transaction get(UUID id);
    public Transaction create(Transaction dto);
    public Transaction update(Transaction dto);
    public void delete(UUID id);

}
