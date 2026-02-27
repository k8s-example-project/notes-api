package shgo.k8s.example.notes_api.exception;

/**
 * Exception thrown when a note with the given identifier cannot be found for a user.
 */
public class NoteNotFoundException extends RuntimeException {

    public NoteNotFoundException(String message) {
        super(message);
    }
}