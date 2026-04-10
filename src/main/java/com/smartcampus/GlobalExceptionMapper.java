package com.smartcampus;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable ex) {

        SuccessResponse error = new SuccessResponse(
                "Internal Server Error",
                500
        );

        return Response.status(500)
                .entity(error)
                .build();
    }
}
