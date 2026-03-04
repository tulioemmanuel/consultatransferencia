package br.com.tulioemmanuel.consultatransferencia.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import br.com.tulioemmanuel.consultatransferencia.application.dto.BacenNotificationResult;
import br.com.tulioemmanuel.consultatransferencia.application.dto.PendingBacenNotification;
import br.com.tulioemmanuel.consultatransferencia.application.dto.TransferResult;
import br.com.tulioemmanuel.consultatransferencia.application.port.out.LoadAccountPort;
import br.com.tulioemmanuel.consultatransferencia.application.port.out.NotifyBacenPort;
import br.com.tulioemmanuel.consultatransferencia.application.port.out.PushToQueuePort;
import br.com.tulioemmanuel.consultatransferencia.domain.entity.Account;
import br.com.tulioemmanuel.consultatransferencia.domain.entity.Balance;
import br.com.tulioemmanuel.consultatransferencia.domain.entity.Customer;
import br.com.tulioemmanuel.consultatransferencia.domain.exception.TransferNotAllowedException;

@ExtendWith(MockitoExtension.class)
class TransferMoneyServiceTest {

    private static final String MAX_DAILY_TRANSFER_VALUE = "5000.00";

    @Mock
    private LoadAccountPort loadAccountPort;

    @Mock
    private NotifyBacenPort notifyBacenPort;

    @Mock
    private PushToQueuePort pushToQueuePort;

    @InjectMocks
    private TransferMoneyService transferMoneyService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(transferMoneyService, "maxDailyTransferValue", MAX_DAILY_TRANSFER_VALUE);
    }

    @Test
    void transfer_whenBacenSucceeds_shouldReturnOk() {
        String fromHolder = "Alice";
        String toHolder = "Bob";
        BigDecimal value = new BigDecimal("100.00");
        Account fromAccount = Account.createGenericAccount(UUID.randomUUID());
        Account toAccount = Account.createGenericAccount(UUID.randomUUID());

        when(loadAccountPort.loadByCustomerName(fromHolder)).thenReturn(fromAccount);
        when(loadAccountPort.loadByCustomerName(toHolder)).thenReturn(toAccount);
        BacenNotificationResult successResult = new BacenNotificationResult();
        successResult.setSuccess(true);
        successResult.setMessage("Comunicação com o BACEN bem sucedida");
        when(notifyBacenPort.notifyBacen(any(Account.class), any(Account.class), eq(value)))
                .thenReturn(successResult);

        TransferResult result = transferMoneyService.transfer(fromHolder, toHolder, value);

        assertEquals(200, result.getStatus());
        assertEquals("Comunicação com o BACEN bem sucedida", result.getMessage());
        verify(pushToQueuePort, never()).push(any(PendingBacenNotification.class));
    }

    @Test
    void transfer_whenBacenFails_shouldPushToQueueAndReturnRequestTimeout() {
        String fromHolder = "Alice";
        String toHolder = "Bob";
        BigDecimal value = new BigDecimal("100.00");
        Account fromAccount = Account.createGenericAccount(UUID.randomUUID());
        Account toAccount = Account.createGenericAccount(UUID.randomUUID());

        when(loadAccountPort.loadByCustomerName(fromHolder)).thenReturn(fromAccount);
        when(loadAccountPort.loadByCustomerName(toHolder)).thenReturn(toAccount);
        BacenNotificationResult failureResult = new BacenNotificationResult();
        failureResult.setSuccess(false);
        failureResult.setMessage("Falha ao comunicar com o BACEN");
        when(notifyBacenPort.notifyBacen(any(Account.class), any(Account.class), eq(value)))
                .thenReturn(failureResult);

        TransferResult result = transferMoneyService.transfer(fromHolder, toHolder, value);

        assertEquals(HttpStatus.REQUEST_TIMEOUT.value(), result.getStatus());
        assertEquals("Falha ao comunicar com o BACEN", result.getMessage());
        verify(pushToQueuePort).push(any(PendingBacenNotification.class));
    }

    @Test
    void transfer_whenFromAccountInactive_shouldThrowTransferNotAllowedException() {
        String fromHolder = "Alice";
        String toHolder = "Bob";
        BigDecimal value = new BigDecimal("100.00");
        Account inactiveFrom = new Account(UUID.randomUUID(), new Customer(),
                new Balance(new BigDecimal("1000.0"), new BigDecimal("0.0")), false);
        Account activeTo = Account.createGenericAccount(UUID.randomUUID());

        when(loadAccountPort.loadByCustomerName(fromHolder)).thenReturn(inactiveFrom);
        when(loadAccountPort.loadByCustomerName(toHolder)).thenReturn(activeTo);

        TransferNotAllowedException ex = assertThrows(TransferNotAllowedException.class,
                () -> transferMoneyService.transfer(fromHolder, toHolder, value));

        assertEquals("SOURCE_ACCOUNT_INACTIVE", ex.getCode());
        assertEquals("Conta fonte não está ativa ou não existe.", ex.getMessage());
        verify(notifyBacenPort, never()).notifyBacen(any(), any(), any());
    }

    @Test
    void transfer_whenToAccountInactive_shouldThrowTransferNotAllowedException() {
        String fromHolder = "Alice";
        String toHolder = "Bob";
        BigDecimal value = new BigDecimal("100.00");
        Account activeFrom = Account.createGenericAccount(UUID.randomUUID());
        Account inactiveTo = new Account(UUID.randomUUID(), new Customer(),
                new Balance(new BigDecimal("1000.0"), new BigDecimal("0.0")), false);

        when(loadAccountPort.loadByCustomerName(fromHolder)).thenReturn(activeFrom);
        when(loadAccountPort.loadByCustomerName(toHolder)).thenReturn(inactiveTo);

        TransferNotAllowedException ex = assertThrows(TransferNotAllowedException.class,
                () -> transferMoneyService.transfer(fromHolder, toHolder, value));

        assertEquals("TARGET_ACCOUNT_INACTIVE", ex.getCode());
        assertEquals("Conta destino não está ativa ou não existe.", ex.getMessage());
        verify(notifyBacenPort, never()).notifyBacen(any(), any(), any());
    }

    @Test
    void transfer_whenDailyLimitExceeded_shouldThrowTransferNotAllowedException() {
        String fromHolder = "Alice";
        String toHolder = "Bob";
        BigDecimal value = new BigDecimal("100.00");
        BigDecimal exceededDaily = new BigDecimal("6000.00");
        Account fromWithExceededLimit = new Account(UUID.randomUUID(), new Customer(),
                new Balance(new BigDecimal("10000.0"), exceededDaily), true);
        Account activeTo = Account.createGenericAccount(UUID.randomUUID());

        when(loadAccountPort.loadByCustomerName(fromHolder)).thenReturn(fromWithExceededLimit);
        when(loadAccountPort.loadByCustomerName(toHolder)).thenReturn(activeTo);

        TransferNotAllowedException ex = assertThrows(TransferNotAllowedException.class,
                () -> transferMoneyService.transfer(fromHolder, toHolder, value));

        assertEquals("DAILY_LIMIT_EXCEEDED", ex.getCode());
        assertEquals("Valor excedeu a cota diária.", ex.getMessage());
        verify(notifyBacenPort, never()).notifyBacen(any(), any(), any());
    }
}
