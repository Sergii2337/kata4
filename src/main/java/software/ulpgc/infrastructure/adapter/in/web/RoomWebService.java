package software.ulpgc.infrastructure.adapter.in.web;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import org.jetbrains.annotations.NotNull;
import software.ulpgc.application.exception.RoomNotFoundException;
import software.ulpgc.application.port.in.CreateRoom;
import software.ulpgc.application.port.in.FindRoom;
import software.ulpgc.application.port.in.ListRooms;
import software.ulpgc.domain.Room;

import java.util.List;

public class RoomWebService {

    private static final int NOT_FOUND = 404;

    private final FindRoom findRoom;
    private final ListRooms listRooms;
    private final CreateRoom createRoom;

    public RoomWebService(FindRoom findRoom, ListRooms listRooms, CreateRoom createRoom) {
        this.findRoom = findRoom;
        this.listRooms = listRooms;
        this.createRoom = createRoom;
    }

    public void start(int port) {
        Javalin.create(this::init).start(port);
    }

    private void init(JavalinConfig config) {
        config.routes.get("/rooms", this::list);
        config.routes.get("/rooms/{id}", this::find);

        config.routes.exception(RoomNotFoundException.class, (e, ctx) -> {
            ctx.status(NOT_FOUND);
            ctx.contentType("application/json");
            ctx.result(new Gson().toJson(new ErrorResponse(e.getMessage())));
        });
    }

    private void find(Context ctx) {
        String id = ctx.pathParam("id");
        Room room = findRoom.findRoom(id);
        String json = new Gson().toJson(room);
        ctx.contentType("application/json");
        ctx.result(json);
    }

    private void list(Context ctx) {
        List<Room> rooms = listRooms.findAll();
        String json = new Gson().toJson(rooms);
        ctx.contentType("application/json");
        ctx.result(json);

    }
}
