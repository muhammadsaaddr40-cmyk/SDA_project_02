/** Thrown when the user enters wrong data. The message is shown in a dialog. */
public class ValidationException extends Exception {
    public ValidationException(String message) { super(message); }
}
