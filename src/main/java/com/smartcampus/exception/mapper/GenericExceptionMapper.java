package com.smartcampus.exception.mapper;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

// the catch-all safety net - catches any unhandled exception
// if it's a JAX-RS error (like 404), it preserves the status code
// for anything else, it returns a generic 500 and never leaks stack traces to the client
@Provider
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = Logger.getLogger(GenericExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable exception) {
        // if it's a known JAX-RS exception (like NotFoundException), keep its status code
        if (exception instanceof WebApplicationException wae) {
            int status = wae.getResponse().getStatus();
            // log it at INFO level since 4xx errors are expected behavior
            LOGGER.log(Level.INFO, "JAX-RS exception [{0}]: {1}",
                    new Object[]{status, exception.getMessage()});

            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", Response.Status.fromStatusCode(status) != null
                    ? Response.Status.fromStatusCode(status).getReasonPhrase().toUpperCase().replace(' ', '_')
                    : "HTTP_" + status);
            error.put("message", exception.getMessage());
            error.put("status", status);

            return Response.status(status)
                           .entity(error)
                           .type(MediaType.APPLICATION_JSON)
                           .build();
        }

        // for any unexpected crash, log the full stack trace server-side but hide it from the client
        LOGGER.log(Level.SEVERE, "Unexpected server error caught by GenericExceptionMapper", exception);

        Map<String, Object> error = new LinkedHashMap<>();
        error.put("error", "INTERNAL_SERVER_ERROR");
        error.put("message", "An unexpected internal error occurred. Please contact the system administrator.");
        error.put("status", 500);

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                       .entity(error)
                       .type(MediaType.APPLICATION_JSON)
                       .build();
    }
}
