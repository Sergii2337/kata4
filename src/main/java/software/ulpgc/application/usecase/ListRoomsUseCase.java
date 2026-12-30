package software.ulpgc.application.usecase;

import software.ulpgc.application.port.in.ListRooms;
import software.ulpgc.application.port.out.RoomRepository;
import software.ulpgc.domain.Room;

import java.util.List;

public class ListRoomsUseCase implements ListRooms {

    private final RoomRepository repository;

    public ListRoomsUseCase(RoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Room> findAll() {
        return repository.findAllRooms();
    }
}
