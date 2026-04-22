package com.smartcampus.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.LinkedHashMap;
import java.util.Map;

// the root discovery endpoint - returns API info and links to resources
@Path("/")
public class DiscoveryResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getApiInfo() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("title", "Smart Campus API");
        info.put("version", "1.0");
        info.put("description", "RESTful API for managing campus rooms, sensors, and sensor readings");
        info.put("contact", "imansasandil@gmail.com");

        // hypermedia links so clients can discover where the resources are
        Map<String, String> links = new LinkedHashMap<>();
        links.put("rooms", "/api/v1/rooms");
        links.put("sensors", "/api/v1/sensors");
        info.put("links", links);

        return Response.ok(info).build();
    }
}
