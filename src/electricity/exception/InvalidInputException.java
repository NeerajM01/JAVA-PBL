package electricity.exception;

/**
 * EXCEPTION HANDLING: our own (custom) checked exception.
 *
 * It is thrown whenever the user gives bad data, for example
 * negative watts, more than 24 hours per day, or text instead of a number.
 * Because it extends Exception (not RuntimeException), Java FORCES us to
 * either catch it or declare it with "throws".
 */
public class InvalidInputException extends Exception {

    private static final long serialVersionUID = 1L; // just removes a compiler warning

    public InvalidInputException(String message) {
        super(message);
    }
}
