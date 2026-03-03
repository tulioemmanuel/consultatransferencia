package br.com.tulioemmanuel.consultatransferencia.application.port.out;

import java.util.UUID;

import br.com.tulioemmanuel.consultatransferencia.domain.entity.Account;

public interface LoadAccountPort {

    Account loadById(UUID accountId);

    Account loadByCustomerName(String customerName);
}
