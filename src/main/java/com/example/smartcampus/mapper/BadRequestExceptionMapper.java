package com.example.smartcampus.mapper;

import com.example.smartcampus.model.ErrorResponse;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class BadRequestExceptionMapper implements ExceptionMapper<BadRequestException> {

    @Override
    public Response toResponse(BadRequestException exception) {
        String message = exception.getMessage();

        if (message == null || message.trim().isEmpty()) {
            message = "Invalid request data.";
        }

        ErrorResponse error = new ErrorResponse(
                400,
                "Bad Request",
                message
        );

        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}