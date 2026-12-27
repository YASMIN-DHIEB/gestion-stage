package com.iit.gestionstages.controller.rest;

import com.iit.gestionstages.service.RegleMetierException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice(basePackages = "com.iit.gestionstages.controller.rest")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RegleMetierHandler {

    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<ApiError> regle(RegleMetierException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError(409, ex.getMessage(), Map.of()));
    }
}
