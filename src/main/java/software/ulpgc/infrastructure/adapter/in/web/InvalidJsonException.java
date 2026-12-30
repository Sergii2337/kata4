package software.ulpgc.infrastructure.adapter.in.web;

public class InvalidJsonException extends RuntimeException {

    public InvalidJsonException(String message) {
        super(message);
    }
}
