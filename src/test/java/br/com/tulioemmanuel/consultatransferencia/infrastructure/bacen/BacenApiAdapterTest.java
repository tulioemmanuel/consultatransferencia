package br.com.tulioemmanuel.consultatransferencia.infrastructure.bacen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import br.com.tulioemmanuel.consultatransferencia.application.dto.BacenNotificationResult;
import br.com.tulioemmanuel.consultatransferencia.domain.entity.Account;

@ExtendWith(MockitoExtension.class)
class BacenApiAdapterTest {

    @InjectMocks
    private BacenApiAdapter bacenApiAdapter;

    private Account fromAccount;
    private Account toAccount;
    private BigDecimal value;

    @BeforeEach
    void setUp() {
        fromAccount = Account.createGenericAccount(UUID.randomUUID());
        toAccount = Account.createGenericAccount(UUID.randomUUID());
        value = new BigDecimal("250.50");
    }

    @Test
    void notifyBacen_whenMaxRetriesGreaterThanZero_shouldReturnSuccess() {
        ReflectionTestUtils.setField(bacenApiAdapter, "maxRetries", 3);

        BacenNotificationResult response = bacenApiAdapter.notifyBacen(fromAccount, toAccount, value);

        assertTrue(response.isSuccess());
        assertEquals("Comunicação com o BACEN bem sucedida", response.getMessage());
    }

    @Test
    void notifyBacen_whenMaxRetriesIsZero_shouldReturnFailure() {
        ReflectionTestUtils.setField(bacenApiAdapter, "maxRetries", 0);

        BacenNotificationResult response = bacenApiAdapter.notifyBacen(fromAccount, toAccount, value);

        assertFalse(response.isSuccess());
        assertEquals("Falha ao comunicar com o BACEN", response.getMessage());
    }

    @Test
    void notifyBacen_withOneRetry_shouldReturnSuccess() {
        ReflectionTestUtils.setField(bacenApiAdapter, "maxRetries", 1);

        BacenNotificationResult response = bacenApiAdapter.notifyBacen(fromAccount, toAccount, value);

        assertTrue(response.isSuccess());
        assertEquals("Comunicação com o BACEN bem sucedida", response.getMessage());
    }
}
