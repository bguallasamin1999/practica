package ec.com.textilpadilla.sistema.common.exception;

public class DuplicateResourceException extends BusinessException {
    public DuplicateResourceException(String message) {
        super("DUPLICATE", message);
    }
}
