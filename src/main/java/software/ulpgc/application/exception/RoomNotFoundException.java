package software.ulpgc.application.exception;

public class RoomNotFoundException extends RuntimeException {

    public RoomNotFoundException(String id) {
        super("There is no room with id " + id);
    }
}
