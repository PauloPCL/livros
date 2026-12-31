package org.minsait.controller;

import org.minsait.service.LivroConflictException;
import org.minsait.service.LivroNotFoundException;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

public final class LivroExceptionMappers {

    private LivroExceptionMappers() {
    }

    @Provider
    public static class LivroNotFoundMapper implements ExceptionMapper<LivroNotFoundException> {
        @Override
        public Response toResponse(LivroNotFoundException exception) {
            return Response.status(Response.Status.NOT_FOUND)
                    .type(MediaType.TEXT_PLAIN)
                    .entity(exception.getMessage())
                    .build();
        }
    }

    @Provider
    public static class LivroConflictMapper implements ExceptionMapper<LivroConflictException> {
        @Override
        public Response toResponse(LivroConflictException exception) {
            return Response.status(Response.Status.CONFLICT)
                    .type(MediaType.TEXT_PLAIN)
                    .entity(exception.getMessage())
                    .build();
        }
    }
}
