package aq.project.exceptions;

public class ReservationAmountExceededException extends RuntimeException {
    public ReservationAmountExceededException(String message) {
        super(message);
    }
}
