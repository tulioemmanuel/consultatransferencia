package br.com.tulioemmanuel.consultatransferencia.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.tulioemmanuel.consultatransferencia.application.port.out.LoadAccountPort;
import br.com.tulioemmanuel.consultatransferencia.domain.entity.Account;

@ExtendWith(MockitoExtension.class)
class GetAccountServiceTest {

    @Mock
    private LoadAccountPort loadAccountPort;

    @InjectMocks
    private GetAccountService getAccountService;

    @Test
    void getAccountByCustomerName_shouldReturnAccountFromPort() {
        String customerName = "John";
        Account expectedAccount = Account.createGenericAccount(UUID.randomUUID());
        when(loadAccountPort.loadByCustomerName(customerName)).thenReturn(expectedAccount);

        Account result = getAccountService.getAccountByCustomerName(customerName);

        assertNotNull(result);
        assertEquals(expectedAccount.getId(), result.getId());
        assertEquals(new BigDecimal("1000.0"), result.getBalance().getTotalValue());
        assertEquals(Boolean.TRUE, result.getIsActive());
    }
}
