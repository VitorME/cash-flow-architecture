package com.vitorme.rename.core.service;

import java.util.UUID;

import com.vitorme.rename.core.model.Transaction;

public interface TransactionEventService {

    public void transactionCreated(Transaction model);
    public void transactionUpdated(Transaction model);
    public void transactionDeleted(UUID id);

}
