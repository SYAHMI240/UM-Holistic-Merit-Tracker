package exception;

/** R2: same student + same title + same date submitted twice. Thrown in /src/service, caught in HttpApiServer. */
public class DuplicateEntryException extends Exception {
    public DuplicateEntryException(String message) {
        super(message);
    }
}
