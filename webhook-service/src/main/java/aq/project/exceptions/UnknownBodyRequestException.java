package aq.project.exceptions;

public class UnknownBodyRequestException extends RuntimeException {
    public UnknownBodyRequestException(String message) {
        super(message);
    }
}
