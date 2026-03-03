package br.com.tulioemmanuel.consultatransferencia.service;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import br.com.tulioemmanuel.consultatransferencia.dto.BacenRequest;
import br.com.tulioemmanuel.consultatransferencia.dto.BacenResponse;
import br.com.tulioemmanuel.consultatransferencia.model.Account;

@Service
public class BacenService {

    @Value("${bacen.api.max_retries}")
    private Integer API_BACEN_MAX_RETRIES;

    public BacenResponse notifyBacen(Account from, Account to, BigDecimal value) {

        BacenRequest bacenRequest = new BacenRequest(from, to, value);
        Integer notificationAttempt = 0;
        Boolean isNotificationSuccessful = false;
        BacenResponse bacenResponse = new BacenResponse();

        while (notificationAttempt < API_BACEN_MAX_RETRIES) {
            bacenResponse.setMessage("Comunicação com o BACEN bem sucedida");
            isNotificationSuccessful = true;
            notificationAttempt += 1;
        }

        if (!isNotificationSuccessful) {
            bacenResponse.setMessage("Falha ao comunicar com o BACEN");
        }
        bacenResponse.setSuccess(isNotificationSuccessful);

        return bacenResponse;
    }

}
