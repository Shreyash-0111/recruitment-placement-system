package exception;

public class ApplicationNotFoundException extends Exception {

    private static final long serialVersionUID = 1L;

    public ApplicationNotFoundException(String message) {
        super(message);
    }
}
