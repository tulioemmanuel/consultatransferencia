package br.com.tulioemmanuel.consultatransferencia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApiResponse {
    
    public Integer status;
    public String message;


}
