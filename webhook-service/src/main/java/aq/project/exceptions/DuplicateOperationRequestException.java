package aq.project.exceptions;

public class DuplicateOperationRequestException extends RuntimeException {
    public DuplicateOperationRequestException(String message) {
        super(message);
    }
}
