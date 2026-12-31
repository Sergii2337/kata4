package software.ulpgc.infrastructure.adapter.in.web;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.application.exception.InvalidRoomNameException;
import software.ulpgc.application.exception.RoomNotFoundException;
import software.ulpgc.application.port.in.CreateRoom;
import software.ulpgc.application.port.in.FindRoom;
import software.ulpgc.application.port.in.ListRooms;
import software.ulpgc.domain.Room;

import java.util.List;

public class RoomWebService {

    private static final int CREATED = 201;
    private static final int BAD_REQUEST = 400;
    private static final int NOT_FOUND = 404;
    private static final String INVALID_BODY = "The body must be a JSON object with the room name";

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
        config.routes.post("/rooms", this::create);

        config.routes.exception(InvalidJsonException.class, (e, ctx) -> sendError(ctx, BAD_REQUEST, e));
        config.routes.exception(InvalidRoomNameException.class, (e, ctx) -> sendError(ctx, BAD_REQUEST, e));
        config.routes.exception(RoomNotFoundException.class, (e, ctx) -> sendError(ctx, NOT_FOUND, e));
    }

    private void create(Context ctx) {
        CreateRoomRequest request = readRequest(ctx.body());
        Room room = createRoom.createRoom(request.name());
        String json = new Gson().toJson(room);
        ctx.status(CREATED);
        ctx.contentType("application/json");
        ctx.result(json);
    }

    private CreateRoomRequest readRequest(String body) {
        CreateRoomRequest request;
        try {
            request = new Gson().fromJson(body, CreateRoomRequest.class);
        } catch (JsonParseException e) {
            throw new InvalidJsonException(INVALID_BODY);
        }
        // Gson returns null when the body is empty
        if (request == null) {
            throw new InvalidJsonException(INVALID_BODY);
        }
        return request;
    }

    private void sendError(Context ctx, int status, Exception e) {
        String json = new Gson().toJson(new ErrorResponse(e.getMessage()));
        ctx.status(status);
        ctx.contentType("application/json");
        ctx.result(json);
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
