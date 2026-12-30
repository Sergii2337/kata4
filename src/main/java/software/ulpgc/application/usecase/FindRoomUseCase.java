package software.ulpgc.application.usecase;

import software.ulpgc.application.exception.RoomNotFoundException;
import software.ulpgc.application.port.in.FindRoom;
import software.ulpgc.application.port.out.RoomRepository;
import software.ulpgc.domain.Room;

public class FindRoomUseCase implements FindRoom {

    private final RoomRepository repository;

    public FindRoomUseCase(RoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public Room findRoom(String id) {
        return repository.findById(id).orElseThrow(() -> new RoomNotFoundException(id));
    }
}
