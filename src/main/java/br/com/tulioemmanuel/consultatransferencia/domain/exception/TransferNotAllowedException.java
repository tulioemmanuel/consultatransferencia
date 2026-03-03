package br.com.tulioemmanuel.consultatransferencia.domain.exception;

/**
 * Domain exception when a transfer is not allowed (inactive account, daily limit exceeded, etc.).
 */
public class TransferNotAllowedException extends RuntimeException {

    private final String code;

    public TransferNotAllowedException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
