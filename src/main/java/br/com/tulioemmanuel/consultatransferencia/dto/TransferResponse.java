package br.com.tulioemmanuel.consultatransferencia.dto;

import lombok.Data;


public class TransferResponse extends ApiResponse{
    
    public TransferResponse(Integer status, String message) {
        super(status, message);
        //TODO Auto-generated constructor stub
    }

    BacenResponse bacenResponse;

}
