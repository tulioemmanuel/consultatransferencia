package br.com.tulioemmanuel.consultatransferencia.dto;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.Data;

@Data
public class TransferRequest {

    private UUID fromAccountId;
    private UUID toAccountId;
    private BigDecimal value;
    
}
