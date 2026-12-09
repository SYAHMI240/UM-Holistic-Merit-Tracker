package exception;

/** R1/R7/R8: blank title, bad or future date, hours <= 0, unknown id, or non-PENDING review. Thrown in /src/service, caught in HttpApiServer. */
public class InvalidEntryException extends Exception {
    public InvalidEntryException(String message) {
        super(message);
    }
}
