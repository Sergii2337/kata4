package software.ulpgc.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.application.exception.InvalidRoomNameException;
import software.ulpgc.application.exception.RoomNotFoundException;
import software.ulpgc.application.port.in.CreateRoom;
import software.ulpgc.application.port.in.FindRoom;
import software.ulpgc.application.port.in.ListRooms;
import software.ulpgc.application.port.out.RoomRepository;
import software.ulpgc.domain.Room;
import software.ulpgc.infrastructure.adapter.out.memory.InMemoryRoomRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoomUseCasesTest {

    private final RoomRepository repository = new InMemoryRoomRepository();
    private final CreateRoom createRoom = new CreateRoomUseCase(repository);
    private final FindRoom findRoom = new FindRoomUseCase(repository);
    private final ListRooms listRooms = new ListRoomsUseCase(repository);

    @Test
    void createdRoomCanBeFoundById() {
        Room created = createRoom.createRoom("Chess");

        assertEquals("Chess", created.name());
        assertEquals(created, findRoom.findRoom(created.id()));
    }

    @Test
    void roomsAreListedInCreationOrder() {
        Room first = createRoom.createRoom("General");
        Room second = createRoom.createRoom("Chess");

        assertEquals(List.of(first, second), listRooms.findAll());
    }

    @Test
    void listIsEmptyWhenThereAreNoRooms() {
        assertTrue(listRooms.findAll().isEmpty());
    }

    @Test
    void roomWithoutNameIsRejectedAndNotSaved() {
        assertThrows(InvalidRoomNameException.class, () -> createRoom.createRoom(null));
        assertThrows(InvalidRoomNameException.class, () -> createRoom.createRoom(""));
        assertThrows(InvalidRoomNameException.class, () -> createRoom.createRoom("   "));

        assertTrue(listRooms.findAll().isEmpty());
    }

    @Test
    void unknownIdIsNotFound() {
        assertThrows(RoomNotFoundException.class, () -> findRoom.findRoom("99"));
    }
}
