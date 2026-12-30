package software.ulpgc;

import software.ulpgc.application.port.in.CreateRoom;
import software.ulpgc.application.port.in.FindRoom;
import software.ulpgc.application.port.in.ListRooms;
import software.ulpgc.application.port.out.RoomRepository;
import software.ulpgc.application.usecase.CreateRoomUseCase;
import software.ulpgc.application.usecase.FindRoomUseCase;
import software.ulpgc.application.usecase.ListRoomsUseCase;
import software.ulpgc.infrastructure.adapter.in.web.RoomWebService;
import software.ulpgc.infrastructure.adapter.out.memory.InMemoryRoomRepository;

public class Main {

    private static final int PORT = 8080;

    static void main(String[] args) {
        RoomRepository repository = new InMemoryRoomRepository();

        CreateRoom createRoom = new CreateRoomUseCase(repository);
        ListRooms listRooms = new ListRoomsUseCase(repository);
        FindRoom findRoom = new FindRoomUseCase(repository);

        createRoom.createRoom("General");
        createRoom.createRoom("Chess");

        RoomWebService webService = new RoomWebService(listRooms, findRoom, createRoom);
        webService.start(PORT);
    }
}
