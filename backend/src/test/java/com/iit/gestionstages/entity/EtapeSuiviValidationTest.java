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

class EtapeSuiviValidationTest {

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
    void validEtapeSuivi_hasNoViolations() {
        EtapeSuivi etapeSuivi = newEtapeSuivi();

        assertTrue(validator.validate(etapeSuivi).isEmpty());
    }

    @Test
    void etapeWithBlankTitle_hasViolationOnTitre() {
        for (String titre : new String[]{"", "   "}) {
            EtapeSuivi etapeSuivi = newEtapeSuivi();
            etapeSuivi.setTitre(titre);

            assertViolationOn("titre", etapeSuivi);
        }
    }

    @Test
    void etapeWithoutStartDate_hasViolationOnDateDebut() {
        EtapeSuivi etapeSuivi = newEtapeSuivi();
        etapeSuivi.setDateDebut(null);

        assertViolationOn("dateDebut", etapeSuivi);
    }

    @Test
    void etapeWithoutStatus_hasViolationOnStatut() {
        EtapeSuivi etapeSuivi = newEtapeSuivi();
        etapeSuivi.setStatut(null);

        assertViolationOn("statut", etapeSuivi);
    }

    @Test
    void etapeWithoutStage_hasViolationOnStage() {
        EtapeSuivi etapeSuivi = newEtapeSuivi();
        etapeSuivi.setStage(null);

        assertViolationOn("stage", etapeSuivi);
    }

    @Test
    void endDateBeforeStartDate_hasDateRangeViolation() {
        EtapeSuivi etapeSuivi = newEtapeSuivi();
        etapeSuivi.setDateFin(etapeSuivi.getDateDebut().minusDays(1));

        assertViolationOn("dateFinAfterOrEqualDateDebut", etapeSuivi);
    }

    @Test
    void endDateEqualToStartDate_isValid() {
        EtapeSuivi etapeSuivi = newEtapeSuivi();
        etapeSuivi.setDateFin(etapeSuivi.getDateDebut());

        assertTrue(validator.validate(etapeSuivi).isEmpty());
    }

    @Test
    void validatedEtapeCanHaveCommentAndDoesNotRequireOne() {
        EtapeSuivi etapeSuivi = newEtapeSuivi();
        etapeSuivi.setStatut(StatutEtape.VALIDEE);
        etapeSuivi.setCommentaireValidation("Validée avec succès.");

        assertTrue(validator.validate(etapeSuivi).isEmpty());

        etapeSuivi.setCommentaireValidation(null);

        assertTrue(validator.validate(etapeSuivi).isEmpty());
    }

    private EtapeSuivi newEtapeSuivi() {
        EtapeSuivi etapeSuivi = new EtapeSuivi();
        etapeSuivi.setTitre("Préparation du rapport");
        etapeSuivi.setDateDebut(LocalDate.of(2026, 12, 27));
        etapeSuivi.setStatut(StatutEtape.A_FAIRE);
        etapeSuivi.setStage(new Stage());
        return etapeSuivi;
    }

    private void assertViolationOn(String propertyName, EtapeSuivi etapeSuivi) {
        Set<ConstraintViolation<EtapeSuivi>> violations = validator.validate(etapeSuivi);

        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals(propertyName)));
    }
}
