package br.com.tulioemmanuel.consultatransferencia.infrastructure.queue;

import org.springframework.stereotype.Component;

import br.com.tulioemmanuel.consultatransferencia.application.dto.PendingBacenNotification;
import br.com.tulioemmanuel.consultatransferencia.application.port.out.PushToQueuePort;

@Component
public class QueueAdapter implements PushToQueuePort {

    @Override
    public void push(PendingBacenNotification notification) {
        // TODO: publish to message queue (e.g. RabbitMQ, SQS)
    }
}
