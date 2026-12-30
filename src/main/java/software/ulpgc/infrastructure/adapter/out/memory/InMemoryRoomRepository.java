package software.ulpgc.infrastructure.adapter.out.memory;

import software.ulpgc.application.port.out.RoomRepository;
import software.ulpgc.domain.Room;

import java.util.*;

// Javalin can handle several requests at the same time, so the methods are synchronized
public class InMemoryRoomRepository implements RoomRepository {

    private final Map<String, Room> rooms = new LinkedHashMap<>();

    @Override
    public synchronized Optional<Room> findById(String id) {
        return Optional.ofNullable(rooms.get(id));
    }

    @Override
    public synchronized void save(Room room) {
        rooms.put(room.id(), room);
    }

    @Override
    public synchronized List<Room> findAllRooms() {
        return new ArrayList<>(rooms.values());
    }
}
