package com.iit.gestionstages.service;

import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.entity.StatutStage;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReglesStageTest {
    private final LocalDate jour = LocalDate.of(2030, 6, 1);

    private Stage stage(StatutStage statut, int moisDebut, int moisFin) {
        Stage s = new Stage();
        s.setStatut(statut);
        s.setDateDebut(LocalDate.of(2030, moisDebut, 1));
        s.setDateFin(LocalDate.of(2030, moisFin, 28));
        return s;
    }

    @Test
    void acceptsACurrentInternship() {
        assertDoesNotThrow(() -> ReglesStage.verifier(null, null, stage(StatutStage.EN_COURS, 5, 8), List.of(), jour));
    }

    @Test
    void refusesInProgressWhenDatesArePast() {
        assertThrows(RegleMetierException.class,
                () -> ReglesStage.verifier(null, null, stage(StatutStage.EN_COURS, 1, 3), List.of(), jour));
    }

    @Test
    void refusesOverlapForTheSameStudent() {
        assertThrows(RegleMetierException.class, () -> ReglesStage.verifier(null, null,
                stage(StatutStage.EN_ATTENTE, 7, 9), List.of(stage(StatutStage.EN_COURS, 5, 8)), jour));
    }
}
