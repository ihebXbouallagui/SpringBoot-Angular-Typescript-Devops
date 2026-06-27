package tn.esprit.blogservice.exceptions;

public class ToxicCommentException extends RuntimeException {
    public ToxicCommentException(String message) {
        super(message);
    }
}
