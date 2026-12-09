package exception;

/** R5: AI call failed, timed out, or returned unparseable output. Thrown in /src/service, caught in HttpApiServer. */
public class AIServiceException extends Exception {
    public AIServiceException(String message) {
        super(message);
    }
}
