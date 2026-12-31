package software.ulpgc.application.port.out;

import software.ulpgc.domain.Room;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {
    void save(Room room);
    List<Room> findAllRooms();
    Optional<Room> findRoomById(String id);
}
