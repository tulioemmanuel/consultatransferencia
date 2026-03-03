package br.com.tulioemmanuel.consultatransferencia.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.tulioemmanuel.consultatransferencia.domain.entity.Account;

@ExtendWith(MockitoExtension.class)
class InMemoryAccountAdapterTest {

    @InjectMocks
    private InMemoryAccountAdapter inMemoryAccountAdapter;

    @Test
    void loadById_shouldReturnGenericAccount() {
        UUID id = UUID.randomUUID();

        Account account = inMemoryAccountAdapter.loadById(id);

        assertNotNull(account);
        assertEquals(id, account.getId());
        assertEquals(new BigDecimal("1000.0"), account.getBalance().getTotalValue());
        assertEquals(Boolean.TRUE, account.getIsActive());
    }

    @Test
    void loadByCustomerName_shouldReturnGenericAccountWithRandomId() {
        Account account = inMemoryAccountAdapter.loadByCustomerName("John");

        assertNotNull(account);
        assertNotNull(account.getId());
        assertEquals(new BigDecimal("1000.0"), account.getBalance().getTotalValue());
        assertEquals(Boolean.TRUE, account.getIsActive());
    }
}
