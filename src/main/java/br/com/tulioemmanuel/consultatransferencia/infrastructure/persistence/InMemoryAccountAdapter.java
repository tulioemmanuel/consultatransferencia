package br.com.tulioemmanuel.consultatransferencia.infrastructure.persistence;

import java.util.UUID;

import org.springframework.stereotype.Component;

import br.com.tulioemmanuel.consultatransferencia.application.port.out.LoadAccountPort;
import br.com.tulioemmanuel.consultatransferencia.domain.entity.Account;

@Component
public class InMemoryAccountAdapter implements LoadAccountPort {

    @Override
    public Account loadById(UUID accountId) {
        return Account.createGenericAccount(accountId);
    }

    @Override
    public Account loadByCustomerName(String customerName) {
        return Account.createGenericAccount(UUID.randomUUID());
    }
}
