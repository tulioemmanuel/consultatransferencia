package br.com.tulioemmanuel.consultatransferencia.infrastructure.web.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import br.com.tulioemmanuel.consultatransferencia.domain.exception.TransferNotAllowedException;
import br.com.tulioemmanuel.consultatransferencia.infrastructure.web.dto.ApiResponseDto;

@RestControllerAdvice
public class TransferNotAllowedExceptionHandler {

    @ExceptionHandler(TransferNotAllowedException.class)
    public ResponseEntity<ApiResponseDto> handleTransferNotAllowed(TransferNotAllowedException ex) {
        HttpStatus status = mapCodeToStatus(ex.getCode());
        return ResponseEntity
                .status(status)
                .body(new ApiResponseDto(status.value(), ex.getMessage()));
    }

    private static HttpStatus mapCodeToStatus(String code) {
        if (code == null) {
            return HttpStatus.PRECONDITION_FAILED;
        }
        return switch (code) {
            case "SOURCE_ACCOUNT_INACTIVE", "TARGET_ACCOUNT_INACTIVE", "DAILY_LIMIT_EXCEEDED" ->
                    HttpStatus.PRECONDITION_FAILED;
            default -> HttpStatus.PRECONDITION_FAILED;
        };
    }
}
