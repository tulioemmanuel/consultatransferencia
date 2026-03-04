package br.com.tulioemmanuel.consultatransferencia.infrastructure.web.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.tulioemmanuel.consultatransferencia.application.dto.TransferResult;
import br.com.tulioemmanuel.consultatransferencia.application.port.in.GetAccountUseCase;
import br.com.tulioemmanuel.consultatransferencia.application.port.in.TransferMoneyUseCase;
import br.com.tulioemmanuel.consultatransferencia.domain.entity.Account;
import br.com.tulioemmanuel.consultatransferencia.infrastructure.web.dto.ApiResponseDto;
import br.com.tulioemmanuel.consultatransferencia.infrastructure.web.dto.TransferRequestDto;

@RestController
@RequestMapping("/account")
public class AccountController {

    private final GetAccountUseCase getAccountUseCase;
    private final TransferMoneyUseCase transferMoneyUseCase;

    public AccountController(GetAccountUseCase getAccountUseCase, TransferMoneyUseCase transferMoneyUseCase) {
        this.getAccountUseCase = getAccountUseCase;
        this.transferMoneyUseCase = transferMoneyUseCase;
    }

    @GetMapping
    public ResponseEntity<Account> getAccountByCustomerName(@RequestParam String name) {
        return ResponseEntity.ok(getAccountUseCase.getAccountByCustomerName(name));
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponseDto> transfer(@RequestBody TransferRequestDto request) {
        TransferResult result = transferMoneyUseCase.transfer(
                request.getFromAccountHolderName(),
                request.getToAccountHolderName(),
                request.getValue()
        );
        return ResponseEntity.ok(new ApiResponseDto(result.getStatus(), result.getMessage()));
    }
}
