package software.ulpgc.application.usecase;

import software.ulpgc.application.exception.InvalidRoomNameException;
import software.ulpgc.application.port.in.CreateRoom;
import software.ulpgc.application.port.out.RoomRepository;
import software.ulpgc.domain.Room;

import java.util.UUID;

public class CreateRoomUseCase implements CreateRoom {

    private final RoomRepository repository;

    public CreateRoomUseCase(RoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public Room createRoom(String name) {
        if(name == null) {
            throw new InvalidRoomNameException("Room name cannot be null");
        }
        if(name.isBlank()) {
            throw new InvalidRoomNameException("Room name cannot be empty");
        }
        Room created = new Room(UUID.randomUUID().toString(), name);
        repository.save(created);
        return created;
    }
}
