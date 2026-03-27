package ec.com.textilpadilla.sistema.common.exception;

public class InvalidStateTransitionException extends BusinessException {
    public InvalidStateTransitionException(String from, String to) {
        super("INVALID_TRANSITION", "Transicion de estado no permitida: " + from + " -> " + to);
    }
}
