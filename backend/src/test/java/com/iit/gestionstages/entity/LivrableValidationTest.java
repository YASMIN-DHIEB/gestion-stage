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

class LivrableValidationTest {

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
    void pendingLivrableWithoutLinkOrDates_isValid() {
        Livrable livrable = newLivrable();

        assertTrue(validator.validate(livrable).isEmpty());
    }

    @Test
    void livrableWithBlankTitle_hasViolationOnTitre() {
        for (String titre : new String[]{"", "   "}) {
            Livrable livrable = newLivrable();
            livrable.setTitre(titre);

            assertViolationOn("titre", livrable);
        }
    }

    @Test
    void livrableWithoutStatus_hasViolationOnStatut() {
        Livrable livrable = newLivrable();
        livrable.setStatut(null);

        assertViolationOn("statut", livrable);
    }

    @Test
    void livrableWithoutStage_hasViolationOnStage() {
        Livrable livrable = newLivrable();
        livrable.setStage(null);

        assertViolationOn("stage", livrable);
    }

    @Test
    void depositedLivrableMayHaveNoLinkAndMayBeLate() {
        Livrable livrable = newLivrable();
        livrable.setStatut(StatutLivrable.DEPOSE);
        livrable.setDateLimite(LocalDate.of(2026, 12, 1));
        livrable.setDateDepot(LocalDate.of(2026, 12, 2));

        assertTrue(validator.validate(livrable).isEmpty());
    }

    private Livrable newLivrable() {
        Livrable livrable = new Livrable();
        livrable.setTitre("Rapport de stage");
        livrable.setStatut(StatutLivrable.EN_ATTENTE);
        livrable.setStage(new Stage());
        return livrable;
    }

    private void assertViolationOn(String propertyName, Livrable livrable) {
        Set<ConstraintViolation<Livrable>> violations = validator.validate(livrable);

        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals(propertyName)));
    }
}
