package aq.project.exceptions;

public class WalletBalanceExceededException extends RuntimeException {
    public WalletBalanceExceededException(String message) {
        super(message);
    }
}
