package com.smartcampus.filter;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;
import java.util.logging.Logger;

// logs every incoming request and outgoing response automatically
// implements both request and response filters so we don't have to put logging in every method
@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOGGER = Logger.getLogger(LoggingFilter.class.getName());

    // logs the HTTP method and URL for every request that comes in
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        LOGGER.info("→ Request  : " + requestContext.getMethod() + " "
                + requestContext.getUriInfo().getRequestUri());
    }

    // logs the status code for every response going out
    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {
        LOGGER.info("← Response : " + responseContext.getStatus() + " "
                + responseContext.getStatusInfo());
    }
}
