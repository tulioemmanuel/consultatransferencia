package br.com.tulioemmanuel.consultatransferencia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import br.com.tulioemmanuel.consultatransferencia.dto.ApiResponse;
import br.com.tulioemmanuel.consultatransferencia.dto.BacenRequest;
import br.com.tulioemmanuel.consultatransferencia.dto.BacenResponse;
import br.com.tulioemmanuel.consultatransferencia.exception.TransferNotAllowedExcpetion;
import br.com.tulioemmanuel.consultatransferencia.model.Account;
import br.com.tulioemmanuel.consultatransferencia.model.Balance;
import br.com.tulioemmanuel.consultatransferencia.model.Customer;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    private static final String MAX_DAILY_TRANSFER_VALUE = "5000.00";

    @Mock
    private BacenService bacenService;

    @Mock
    private QueueService queueService;

    @Spy
    @InjectMocks
    private AccountService accountService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(accountService, "API_CADASTRO_MAX_TRANSFER_VALUE", MAX_DAILY_TRANSFER_VALUE);
    }

    @Test
    void getAccountByCustomerName_shouldReturnAccountWithBalance() {
        Account account = accountService.getAccountByCustomerName("John");

        assertNotNull(account);
        assertNotNull(account.getId());
        assertNotNull(account.getBalance());
        assertEquals(new BigDecimal("1000.0"), account.getBalance().getTotalValue());
        assertEquals(Boolean.TRUE, account.getIsActive());
    }

    @Test
    void transferValueToAccount_whenBacenSucceeds_shouldReturnOk() {
        UUID fromId = UUID.randomUUID();
        UUID toId = UUID.randomUUID();
        BigDecimal value = new BigDecimal("100.00");

        BacenResponse bacenResponse = new BacenResponse();
        bacenResponse.setSuccess(true);
        bacenResponse.setMessage("Comunicação com o BACEN bem sucedida");

        when(bacenService.notifyBacen(any(Account.class), any(Account.class), eq(value)))
                .thenReturn(bacenResponse);

        ApiResponse response = accountService.transferValueToAccount(toId, fromId, value);

        assertEquals(HttpStatus.OK.value(), response.getStatus());
        assertEquals("Comunicação com o BACEN bem sucedida", response.getMessage());
        verify(queueService, never()).push(any(BacenRequest.class));
    }

    @Test
    void transferValueToAccount_whenBacenFails_shouldPushToQueueAndReturnRequestTimeout() {
        UUID fromId = UUID.randomUUID();
        UUID toId = UUID.randomUUID();
        BigDecimal value = new BigDecimal("100.00");

        BacenResponse bacenResponse = new BacenResponse();
        bacenResponse.setSuccess(false);
        bacenResponse.setMessage("Falha ao comunicar com o BACEN");

        when(bacenService.notifyBacen(any(Account.class), any(Account.class), eq(value)))
                .thenReturn(bacenResponse);

        ApiResponse response = accountService.transferValueToAccount(toId, fromId, value);

        assertEquals(HttpStatus.REQUEST_TIMEOUT.value(), response.getStatus());
        assertEquals("Falha ao comunicar com o BACEN", response.getMessage());
        verify(queueService).push(any(BacenRequest.class));
    }

    @Test
    void transferValueToAccount_whenFromAccountInactive_shouldThrowTransferNotAllowedException() {
        UUID fromId = UUID.randomUUID();
        UUID toId = UUID.randomUUID();
        BigDecimal value = new BigDecimal("100.00");

        Account inactiveFrom = new Account(fromId, new Customer(),
                new Balance(new BigDecimal("1000.0"), new BigDecimal("0.0")), false);
        Account activeTo = Account.createGenericAccount(toId);

        when(accountService.getAccountById(fromId)).thenReturn(inactiveFrom);
        when(accountService.getAccountById(toId)).thenReturn(activeTo);

        TransferNotAllowedExcpetion exception = assertThrows(TransferNotAllowedExcpetion.class,
                () -> accountService.transferValueToAccount(toId, fromId, value));

        assertEquals(HttpStatus.PRECONDITION_FAILED, exception.getStatusCode());
        assertEquals("Conta fonte não está ativa ou não existe.", exception.getReason());
        verify(bacenService, never()).notifyBacen(any(), any(), any());
    }

    @Test
    void transferValueToAccount_whenToAccountInactive_shouldThrowTransferNotAllowedException() {
        UUID fromId = UUID.randomUUID();
        UUID toId = UUID.randomUUID();
        BigDecimal value = new BigDecimal("100.00");

        Account activeFrom = Account.createGenericAccount(fromId);
        Account inactiveTo = new Account(toId, new Customer(),
                new Balance(new BigDecimal("1000.0"), new BigDecimal("0.0")), false);

        when(accountService.getAccountById(fromId)).thenReturn(activeFrom);
        when(accountService.getAccountById(toId)).thenReturn(inactiveTo);

        TransferNotAllowedExcpetion exception = assertThrows(TransferNotAllowedExcpetion.class,
                () -> accountService.transferValueToAccount(toId, fromId, value));

        assertEquals(HttpStatus.PRECONDITION_FAILED, exception.getStatusCode());
        assertEquals("Conta destino não está ativa ou não existe.", exception.getReason());
        verify(bacenService, never()).notifyBacen(any(), any(), any());
    }

    @Test
    void transferValueToAccount_whenDailyLimitExceeded_shouldThrowTransferNotAllowedException() {
        UUID fromId = UUID.randomUUID();
        UUID toId = UUID.randomUUID();
        BigDecimal value = new BigDecimal("100.00");
        BigDecimal exceededDaily = new BigDecimal("6000.00");

        Account fromWithExceededLimit = new Account(fromId, new Customer(),
                new Balance(new BigDecimal("10000.0"), exceededDaily), true);
        Account activeTo = Account.createGenericAccount(toId);

        when(accountService.getAccountById(fromId)).thenReturn(fromWithExceededLimit);
        when(accountService.getAccountById(toId)).thenReturn(activeTo);

        TransferNotAllowedExcpetion exception = assertThrows(TransferNotAllowedExcpetion.class,
                () -> accountService.transferValueToAccount(toId, fromId, value));

        assertEquals(HttpStatus.PRECONDITION_FAILED, exception.getStatusCode());
        assertEquals("Valor excedeu a cota diária.", exception.getReason());
        verify(bacenService, never()).notifyBacen(any(), any(), any());
    }
}
