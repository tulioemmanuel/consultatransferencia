package br.com.tulioemmanuel.consultatransferencia.application.service;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import br.com.tulioemmanuel.consultatransferencia.application.dto.BacenNotificationResult;
import br.com.tulioemmanuel.consultatransferencia.application.dto.PendingBacenNotification;
import br.com.tulioemmanuel.consultatransferencia.application.dto.TransferResult;
import br.com.tulioemmanuel.consultatransferencia.application.port.in.TransferMoneyUseCase;
import br.com.tulioemmanuel.consultatransferencia.application.port.out.LoadAccountPort;
import br.com.tulioemmanuel.consultatransferencia.application.port.out.NotifyBacenPort;
import br.com.tulioemmanuel.consultatransferencia.application.port.out.PushToQueuePort;
import br.com.tulioemmanuel.consultatransferencia.domain.entity.Account;
import br.com.tulioemmanuel.consultatransferencia.domain.exception.TransferNotAllowedException;

@Service
public class TransferMoneyService implements TransferMoneyUseCase {

    private static final int HTTP_OK = 200;
    private static final int HTTP_BAD_REQUEST = 400;
    private static final int HTTP_REQUEST_TIMEOUT = 408;

    private final LoadAccountPort loadAccountPort;
    private final NotifyBacenPort notifyBacenPort;
    private final PushToQueuePort pushToQueuePort;

    @Value("${account.api.max_daily_transfer_value}")
    private String maxDailyTransferValue;

    public TransferMoneyService(LoadAccountPort loadAccountPort,
                                NotifyBacenPort notifyBacenPort,
                                PushToQueuePort pushToQueuePort) {
        this.loadAccountPort = loadAccountPort;
        this.notifyBacenPort = notifyBacenPort;
        this.pushToQueuePort = pushToQueuePort;
    }

    @Override
    public TransferResult transfer(String fromAccountHolderName, String toAccountHolderName, BigDecimal value) {
        Account fromAccount = loadAccountPort.loadByCustomerName(fromAccountHolderName);
        Account toAccount = loadAccountPort.loadByCustomerName(toAccountHolderName);

        validateTransfer(fromAccount, toAccount);

        BacenNotificationResult bacenResult = notifyBacenPort.notifyBacen(fromAccount, toAccount, value);

        if (!bacenResult.isSuccess()) {
            pushToQueuePort.push(new PendingBacenNotification(fromAccount, toAccount, value));
            return new TransferResult(HTTP_REQUEST_TIMEOUT, bacenResult.getMessage());
        }

        return new TransferResult(HTTP_OK, bacenResult.getMessage());
    }

    private void validateTransfer(Account from, Account to) {
        if (Boolean.FALSE.equals(from.getIsActive())) {
            throw new TransferNotAllowedException("SOURCE_ACCOUNT_INACTIVE",
                    "Conta fonte não está ativa ou não existe.");
        }
        if (Boolean.FALSE.equals(to.getIsActive())) {
            throw new TransferNotAllowedException("TARGET_ACCOUNT_INACTIVE",
                    "Conta destino não está ativa ou não existe.");
        }
        if (hasTransferExceeded(from)) {
            throw new TransferNotAllowedException("DAILY_LIMIT_EXCEEDED",
                    "Valor excedeu a cota diária.");
        }
    }

    private boolean hasTransferExceeded(Account account) {
        BigDecimal dailyValue = account.getBalance().getDailyTransferedValue();
        return dailyValue.compareTo(new BigDecimal(maxDailyTransferValue)) >= 0;
    }
}
