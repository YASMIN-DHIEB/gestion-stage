package com.iit.gestionstages.service;

import org.springframework.dao.DataIntegrityViolationException;

/** A request that is well formed but breaks a business rule (HTTP 409). */
public class RegleMetierException extends DataIntegrityViolationException {
    public RegleMetierException(String message) {
        super(message);
    }
}
