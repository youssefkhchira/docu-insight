package dev.youssef.docuinsight.api;

import org.springframework.http.*;

import org.springframework.web.bind.annotation.*;

import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(RestClientResponseException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    Map<String, String> googleError(RestClientResponseException ex) {
        return Map.of("message", "Google API request failed ("+ex.getStatusCode()+"). Check API key, API activation and quota.");
    }
    @ExceptionHandler(IllegalStateException.class) @ResponseStatus(HttpStatus.BAD_GATEWAY)
    Map<String, String> integrationError(IllegalStateException ex) {
        return Map.of("message", ex.getMessage()==null?"External service error":ex.getMessage());
    }
}
