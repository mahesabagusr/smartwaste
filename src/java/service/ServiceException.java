package service;

/**
 * Thrown when a business rule or validation constraint is violated in the
 * service layer. Carries a user-safe message; controllers may surface the
 * message directly while logging the underlying cause separately.
 */
public class ServiceException extends Exception {

    private static final long serialVersionUID = 1L;

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
