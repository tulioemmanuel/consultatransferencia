package br.com.tulioemmanuel.consultatransferencia.domain.entity;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Account {

    private UUID id;
    private Customer customer;
    private Balance balance;
    private Boolean isActive;

    public static Account createGenericAccount(UUID id) {
        return new Account(
                id,
                new Customer(),
                new Balance(new BigDecimal("1000.0"), new BigDecimal("0.0")),
                true
        );
    }
}
