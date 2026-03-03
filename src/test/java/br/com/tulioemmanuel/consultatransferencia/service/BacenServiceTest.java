package br.com.tulioemmanuel.consultatransferencia.service;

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

import br.com.tulioemmanuel.consultatransferencia.dto.BacenResponse;
import br.com.tulioemmanuel.consultatransferencia.model.Account;

@ExtendWith(MockitoExtension.class)
class BacenServiceTest {

    @InjectMocks
    private BacenService bacenService;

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
        ReflectionTestUtils.setField(bacenService, "API_BACEN_MAX_RETRIES", 3);

        BacenResponse response = bacenService.notifyBacen(fromAccount, toAccount, value);

        assertTrue(response.getSuccess());
        assertEquals("Comunicação com o BACEN bem sucedida", response.getMessage());
    }

    @Test
    void notifyBacen_whenMaxRetriesIsZero_shouldReturnFailure() {
        ReflectionTestUtils.setField(bacenService, "API_BACEN_MAX_RETRIES", 0);

        BacenResponse response = bacenService.notifyBacen(fromAccount, toAccount, value);

        assertFalse(response.getSuccess());
        assertEquals("Falha ao comunicar com o BACEN", response.getMessage());
    }

    @Test
    void notifyBacen_withOneRetry_shouldReturnSuccess() {
        ReflectionTestUtils.setField(bacenService, "API_BACEN_MAX_RETRIES", 1);

        BacenResponse response = bacenService.notifyBacen(fromAccount, toAccount, value);

        assertTrue(response.getSuccess());
        assertEquals("Comunicação com o BACEN bem sucedida", response.getMessage());
    }
}
