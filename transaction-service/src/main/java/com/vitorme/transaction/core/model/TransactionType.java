package com.vitorme.transaction.core.model;

public enum TransactionType {

    CREDIT,
    DEBIT;

    public int signal() {
        return switch (this){
            case CREDIT -> +1;
            case DEBIT  -> -1;
        };
    }

}
