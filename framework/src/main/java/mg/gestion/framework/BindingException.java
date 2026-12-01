package mg.gestion.framework;

/**
 * Sprint 7 : levee lorsqu'un parametre ne peut pas etre converti ou lie.
 */
public class BindingException extends RuntimeException {

    public BindingException(String message) {
        super(message);
    }

    public BindingException(String message, Throwable cause) {
        super(message, cause);
    }
}
