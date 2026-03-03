package br.com.tulioemmanuel.consultatransferencia.application.port.out;

import java.math.BigDecimal;

import br.com.tulioemmanuel.consultatransferencia.application.dto.BacenNotificationResult;
import br.com.tulioemmanuel.consultatransferencia.domain.entity.Account;

public interface NotifyBacenPort {

    BacenNotificationResult notifyBacen(Account from, Account to, BigDecimal value);
}
