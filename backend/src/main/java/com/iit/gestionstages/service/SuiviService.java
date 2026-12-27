package com.iit.gestionstages.service;

import com.iit.gestionstages.dto.SuiviRequest;
import com.iit.gestionstages.entity.*;
import com.iit.gestionstages.security.Access;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Gathers meetings, observations, steps and deliverables into one journal. */
@Service
@Transactional
public class SuiviService {
    // Each table has its own ids, so a journal id is: table id * 10 + table code
    private static final int REUNION = 1, OBSERVATION = 2, ETAPE = 3, LIVRABLE = 4;

    private final ReunionService reunions;
    private final ObservationService observations;
    private final EtapeSuiviService etapes;
    private final LivrableService livrables;
    private final StageService stageService;

    public SuiviService(ReunionService reunions, ObservationService observations, EtapeSuiviService etapes,
                        LivrableService livrables, StageService stageService) {
        this.reunions = reunions;
        this.observations = observations;
        this.etapes = etapes;
        this.livrables = livrables;
        this.stageService = stageService;
    }

    public List<Suivi> findByStage(Long stageId) {
        List<Suivi> journal = new ArrayList<>();
        reunions.findByStageId(stageId).forEach(r -> journal.add(of(r)));
        observations.findByStageId(stageId).forEach(o -> journal.add(of(o)));
        etapes.findByStageId(stageId).forEach(e -> journal.add(of(e)));
        livrables.findByStageId(stageId).forEach(l -> journal.add(of(l)));
        journal.sort(Comparator.comparing(Suivi::getDate, Comparator.nullsLast(Comparator.reverseOrder())));
        return journal;
    }

    public Suivi create(Long stageId, SuiviRequest request, Access.Me creator) {
        TypeSuivi type = request.type();
        boolean studentType = type == TypeSuivi.AVANCEMENT || type == TypeSuivi.LIVRABLE;
        if (!creator.role().equals("ADMIN") && studentType != creator.role().equals("STUDENT")) {
            throw new AccessDeniedException("Action non autorisée pour votre rôle");
        }
        Stage stage = stageService.findById(stageId)
                .orElseThrow(() -> new EntityNotFoundException("Stage introuvable : " + stageId));
        verifierEntree(stage, request);
        return switch (type) {
            case REUNION -> {
                Reunion r = new Reunion();
                r.setStage(stage);
                r.setSujet(request.titre());
                r.setCompteRendu(request.contenu());
                r.setDateHeure(request.date().atStartOfDay());
                yield of(reunions.save(r));
            }
            case OBSERVATION, RECOMMANDATION -> {
                boolean empty = request.contenu() == null || request.contenu().isBlank();
                String text = empty ? request.titre() : request.titre() + "\n" + request.contenu();
                if (text.length() > 255) throw new IllegalArgumentException("Texte trop long (255 caractères)");
                Observation o = new Observation();
                o.setStage(stage);
                o.setContenu(text);
                o.setDateObservation(request.date());
                o.setType(type == TypeSuivi.OBSERVATION ? TypeObservation.REMARQUE : TypeObservation.RECOMMANDATION);
                yield of(observations.save(o));
            }
            case ETAPE, AVANCEMENT -> {
                EtapeSuivi e = new EtapeSuivi();
                e.setStage(stage);
                e.setTitre(request.titre());
                e.setDescription(request.contenu());
                e.setDateDebut(request.date());
                // Progress declared by the student waits for the teacher's validation
                e.setStatut(type == TypeSuivi.AVANCEMENT ? StatutEtape.EN_COURS : StatutEtape.A_FAIRE);
                yield of(etapes.save(e));
            }
            case LIVRABLE -> {
                Livrable l = new Livrable();
                l.setStage(stage);
                l.setTitre(request.titre());
                l.setDescription(request.contenu());
                l.setLien(request.lien());
                l.setDateDepot(request.date());
                l.setStatut(StatutLivrable.DEPOSE);
                yield of(livrables.save(l));
            }
        };
    }

    private void verifierEntree(Stage stage, SuiviRequest request) {
        TypeSuivi type = request.type();
        LocalDate date = request.date();
        LocalDate jour = LocalDate.now();
        boolean avis = type == TypeSuivi.OBSERVATION || type == TypeSuivi.RECOMMANDATION;
        boolean travail = type == TypeSuivi.AVANCEMENT || type == TypeSuivi.LIVRABLE;
        if (stage.getStatut() == StatutStage.ANNULE) refuser("Ce stage est annulé.");
        if (stage.getStatut() == StatutStage.TERMINE && !avis) {
            refuser("Ce stage est terminé : seules les observations restent possibles.");
        }
        if (date.isBefore(stage.getDateDebut()) || !avis && date.isAfter(stage.getDateFin())) {
            refuser("La date doit être comprise dans la période du stage.");
        }
        if ((travail || avis) && date.isAfter(jour)) refuser("La date ne peut pas être dans le futur.");
        if (type == TypeSuivi.LIVRABLE && (request.lien() == null || request.lien().isBlank())) {
            refuser("Un livrable doit avoir un lien.");
        }
    }

    private void refuser(String message) {
        throw new RegleMetierException(message);
    }

    public Long stageOf(Long id) {
        long key = id / 10;
        Stage stage = switch ((int) (id % 10)) {
            case REUNION -> reunions.findById(key).map(Reunion::getStage).orElse(null);
            case OBSERVATION -> observations.findById(key).map(Observation::getStage).orElse(null);
            case ETAPE -> etapes.findById(key).map(EtapeSuivi::getStage).orElse(null);
            case LIVRABLE -> livrables.findById(key).map(Livrable::getStage).orElse(null);
            default -> null;
        };
        if (stage == null) throw new EntityNotFoundException("Élément introuvable : " + id);
        return stage.getId();
    }

    public void delete(Long id) {
        long key = id / 10;
        switch ((int) (id % 10)) {
            case REUNION -> reunions.deleteById(key);
            case OBSERVATION -> observations.deleteById(key);
            case ETAPE -> etapes.deleteById(key);
            case LIVRABLE -> livrables.deleteById(key);
            default -> throw new EntityNotFoundException("Élément introuvable : " + id);
        }
    }

    public Suivi valider(Long id) {
        if (id % 10 != ETAPE) throw new IllegalArgumentException("Seule une étape peut être validée");
        EtapeSuivi e = etapes.findById(id / 10)
                .orElseThrow(() -> new EntityNotFoundException("Élément introuvable : " + id));
        if (e.getStage().getStatut() == StatutStage.ANNULE) refuser("Ce stage est annulé.");
        if (e.getStatut() == StatutEtape.VALIDEE) refuser("Cette étape est déjà validée.");
        e.setStatut(StatutEtape.VALIDEE);
        return of(etapes.save(e));
    }

    private Suivi of(Reunion r) {
        LocalDate date = r.getDateHeure().toLocalDate();
        return new Suivi(r.getId() * 10 + REUNION, TypeSuivi.REUNION, r.getSujet(), r.getCompteRendu(), null, date, false);
    }

    private Suivi of(Observation o) {
        String[] text = o.getContenu().split("\n", 2);
        TypeSuivi type = o.getType() == TypeObservation.REMARQUE ? TypeSuivi.OBSERVATION : TypeSuivi.RECOMMANDATION;
        return new Suivi(o.getId() * 10 + OBSERVATION, type, text[0], text.length > 1 ? text[1] : null, null,
                o.getDateObservation(), false);
    }

    private Suivi of(EtapeSuivi e) {
        return new Suivi(e.getId() * 10 + ETAPE, TypeSuivi.ETAPE, e.getTitre(), e.getDescription(), null,
                e.getDateDebut(), e.getStatut() == StatutEtape.VALIDEE);
    }

    private Suivi of(Livrable l) {
        return new Suivi(l.getId() * 10 + LIVRABLE, TypeSuivi.LIVRABLE, l.getTitre(), l.getDescription(), l.getLien(),
                l.getDateDepot(), l.getStatut() == StatutLivrable.VALIDE);
    }
}
