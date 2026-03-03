package br.com.tulioemmanuel.consultatransferencia.domain.entity;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Balance {

    private BigDecimal totalValue;
    private BigDecimal dailyTransferedValue;
}
