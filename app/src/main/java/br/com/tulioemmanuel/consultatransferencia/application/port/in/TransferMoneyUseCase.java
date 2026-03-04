package br.com.tulioemmanuel.consultatransferencia.application.port.in;

import java.math.BigDecimal;

import br.com.tulioemmanuel.consultatransferencia.application.dto.TransferResult;

public interface TransferMoneyUseCase {

    TransferResult transfer(String fromAccountHolderName, String toAccountHolderName, BigDecimal value);
}
