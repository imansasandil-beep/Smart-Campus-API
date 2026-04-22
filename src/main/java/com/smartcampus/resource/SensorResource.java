package com.smartcampus.resource;

import com.smartcampus.data.DataStore;
import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

// handles all sensor endpoints under /api/v1/sensors
// also has a sub-resource locator that delegates /readings to SensorReadingResource
@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
public class SensorResource {

    private final DataStore dataStore = DataStore.getInstance();

    // GET /api/v1/sensors - returns all sensors, optionally filtered by type
    @GET
    public Response getAllSensors(@QueryParam("type") String type) {
        List<Sensor> sensors = new ArrayList<>(dataStore.getSensors().values());
        if (type != null && !type.isBlank()) {
            sensors = sensors.stream()
                    .filter(s -> s.getType().equalsIgnoreCase(type))
                    .collect(Collectors.toList());
        }
        return Response.ok(sensors).build();
    }

    // POST /api/v1/sensors - registers a new sensor
    // checks that the roomId actually exists first, returns 422 if not
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createSensor(Sensor sensor) {
        // basic input validation
        if (sensor.getType() == null || sensor.getType().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                           .entity(errorBody("INVALID_INPUT", "'type' is required and must not be blank.", 400))
                           .build();
        }
        if (sensor.getRoomId() == null || sensor.getRoomId().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                           .entity(errorBody("INVALID_INPUT", "'roomId' is required and must not be blank.", 400))
                           .build();
        }
        // check if the status value is valid (if provided)
        if (sensor.getStatus() != null && !sensor.getStatus().isBlank()) {
            String s = sensor.getStatus().toUpperCase();
            if (!s.equals("ACTIVE") && !s.equals("MAINTENANCE") && !s.equals("OFFLINE")) {
                return Response.status(Response.Status.BAD_REQUEST)
                               .entity(errorBody("INVALID_INPUT",
                                       "'status' must be one of: ACTIVE, MAINTENANCE, OFFLINE.", 400))
                               .build();
            }
            sensor.setStatus(s); // normalise to uppercase
        }

        // make sure the room they're linking this sensor to actually exists
        Room room = dataStore.getRooms().get(sensor.getRoomId());
        if (room == null) {
            throw new LinkedResourceNotFoundException(
                "The room with ID '" + sensor.getRoomId()
                + "' does not exist. Cannot register a sensor to a non-existent room."
            );
        }

        // auto-generate an ID if none was given
        if (sensor.getId() == null || sensor.getId().isBlank()) {
            sensor.setId("SENSOR-" + System.currentTimeMillis());
        }
        // don't allow duplicate sensor IDs
        if (dataStore.getSensors().containsKey(sensor.getId())) {
            return Response.status(Response.Status.CONFLICT)
                           .entity(errorBody("DUPLICATE_ID", "A sensor with ID '" + sensor.getId() + "' already exists.", 409))
                           .build();
        }
        // default to ACTIVE if no status was specified
        if (sensor.getStatus() == null || sensor.getStatus().isBlank()) {
            sensor.setStatus("ACTIVE");
        }

        // save the sensor and link it to its room
        dataStore.getSensors().put(sensor.getId(), sensor);
        room.getSensorIds().add(sensor.getId());

        // create an empty readings list for this new sensor
        dataStore.getSensorReadings().putIfAbsent(sensor.getId(), Collections.synchronizedList(new ArrayList<>()));

        return Response.created(URI.create("/api/v1/sensors/" + sensor.getId()))
                       .entity(sensor)
                       .build();
    }

    // GET /api/v1/sensors/{sensorId} - fetch a single sensor by ID
    @GET
    @Path("/{sensorId}")
    public Response getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = dataStore.getSensors().get(sensorId);
        if (sensor == null) {
            throw new NotFoundException("Sensor with ID '" + sensorId + "' was not found.");
        }
        return Response.ok(sensor).build();
    }

    // sub-resource locator - hands off /readings requests to SensorReadingResource
    // this method has no HTTP annotation because it's a locator, not a handler
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingsSubResource(@PathParam("sensorId") String sensorId) {
        // make sure the sensor exists before passing it along
        Sensor sensor = dataStore.getSensors().get(sensorId);
        if (sensor == null) {
            throw new NotFoundException("Sensor with ID '" + sensorId + "' was not found.");
        }
        return new SensorReadingResource(sensorId);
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
