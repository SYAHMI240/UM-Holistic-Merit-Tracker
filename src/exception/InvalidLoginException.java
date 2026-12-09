package exception;

/** R3: user ID / password do not match. Thrown in /src/service, caught in HttpApiServer. */
public class InvalidLoginException extends Exception {
    public InvalidLoginException(String message) {
        super(message);
    }
}
