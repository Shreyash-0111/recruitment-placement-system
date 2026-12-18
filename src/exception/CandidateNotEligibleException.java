package exception;

public class CandidateNotEligibleException extends Exception {

    private static final long serialVersionUID = 1L;

    public CandidateNotEligibleException(String message) {
        super(message);
    }
}
