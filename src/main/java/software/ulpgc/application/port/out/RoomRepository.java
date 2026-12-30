package software.ulpgc.application.port.out;

import software.ulpgc.domain.Room;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {
    Optional<Room> findById(String id);
    void save(Room room);
    List<Room> findAllRooms();
}
