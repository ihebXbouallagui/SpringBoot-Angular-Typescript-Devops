package tn.esprit.blogservice.exceptions;

public class DuplicateReactionException extends RuntimeException {
    public DuplicateReactionException(String message) {
        super(message);
    }
}