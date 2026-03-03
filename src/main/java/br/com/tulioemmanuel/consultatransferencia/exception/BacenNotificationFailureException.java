package br.com.tulioemmanuel.consultatransferencia.exception;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.server.ResponseStatusException;

public class BacenNotificationFailureException extends ResponseStatusException {

    public BacenNotificationFailureException(HttpStatusCode status, @Nullable String reason) {
        super(status, reason);
    }
    
}
