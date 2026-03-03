package br.com.tulioemmanuel.consultatransferencia.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.tulioemmanuel.consultatransferencia.dto.BacenRequest;
import br.com.tulioemmanuel.consultatransferencia.model.Account;

@ExtendWith(MockitoExtension.class)
class QueueServiceTest {

    @InjectMocks
    private QueueService queueService;

    @Test
    void push_withValidBacenRequest_shouldNotThrow() {
        Account from = Account.createGenericAccount(UUID.randomUUID());
        Account to = Account.createGenericAccount(UUID.randomUUID());
        BacenRequest request = new BacenRequest(from, to, new BigDecimal("100.00"));

        assertDoesNotThrow(() -> queueService.push(request));
    }

    @Test
    void push_withNullRequest_shouldNotThrow() {
        assertDoesNotThrow(() -> queueService.push(null));
    }
}
