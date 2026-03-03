package br.com.tulioemmanuel.consultatransferencia.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TransferResult {

    private int status;
    private String message;
}
