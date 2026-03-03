package br.com.tulioemmanuel.consultatransferencia.infrastructure.bacen;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import br.com.tulioemmanuel.consultatransferencia.application.dto.BacenNotificationResult;
import br.com.tulioemmanuel.consultatransferencia.application.port.out.NotifyBacenPort;
import br.com.tulioemmanuel.consultatransferencia.domain.entity.Account;

@Component
public class BacenApiAdapter implements NotifyBacenPort {

    @Value("${bacen.api.max_retries}")
    private Integer maxRetries;

    @Override
    public BacenNotificationResult notifyBacen(Account from, Account to, BigDecimal value) {
        BacenNotificationResult result = new BacenNotificationResult();
        int attempt = 0;
        boolean success = false;

        while (attempt < maxRetries) {
            result.setMessage("Comunicação com o BACEN bem sucedida");
            success = true;
            attempt++;
        }

        if (!success) {
            result.setMessage("Falha ao comunicar com o BACEN");
        }
        result.setSuccess(success);

        return result;
    }
}
