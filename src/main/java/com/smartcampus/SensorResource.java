package com.smartcampus;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    public static Map<String, Sensor> sensors = new HashMap<>();

    // GET all sensors
    @GET
    public Object getAllSensors(
            @QueryParam("type") String type,
            @QueryParam("id") String id,
            @QueryParam("roomId") String roomId,
            @QueryParam("status") String status,
            @QueryParam("currentValue") Double currentValue,
            @QueryParam("minValue") Double minValue,
            @QueryParam("maxValue") Double maxValue
    ) {

        Map<String, Sensor> filtered = new HashMap<>();

        for (Sensor sensor : sensors.values()) {

            boolean match = true;

            if (type != null && !sensor.getType().equalsIgnoreCase(type)) match = false;
            if (id != null && !sensor.getId().equalsIgnoreCase(id)) match = false;
            if (roomId != null && !sensor.getRoomId().equalsIgnoreCase(roomId)) match = false;
            if (status != null && !sensor.getStatus().equalsIgnoreCase(status)) match = false;
            if (currentValue != null && sensor.getCurrentValue() != currentValue) match = false;
            if (minValue != null && sensor.getCurrentValue() < minValue) match = false;
            if (maxValue != null && sensor.getCurrentValue() > maxValue) match = false;

            if (match) {
                filtered.put(sensor.getId(), sensor);
            }
        }

        Collection<Sensor> result;

        // If no filters → return all sensors
        if (type == null && id == null && roomId == null && status == null &&
                currentValue == null && minValue == null && maxValue == null) {

            result = sensors.values();
        } else {
            result = filtered.values();
        }

        // ✅ SAME FORMAT AS ROOM
        Map<String, Object> response = new HashMap<>();
        response.put("data", result);
        response.put("count", result.size());
        response.put("status", 200);

        return response;
    }


    @DELETE
    @Path("/{id}")
    public SuccessResponse deleteSensor(@PathParam("id") String id) {

        Sensor sensor = sensors.get(id);

        // Sensor not found
        if (sensor == null) {
            throw new jakarta.ws.rs.NotFoundException("Sensor not found");
        }

        // Remove sensor from room
        Room room = RoomResource.rooms.get(sensor.getRoomId());

        if (room != null) {
            room.getSensorIds().remove(id);
        }

        // Remove sensor
        sensors.remove(id);

        return new SuccessResponse("Sensor deleted successfully", 200);
    }

    // POST create sensor
    @POST
    public Object createSensor(Sensor sensor) {

        // 1. Validate Sensor ID
        if (sensor.getId() == null || sensor.getId().isEmpty()) {
            throw new LinkedResourceNotFoundException("Sensor ID is required");
        }

        // 2. Validate Room ID
        if (sensor.getRoomId() == null || sensor.getRoomId().isEmpty()) {
            throw new LinkedResourceNotFoundException("Room ID is required for sensor");
        }

        // 3. Check room exists FIRST
        Room room = RoomResource.rooms.get(sensor.getRoomId());

        if (room == null) {
            throw new LinkedResourceNotFoundException("Room does not exist");
        }

        // 4. THEN check duplicate sensor
        if (sensors.containsKey(sensor.getId())) {
            throw new LinkedResourceNotFoundException("Sensor already exists");
        }

        // Store sensor
        sensors.put(sensor.getId(), sensor);

        // Link sensor to room
        room.getSensorIds().add(sensor.getId());

        return new SuccessResponse("Sensor created successfully", 201);
    }

    @Path("/{id}/readings")
    public ReadingResource getReadingResource(@PathParam("id") String id) {
        return new ReadingResource(id);
    }
}