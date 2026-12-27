package com.iit.gestionstages.entity;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ObservationValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void validObservation_hasNoViolations() {
        Observation observation = newObservation();

        assertTrue(validator.validate(observation).isEmpty());
    }

    @Test
    void observationWithoutDate_hasViolationOnDateObservation() {
        Observation observation = newObservation();
        observation.setDateObservation(null);

        assertViolationOn("dateObservation", observation);
    }

    @Test
    void observationWithBlankContent_hasViolationOnContenu() {
        for (String contenu : new String[]{"", "   "}) {
            Observation observation = newObservation();
            observation.setContenu(contenu);

            assertViolationOn("contenu", observation);
        }
    }

    @Test
    void observationWithoutType_hasViolationOnType() {
        Observation observation = newObservation();
        observation.setType(null);

        assertViolationOn("type", observation);
    }

    @Test
    void observationWithoutStage_hasViolationOnStage() {
        Observation observation = newObservation();
        observation.setStage(null);

        assertViolationOn("stage", observation);
    }

    private Observation newObservation() {
        Observation observation = new Observation();
        observation.setDateObservation(LocalDate.of(2026, 12, 27));
        observation.setContenu("Observation de suivi");
        observation.setType(TypeObservation.REMARQUE);
        observation.setStage(new Stage());
        return observation;
    }

    private void assertViolationOn(String propertyName, Observation observation) {
        Set<ConstraintViolation<Observation>> violations = validator.validate(observation);

        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals(propertyName)));
    }
}
