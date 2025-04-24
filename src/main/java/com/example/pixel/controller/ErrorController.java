package com.example.pixel.controller;

import com.example.pixel.dto.response.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ErrorController {

    @GetMapping("/access-denied")
    public ResponseEntity<ErrorResponse> accessDenied() {
        ErrorResponse errorResponse = new ErrorResponse("Access Denied");
        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
    }
}
