package com.masterforge.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void mapsResponseStatusExceptionToItsStatusAndReason() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/skills/9");

        var response = handler.handleResponseStatus(
                new ResponseStatusException(HttpStatus.CONFLICT, "A skill already uses this roadmap position."),
                request);

        assertEquals(409, response.getStatusCode().value());
        assertEquals("A skill already uses this roadmap position.", response.getBody().message());
        assertEquals("/api/skills/9", response.getBody().path());
    }

    @Test
    void hidesDatabaseDetailsBehindAConflict() {
        MockHttpServletRequest request = new MockHttpServletRequest("DELETE", "/api/skills/9");

        var response = handler.handleDataIntegrity(
                new DataIntegrityViolationException("violates fk_user_skills"), request);

        assertEquals(409, response.getStatusCode().value());
        assertFalse(response.getBody().message().contains("fk_user_skills"));
    }

    @Test
    void hidesUnexpectedExceptionDetails() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/skills/9");

        var response = handler.handleUnexpected(new IllegalStateException("secret internal state"), request);

        assertEquals(500, response.getStatusCode().value());
        assertFalse(response.getBody().message().contains("secret internal state"));
    }
}
