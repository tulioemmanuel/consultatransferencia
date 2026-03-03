package br.com.tulioemmanuel.consultatransferencia.application.service;

import org.springframework.stereotype.Service;

import br.com.tulioemmanuel.consultatransferencia.application.port.in.GetAccountUseCase;
import br.com.tulioemmanuel.consultatransferencia.application.port.out.LoadAccountPort;
import br.com.tulioemmanuel.consultatransferencia.domain.entity.Account;

@Service
public class GetAccountService implements GetAccountUseCase {

    private final LoadAccountPort loadAccountPort;

    public GetAccountService(LoadAccountPort loadAccountPort) {
        this.loadAccountPort = loadAccountPort;
    }

    @Override
    public Account getAccountByCustomerName(String customerName) {
        return loadAccountPort.loadByCustomerName(customerName);
    }
}
