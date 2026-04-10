package com.smartcampus;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.*;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReadingResource {

    private String sensorId;

    // In-memory readings storage
    private static Map<String, List<SensorReading>> readingsMap = new HashMap<>();

    public ReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    // GET readings
    @GET
    public List<SensorReading> getReadings() {

        // 1. Check sensor exists FIRST
        Sensor sensor = SensorResource.sensors.get(sensorId);

        if (sensor == null) {
            throw new jakarta.ws.rs.NotFoundException("Sensor not found");
        }

        // 2. Return readings
        return readingsMap.getOrDefault(sensorId, new ArrayList<>());
    }

    // POST reading
    @POST
    public SuccessResponse addReading(SensorReading reading) {

        // 1. Check sensor exists FIRST
        Sensor sensor = SensorResource.sensors.get(sensorId);

        if (sensor == null) {
            throw new jakarta.ws.rs.NotFoundException("Sensor not found");
        }

        // 2. THEN check maintenance or inactive
        String status = sensor.getStatus();

        if ("MAINTENANCE".equalsIgnoreCase(status)) {
            throw new SensorUnavailableException("Sensor is under maintenance");
        }

        if ("INACTIVE".equalsIgnoreCase(status)) {
            throw new SensorUnavailableException("Sensor is inactive");
        }

        // 3. Store reading
        readingsMap.putIfAbsent(sensorId, new ArrayList<>());
        readingsMap.get(sensorId).add(reading);

        // 4. Update current value
        sensor.setCurrentValue(reading.getValue());

        return new SuccessResponse("Reading added successfully", 201);
    }
}