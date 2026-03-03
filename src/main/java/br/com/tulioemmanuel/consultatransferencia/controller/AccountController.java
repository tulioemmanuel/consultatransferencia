package br.com.tulioemmanuel.consultatransferencia.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient.ResponseSpec;

import br.com.tulioemmanuel.consultatransferencia.dto.ApiResponse;
import br.com.tulioemmanuel.consultatransferencia.dto.TransferRequest;
import br.com.tulioemmanuel.consultatransferencia.model.Account;
import br.com.tulioemmanuel.consultatransferencia.service.AccountService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Slf4j
@RestController
@RequestMapping("/account")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @GetMapping
    public ResponseEntity<Account> getAccountByCustumerName(@RequestParam String name) {
        return ResponseEntity.ok(accountService.getAccountByCustomerName(name));
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody TransferRequest transferReq) {
        ApiResponse response = accountService.transferValueToAccount(transferReq.getFromAccountId(), transferReq.getToAccountId(),
                transferReq.getValue());
        return ResponseEntity.ok(response);
    }

}
