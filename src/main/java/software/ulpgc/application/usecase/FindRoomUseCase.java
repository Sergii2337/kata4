package software.ulpgc.application.usecase;

import software.ulpgc.application.exception.RoomNotFoundException;
import software.ulpgc.application.port.in.FindRoom;
import software.ulpgc.application.port.out.RoomRepository;
import software.ulpgc.domain.Room;

public class FindRoomUseCase implements FindRoom {

    private final RoomRepository roomRepository;

    public FindRoomUseCase(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Override
    public Room findRoom(String id) {
        return this.roomRepository.findRoomById(id).orElseThrow(() -> new RoomNotFoundException(id));
    }
}
