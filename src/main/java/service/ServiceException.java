package service;

public class ServiceException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * @param message eroare descrisa
     */
    public ServiceException(String message) {
        super(message);
    }
}
