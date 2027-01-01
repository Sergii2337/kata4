package software.ulpgc.application.port.in;

import software.ulpgc.domain.Room;

import java.util.List;

public interface ListRooms {
    List<Room> findAll();
}
