package com.example.smartcampus.resource;

import com.example.smartcampus.datastore.DataStore;
import com.example.smartcampus.exception.ResourceNotFoundException;
import com.example.smartcampus.exception.SensorUnavailableException;
import com.example.smartcampus.model.Sensor;
import com.example.smartcampus.model.SensorReading;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final String sensorId;

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    @GET
    public List<SensorReading> getAllReadings() {
        List<SensorReading> readings = DataStore.sensorReadings.get(sensorId);
        if (readings == null) {
            return new ArrayList<>();
        }
        return readings;
    }

    @POST
    public Response addReading(SensorReading reading, @Context UriInfo uriInfo) {
        Sensor sensor = DataStore.sensors.get(sensorId);

        if (sensor == null) {
            throw new ResourceNotFoundException("Sensor with id '" + sensorId + "' was not found.");
        }

        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                    "Sensor '" + sensorId + "' is currently under maintenance and cannot accept new readings."
            );
        }

        validateReading(reading);

        List<SensorReading> readings = DataStore.sensorReadings.computeIfAbsent(sensorId, key -> new ArrayList<>());
        readings.add(reading);
        sensor.setCurrentValue(reading.getValue());

        URI uri = uriInfo.getAbsolutePathBuilder().path(reading.getId()).build();

        return Response.created(uri)
                .entity(reading)
                .build();
    }

    private void validateReading(SensorReading reading) {
        if (reading == null) {
            throw new BadRequestException("Sensor reading body is missing.");
        }
        if (reading.getId() == null || reading.getId().trim().isEmpty()) {
            throw new BadRequestException("Reading id is required.");
        }
        if (reading.getTimestamp() <= 0) {
            throw new BadRequestException("Reading timestamp must be a valid epoch value.");
        }
    }
}
