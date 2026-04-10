package com.smartcampus;

import jakarta.ws.rs.container.*;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger logger = Logger.getLogger(LoggingFilter.class.getName());

    private static final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Request Log
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {

        String method = requestContext.getMethod();
        String uri = requestContext.getUriInfo().getPath();
        String time = LocalDateTime.now().format(formatter);

        logger.info("\n========================================\n" +
                "API REQUEST\n" +
                "Method : " + method + "\n" +
                "URI    : " + uri + "\n" +
                "Time   : " + time + "\n" +
                "========================================\n");
    }

    // Response Log
    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {

        int status = responseContext.getStatus();
        String time = LocalDateTime.now().format(formatter);

        logger.info("\n========================================\n" +
                "API RESPONSE\n" +
                "Status : " + status + "\n" +
                "Time   : " + time + "\n" +
                "========================================\n");
    }
}