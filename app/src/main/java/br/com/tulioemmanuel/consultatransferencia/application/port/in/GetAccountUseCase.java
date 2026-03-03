package br.com.tulioemmanuel.consultatransferencia.application.port.in;

import br.com.tulioemmanuel.consultatransferencia.domain.entity.Account;

public interface GetAccountUseCase {

    Account getAccountByCustomerName(String customerName);
}
