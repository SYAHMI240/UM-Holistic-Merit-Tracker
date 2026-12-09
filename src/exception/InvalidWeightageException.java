package exception;

/** R6: component weights do not sum to 100, or a score is outside 0..weight. Thrown in /src/service, caught in HttpApiServer. */
public class InvalidWeightageException extends Exception {
    public InvalidWeightageException(String message) {
        super(message);
    }
}
