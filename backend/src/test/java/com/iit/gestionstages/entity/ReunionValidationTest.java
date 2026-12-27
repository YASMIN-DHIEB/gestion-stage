package com.iit.gestionstages.entity;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ReunionValidationTest {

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
    void validReunion_hasNoViolations() {
        Reunion reunion = newReunion();

        assertTrue(validator.validate(reunion).isEmpty());
    }

    @Test
    void reunionWithoutDate_hasViolationOnDateHeure() {
        Reunion reunion = newReunion();
        reunion.setDateHeure(null);

        assertViolationOn("dateHeure", reunion);
    }

    @Test
    void reunionWithBlankSubject_hasViolationOnSujet() {
        for (String sujet : new String[]{"", "   "}) {
            Reunion reunion = newReunion();
            reunion.setSujet(sujet);

            assertViolationOn("sujet", reunion);
        }
    }

    @Test
    void reunionWithoutStage_hasViolationOnStage() {
        Reunion reunion = newReunion();
        reunion.setStage(null);

        assertViolationOn("stage", reunion);
    }

    private Reunion newReunion() {
        Reunion reunion = new Reunion();
        reunion.setDateHeure(LocalDateTime.of(2026, 12, 27, 10, 0));
        reunion.setSujet("Réunion de suivi");
        reunion.setStage(new Stage());
        return reunion;
    }

    private void assertViolationOn(String propertyName, Reunion reunion) {
        Set<ConstraintViolation<Reunion>> violations = validator.validate(reunion);

        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals(propertyName)));
    }
}
