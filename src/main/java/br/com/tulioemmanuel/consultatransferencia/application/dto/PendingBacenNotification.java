package br.com.tulioemmanuel.consultatransferencia.application.dto;

import java.math.BigDecimal;

import br.com.tulioemmanuel.consultatransferencia.domain.entity.Account;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PendingBacenNotification {

    private Account from;
    private Account to;
    private BigDecimal value;
}
