package com.smartcampus;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NotFoundExceptionMapper implements ExceptionMapper<NotFoundException> {

    @Override
    public Response toResponse(NotFoundException ex) {

        SuccessResponse error = new SuccessResponse(
                ex.getMessage(),
                404
        );

        return Response.status(404)
                .entity(error)
                .build();
    }
}