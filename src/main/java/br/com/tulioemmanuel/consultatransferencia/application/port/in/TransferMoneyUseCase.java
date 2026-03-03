package br.com.tulioemmanuel.consultatransferencia.application.port.in;

import java.math.BigDecimal;
import java.util.UUID;

import br.com.tulioemmanuel.consultatransferencia.application.dto.TransferResult;

public interface TransferMoneyUseCase {

    TransferResult transfer(UUID fromAccountId, UUID toAccountId, BigDecimal value);
}
