package br.com.tulioemmanuel.consultatransferencia.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.Data;

@Data
public class TransferRequestDto {

    private UUID fromAccountId;
    private UUID toAccountId;
    private BigDecimal value;
}
