package com.iit.gestionstages.dto;
import com.iit.gestionstages.entity.StatutStage;
import java.util.Map;
public record StatistiquesResponse(long total, long sansEnseignant, Map<StatutStage, Long> parStatut) {
}
