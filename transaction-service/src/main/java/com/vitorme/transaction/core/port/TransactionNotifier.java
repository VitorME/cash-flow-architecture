package com.vitorme.transaction.core.port;

import com.vitorme.transaction.core.model.TransactionEvent;

public interface TransactionNotifier {

    public boolean notify(TransactionEvent event);

}
