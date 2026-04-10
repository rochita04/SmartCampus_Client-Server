package com.smartcampus;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {

    // In-memory storage (VERY IMPORTANT)
    public static Map<String, Room> rooms = new HashMap<>();
    // GET all rooms
    @GET
    public Object getAllRooms() {

        Collection<Room> roomList = rooms.values();

        Map<String, Object> response = new HashMap<>();
        response.put("data", roomList);
        response.put("count", roomList.size());
        response.put("status", 200);

        return response;
    }

    // POST create room
    @POST
    public Object createRoom(Room room) {

        // Validation: Check null / empty ID
        if (room.getId() == null || room.getId().isEmpty()) {
            throw new LinkedResourceNotFoundException("Room ID is required");
        }

        // Prevent duplicate
        if (rooms.containsKey(room.getId())) {
            throw new LinkedResourceNotFoundException("Room already exists");
        }

        // Store room
        rooms.put(room.getId(), room);

        // Return success
        return new SuccessResponse("Room created successfully", 201);
    }

    // GET single room
    @GET
    @Path("/{id}")
    public Room getRoom(@PathParam("id") String id) {

        Room room = rooms.get(id);

        if (room == null) {
            throw new jakarta.ws.rs.NotFoundException("Room not found");
        }

        return room;
    }

    @DELETE
    @Path("/{id}")
    public SuccessResponse deleteRoom(@PathParam("id") String id) {

        Room room = rooms.get(id);

        // Not found → use standard exception
        if (room == null) {
            throw new jakarta.ws.rs.NotFoundException("Room not found");
        }

        // Business rule → custom exception
        if (!room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException("Room has active sensors");
        }

        rooms.remove(id);

        return new SuccessResponse("Room deleted successfully", 200);
    }
}