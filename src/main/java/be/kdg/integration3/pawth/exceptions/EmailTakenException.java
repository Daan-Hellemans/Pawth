package be.kdg.integration3.pawth.exceptions;

public class EmailTakenException extends RuntimeException{
    public EmailTakenException(String email) {
        super("Email already registered: " + email);
    }
}
