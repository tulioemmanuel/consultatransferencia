package br.com.tulioemmanuel.consultatransferencia.infrastructure.queue;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.tulioemmanuel.consultatransferencia.application.dto.PendingBacenNotification;
import br.com.tulioemmanuel.consultatransferencia.domain.entity.Account;

@ExtendWith(MockitoExtension.class)
class QueueAdapterTest {

    @InjectMocks
    private QueueAdapter queueAdapter;

    @Test
    void push_withValidNotification_shouldNotThrow() {
        Account from = Account.createGenericAccount(UUID.randomUUID());
        Account to = Account.createGenericAccount(UUID.randomUUID());
        PendingBacenNotification notification = new PendingBacenNotification(from, to, new BigDecimal("100.00"));

        assertDoesNotThrow(() -> queueAdapter.push(notification));
    }

    @Test
    void push_withNull_shouldNotThrow() {
        assertDoesNotThrow(() -> queueAdapter.push(null));
    }
}
