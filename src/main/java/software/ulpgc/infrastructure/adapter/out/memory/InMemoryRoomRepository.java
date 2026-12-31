package software.ulpgc.infrastructure.adapter.out.memory;

import software.ulpgc.application.port.out.RoomRepository;
import software.ulpgc.domain.Room;

import java.util.*;

public class InMemoryRoomRepository implements RoomRepository {

    private final Map<String, Room> rooms = new LinkedHashMap<>();

    @Override
    synchronized public void save(Room room) {
        rooms.put(room.id(), room);
    }

    @Override
    synchronized public List<Room> findAllRooms() {
        return new ArrayList<>(rooms.values());
    }

    @Override
    synchronized public Optional<Room> findRoomById(String id) {
        return Optional.ofNullable(rooms.get(id));
    }
}
