package aq.project.exceptions;

public class UnexpectedPaymentTypeException extends RuntimeException {
    public UnexpectedPaymentTypeException(String message) {
        super(message);
    }
}
