package com.example.pixel.controller;

import com.example.pixel.dto.response.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ErrorControllerTest {

    private final ErrorController controller = new ErrorController();

    @Test
    void accessDeniedReturnsForbidden() {
        ResponseEntity<ErrorResponse> response = controller.accessDenied();

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("Access Denied", response.getBody().getMessage());
    }
}
