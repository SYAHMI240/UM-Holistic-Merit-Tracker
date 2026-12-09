package exception;

/** R4/R8: the caller's role is not allowed to perform this action. Thrown in /src/service, caught in HttpApiServer. */
public class UnauthorizedActionException extends Exception {
    public UnauthorizedActionException(String message) {
        super(message);
    }
}
