package com.iit.gestionstages.security;

import com.iit.gestionstages.service.EnseignantService;
import com.iit.gestionstages.service.EtudiantService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Who is signed in, and what may they reach? */
@Component
public class Access {
    public record Me(String role, Long id, String nom) {
    }

    private final EtudiantService etudiants;
    private final EnseignantService enseignants;
    private final boolean enabled;

    public Access(EtudiantService etudiants, EnseignantService enseignants,
                  @Value("${app.security.enabled:true}") boolean enabled) {
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.enabled = enabled;
    }

    public Me me() {
        if (!enabled) return new Me("ADMIN", null, "Test");
        var auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        String role = auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
        if (role.equals("TEACHER")) {
            var t = enseignants.findAll().stream().filter(x -> x.getEmail().equalsIgnoreCase(email)).findFirst()
                    .orElseThrow(() -> new AccessDeniedException("Compte inconnu"));
            return new Me(role, t.getId(), t.getPrenom() + " " + t.getNom());
        }
        if (role.equals("STUDENT")) {
            var s = etudiants.findAll().stream().filter(x -> x.getEmail().equalsIgnoreCase(email)).findFirst()
                    .orElseThrow(() -> new AccessDeniedException("Compte inconnu"));
            return new Me(role, s.getId(), s.getPrenom() + " " + s.getNom());
        }
        return new Me(role, null, "Administrateur");
    }

    public void checkStage(Long etudiantId, Long enseignantId) {
        Me me = me();
        boolean ok = me.role().equals("ADMIN")
                || me.role().equals("STUDENT") && me.id().equals(etudiantId)
                || me.role().equals("TEACHER") && me.id().equals(enseignantId);
        if (!ok) throw new AccessDeniedException("Ce stage ne vous concerne pas");
    }
}
