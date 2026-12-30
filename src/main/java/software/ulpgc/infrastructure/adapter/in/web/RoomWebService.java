package software.ulpgc.infrastructure.adapter.in.web;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.*;
import software.ulpgc.application.exception.InvalidRoomNameException;
import software.ulpgc.application.exception.RoomNotFoundException;
import software.ulpgc.application.port.in.CreateRoom;
import software.ulpgc.application.port.in.FindRoom;
import software.ulpgc.application.port.in.ListRooms;

import io.javalin.http.*;
import software.ulpgc.domain.Room;

import java.util.List;

public class RoomWebService {

    private static final String JSON = "application/json";
    private static final String INVALID_BODY = "The body must be a JSON object with the room name";

    private final ListRooms lister;
    private final FindRoom finder;
    private final CreateRoom creator;

    public RoomWebService(ListRooms rooms, FindRoom findRoom, CreateRoom createRoom) {
        this.lister = rooms;
        this.finder = findRoom;
        this.creator = createRoom;
    }

    public void start(int port){
        Javalin.create(this::init).start(port);
    }

    private void init(JavalinConfig config){
        config.routes.get("/rooms", this::list);
        config.routes.get("/rooms/{id}", this::find);
        config.routes.post("/rooms", this::create);

        config.routes.exception(InvalidRoomNameException.class, (e, ctx) -> sendError(ctx, HttpStatus.BAD_REQUEST, e));
        config.routes.exception(InvalidJsonException.class, (e, ctx) -> sendError(ctx, HttpStatus.BAD_REQUEST, e));
        config.routes.exception(RoomNotFoundException.class, (e, ctx) -> sendError(ctx, HttpStatus.NOT_FOUND, e));
    }

    private void list(Context ctx) {
        List<Room> allRooms = lister.findAll();
        send(ctx, HttpStatus.OK, allRooms);
    }

    private void find(Context ctx){
        Room room = finder.findRoom(ctx.pathParam("id"));
        send(ctx, HttpStatus.OK, room);
    }

    private void create(Context ctx) {
        CreateRoomRequest request = readRequest(ctx.body());
        Room room = creator.createRoom(request.name());
        send(ctx, HttpStatus.CREATED, room);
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

    private void sendError(Context ctx, HttpStatus status, Exception e) {
        send(ctx, status, new ErrorResponse(e.getMessage()));
    }

    private void send(Context ctx, HttpStatus status, Object value) {
        String result = new Gson().toJson(value);
        ctx.status(status);
        ctx.contentType(JSON);
        ctx.result(result);
    }
}
