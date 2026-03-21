package com.vitorme.transaction.core.service;

import java.util.UUID;

import com.vitorme.transaction.core.model.Transaction;

public interface TransactionEventService {

    public void transactionCreated(Transaction model);
    public void transactionUpdated(Transaction model);
    public void transactionDeleted(UUID id);

}
