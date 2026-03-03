package br.com.tulioemmanuel.consultatransferencia.exception;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.server.ResponseStatusException;

public class TransferNotAllowedExcpetion extends ResponseStatusException {

    public TransferNotAllowedExcpetion(HttpStatusCode status, @Nullable String reason) {
        super(status, reason);
    }

}
