package br.com.tulioemmanuel.consultatransferencia.dto;

import java.math.BigDecimal;

import br.com.tulioemmanuel.consultatransferencia.model.Account;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BacenRequest {

    private Account from;
    private Account to;
    private BigDecimal value;

}
