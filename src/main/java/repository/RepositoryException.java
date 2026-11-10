package repository;


public class RepositoryException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * @param message mesaju problemei ( descrierea )
     */
    public RepositoryException(String message) {
        super(message);
    }

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
