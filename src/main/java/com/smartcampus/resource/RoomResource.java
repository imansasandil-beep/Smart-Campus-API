package com.smartcampus.resource;

import com.smartcampus.data.DataStore;
import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.model.Room;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

// handles all room-related endpoints under /api/v1/rooms
@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
public class RoomResource {

    private final DataStore dataStore = DataStore.getInstance();

    // GET /api/v1/rooms - returns a list of all rooms
    @GET
    public Response getAllRooms() {
        List<Room> rooms = new ArrayList<>(dataStore.getRooms().values());
        return Response.ok(rooms).build();
    }

    // POST /api/v1/rooms - creates a new room and returns 201 with a location header
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createRoom(Room room) {
        // make sure the room has a name
        if (room.getName() == null || room.getName().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                           .entity(errorBody("INVALID_INPUT", "'name' is required and must not be blank.", 400))
                           .build();
        }
        if (room.getCapacity() <= 0) {
            return Response.status(Response.Status.BAD_REQUEST)
                           .entity(errorBody("INVALID_INPUT", "'capacity' must be a positive integer.", 400))
                           .build();
        }
        // if no ID was provided, generate one automatically
        if (room.getId() == null || room.getId().isBlank()) {
            room.setId("ROOM-" + System.currentTimeMillis());
        }
        // don't allow two rooms with the same ID
        if (dataStore.getRooms().containsKey(room.getId())) {
            return Response.status(Response.Status.CONFLICT)
                           .entity(errorBody("DUPLICATE_ID", "A room with ID '" + room.getId() + "' already exists.", 409))
                           .build();
        }
        dataStore.getRooms().put(room.getId(), room);
        return Response.created(URI.create("/api/v1/rooms/" + room.getId()))
                       .entity(room)
                       .build();
    }

    // GET /api/v1/rooms/{roomId} - fetch a single room by its ID
    @GET
    @Path("/{roomId}")
    public Response getRoomById(@PathParam("roomId") String roomId) {
        Room room = dataStore.getRooms().get(roomId);
        if (room == null) {
            throw new NotFoundException("Room with ID '" + roomId + "' was not found.");
        }
        return Response.ok(room).build();
    }

    // DELETE /api/v1/rooms/{roomId} - removes a room
    // but only if it has no sensors assigned (otherwise 409 conflict)
    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = dataStore.getRooms().get(roomId);
        if (room == null) {
            throw new NotFoundException("Room with ID '" + roomId + "' was not found.");
        }
        // check if there are sensors still linked to this room
        if (room.getSensorIds() != null && !room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException(
                "Room '" + roomId + "' cannot be deleted because it has "
                + room.getSensorIds().size() + " active sensor(s) assigned to it."
            );
        }
        dataStore.getRooms().remove(roomId);
        return Response.noContent().build();
    }

    // ── Helper ────────────────────────────────────────────────────

    private java.util.Map<String, Object> errorBody(String error, String message, int status) {
        java.util.Map<String, Object> body = new java.util.LinkedHashMap<>();
        body.put("error", error);
        body.put("message", message);
        body.put("status", status);
        return body;
    }
}
