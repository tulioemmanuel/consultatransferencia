package br.com.tulioemmanuel.consultatransferencia.application.port.out;

import br.com.tulioemmanuel.consultatransferencia.application.dto.PendingBacenNotification;

public interface PushToQueuePort {

    void push(PendingBacenNotification notification);
}
