package software.ulpgc.application.usecase;

import software.ulpgc.application.port.in.ListRooms;
import software.ulpgc.application.port.out.RoomRepository;
import software.ulpgc.domain.Room;

import java.util.List;

public class ListRoomsUseCase implements ListRooms {

    private final RoomRepository roomRepository;

    public ListRoomsUseCase(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Override
    public List<Room> findAll() {
        return this.roomRepository.findAllRooms();
    }
}
