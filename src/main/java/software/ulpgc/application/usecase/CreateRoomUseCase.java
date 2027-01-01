package software.ulpgc.application.usecase;

import software.ulpgc.application.exception.InvalidRoomNameException;
import software.ulpgc.application.port.in.CreateRoom;
import software.ulpgc.application.port.out.RoomRepository;
import software.ulpgc.domain.Room;

import java.util.UUID;

public class CreateRoomUseCase implements CreateRoom {

    private final RoomRepository roomRepository;

    public CreateRoomUseCase(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Override
    public Room createRoom(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidRoomNameException("Room name is required");
        }
        Room newRoom = new Room(UUID.randomUUID().toString(), name);
        this.roomRepository.save(newRoom);
        return newRoom;
    }
}
