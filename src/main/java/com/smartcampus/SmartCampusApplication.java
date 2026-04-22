package com.smartcampus;

import com.smartcampus.exception.mapper.GenericExceptionMapper;
import com.smartcampus.exception.mapper.LinkedResourceNotFoundExceptionMapper;
import com.smartcampus.exception.mapper.RoomNotEmptyExceptionMapper;
import com.smartcampus.exception.mapper.SensorUnavailableExceptionMapper;
import com.smartcampus.filter.LoggingFilter;
import com.smartcampus.resource.DiscoveryResource;
import com.smartcampus.resource.RoomResource;
import com.smartcampus.resource.SensorResource;

import jakarta.ws.rs.ApplicationPath;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

// JAX-RS app config - sets the base path to /api/v1 and registers everything
@ApplicationPath("/api/v1")
public class SmartCampusApplication extends ResourceConfig {

    public SmartCampusApplication() {
        // resource classes (the actual endpoints)
        register(DiscoveryResource.class);
        register(RoomResource.class);
        register(SensorResource.class);

        // exception mappers (custom error handling)
        register(RoomNotEmptyExceptionMapper.class);
        register(LinkedResourceNotFoundExceptionMapper.class);
        register(SensorUnavailableExceptionMapper.class);
        register(GenericExceptionMapper.class);

        // logging filter for request/response observability
        register(LoggingFilter.class);

        // jackson for JSON serialization
        register(JacksonFeature.class);
    }
}
