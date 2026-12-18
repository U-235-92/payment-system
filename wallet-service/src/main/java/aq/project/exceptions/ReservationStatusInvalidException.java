package aq.project.exceptions;

public class ReservationStatusInvalidException extends RuntimeException {
    public ReservationStatusInvalidException(String message) {
        super(message);
    }
}
