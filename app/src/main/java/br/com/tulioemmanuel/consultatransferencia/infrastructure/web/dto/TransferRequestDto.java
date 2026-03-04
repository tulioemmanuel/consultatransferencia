package br.com.tulioemmanuel.consultatransferencia.infrastructure.web.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class TransferRequestDto {

    private String fromAccountHolderName;
    private String toAccountHolderName;
    private BigDecimal value;
}
