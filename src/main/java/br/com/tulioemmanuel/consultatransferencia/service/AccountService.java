package br.com.tulioemmanuel.consultatransferencia.service;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import br.com.tulioemmanuel.consultatransferencia.dto.ApiResponse;
import br.com.tulioemmanuel.consultatransferencia.dto.BacenRequest;
import br.com.tulioemmanuel.consultatransferencia.dto.BacenResponse;
import br.com.tulioemmanuel.consultatransferencia.exception.TransferNotAllowedExcpetion;
import br.com.tulioemmanuel.consultatransferencia.model.Account;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AccountService {

    @Value("${account.api.url}")
    private String API_CADASTRO_URL;
    @Value("${account.api.max_daily_transfer_value}")
    private String API_CADASTRO_MAX_TRANSFER_VALUE;
    @Autowired
    private BacenService bacenService;
    @Autowired
    private QueueService queueService;

    public Account getAccountByCustomerName(String name) {
        UUID accountId = UUID.randomUUID();
        Account acc = Account.createGenericAccount(accountId);
        return acc;
    }

    protected Account getAccountById(UUID id) {
        return Account.createGenericAccount(id);
    }

    private Boolean hasTransferExceeded(Account acc) {
        BigDecimal dailyValue = acc.getBalance().getDailyTransferedValue();
        if (dailyValue.compareTo(new BigDecimal(API_CADASTRO_MAX_TRANSFER_VALUE)) < 0)
            return false;
        return true;
    }

    private Boolean isTransferValid(Account from, Account to, BigDecimal value) {
        if (!from.getIsActive())
            throw new TransferNotAllowedExcpetion(HttpStatus.PRECONDITION_FAILED,
                    "Conta fonte não está ativa ou não existe.");
        if (!to.getIsActive())
            throw new TransferNotAllowedExcpetion(HttpStatus.PRECONDITION_FAILED,
                    "Conta destino não está ativa ou não existe.");
        if (hasTransferExceeded(from))
            throw new TransferNotAllowedExcpetion(HttpStatus.PRECONDITION_FAILED, "Valor excedeu a cota diária.");
        return true;
    }

    public ApiResponse transferValueToAccount(UUID to, UUID from, BigDecimal value) {
        Account fromAccount = getAccountById(from);
        Account toAccount = getAccountById(to);
        Boolean isValidTransfer = isTransferValid(fromAccount, toAccount, value);
        if (isValidTransfer) {
            BacenResponse bacenResponse = bacenService.notifyBacen(fromAccount, toAccount, value);
            if (!bacenResponse.getSuccess()) {
                queueService.push(new BacenRequest(fromAccount, toAccount, value));
                return new ApiResponse(HttpStatus.REQUEST_TIMEOUT.value(), bacenResponse.getMessage());
            }
            return new ApiResponse(HttpStatus.OK.value(), bacenResponse.getMessage());
        }
        return new ApiResponse(HttpStatus.BAD_REQUEST.value(), "Transferência inválida");
    }

}
