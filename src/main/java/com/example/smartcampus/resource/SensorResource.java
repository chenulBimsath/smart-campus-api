package com.example.smartcampus.resource;

import com.example.smartcampus.datastore.DataStore;
import com.example.smartcampus.exception.LinkedResourceNotFoundException;
import com.example.smartcampus.exception.ResourceNotFoundException;
import com.example.smartcampus.model.Room;
import com.example.smartcampus.model.Sensor;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    @GET
    public List<Sensor> getAllSensors(@QueryParam("type") String type,
                                      @QueryParam("status") String status) {
        List<Sensor> sensors = new ArrayList<>(DataStore.sensors.values());

        return sensors.stream()
                .filter(sensor -> {
                    boolean matches = true;

                    if (type != null && !type.trim().isEmpty()) {
                        matches = matches && sensor.getType() != null &&
                                sensor.getType().toLowerCase(Locale.ROOT)
                                        .equals(type.toLowerCase(Locale.ROOT));
                    }

                    if (status != null && !status.trim().isEmpty()) {
                        matches = matches && sensor.getStatus() != null &&
                                sensor.getStatus().toLowerCase(Locale.ROOT)
                                        .equals(status.toLowerCase(Locale.ROOT));
                    }

                    return matches;
                })
                .collect(Collectors.toList());
    }

    @POST
    public Response createSensor(Sensor sensor, @Context UriInfo uriInfo) {
        validateSensor(sensor);

        if (!DataStore.rooms.containsKey(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException(
                    "Cannot create sensor. Room with id '" + sensor.getRoomId() + "' does not exist."
            );
        }

        if (DataStore.sensors.containsKey(sensor.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of(
                            "status", 409,
                            "error", "Conflict",
                            "message", "Sensor with id '" + sensor.getId() + "' already exists."
                    ))
                    .build();
        }

        DataStore.sensors.put(sensor.getId(), sensor);
        DataStore.sensorReadings.putIfAbsent(sensor.getId(), new ArrayList<>());

        Room room = DataStore.rooms.get(sensor.getRoomId());
        room.getSensorIds().add(sensor.getId());

        URI uri = uriInfo.getAbsolutePathBuilder().path(sensor.getId()).build();

        return Response.created(uri)
                .entity(sensor)
                .build();
    }

    @GET
    @Path("/{sensorId}")
    public Sensor getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = DataStore.sensors.get(sensorId);
        if (sensor == null) {
            throw new ResourceNotFoundException("Sensor with id '" + sensorId + "' was not found.");
        }
        return sensor;
    }

    @Path("/{sensorId}/readings")
    public SensorReadingResource getSensorReadingResource(@PathParam("sensorId") String sensorId) {
        if (!DataStore.sensors.containsKey(sensorId)) {
            throw new ResourceNotFoundException("Sensor with id '" + sensorId + "' was not found.");
        }
        return new SensorReadingResource(sensorId);
    }

    private void validateSensor(Sensor sensor) {
        if (sensor == null) {
            throw new BadRequestException("Sensor request body is missing.");
        }
        if (sensor.getId() == null || sensor.getId().trim().isEmpty()) {
            throw new BadRequestException("Sensor id is required.");
        }
        if (sensor.getType() == null || sensor.getType().trim().isEmpty()) {
            throw new BadRequestException("Sensor type is required.");
        }
        if (sensor.getStatus() == null || sensor.getStatus().trim().isEmpty()) {
            throw new BadRequestException("Sensor status is required.");
        }
        if (sensor.getRoomId() == null || sensor.getRoomId().trim().isEmpty()) {
            throw new BadRequestException("Sensor roomId is required.");
        }
    }
}
