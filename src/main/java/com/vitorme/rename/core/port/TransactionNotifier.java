package com.vitorme.rename.core.port;

import com.vitorme.rename.core.model.TransactionEvent;

public interface TransactionNotifier {

    public boolean notify(TransactionEvent event);

}
