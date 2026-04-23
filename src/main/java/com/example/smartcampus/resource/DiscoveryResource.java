package com.example.smartcampus.resource;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.UriInfo;
import java.util.HashMap;
import java.util.Map;

@Path("/")
public class DiscoveryResource {

    @Context
    private UriInfo uriInfo;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, Object> getApiInfo() {
        Map<String, Object> response = new HashMap<>();

        String baseUri = uriInfo.getBaseUri().toString();

        response.put("name", "Smart Campus Sensor & Room Management API");
        response.put("version", "v1");
        response.put("adminContact", "student@westminster.ac.uk");

        Map<String, String> resources = new HashMap<>();
        resources.put("rooms", baseUri + "rooms");
        resources.put("sensors", baseUri + "sensors");

        response.put("resources", resources);

        return response;
    }
}