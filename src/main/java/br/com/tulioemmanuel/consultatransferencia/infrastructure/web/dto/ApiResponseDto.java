package br.com.tulioemmanuel.consultatransferencia.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApiResponseDto {

    private Integer status;
    private String message;
}
