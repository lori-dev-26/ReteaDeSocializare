package validation;

public class ValidationException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * Creeaza exceptia
     * @param message
     */
    public ValidationException(String message) {
        super(message);
    }
}
