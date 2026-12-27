package com.iit.gestionstages.suivi;

import com.iit.gestionstages.entity.Stage;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.LocalDate;

/** One entry of an internship journal. */
@Entity
@Table(name = "suivis")
public class Suivi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Stage stage;
    @Enumerated(EnumType.STRING)
    private TypeSuivi type;
    private String titre;
    private String contenu;
    private String lien;
    private LocalDate date;
    private boolean valide;

    protected Suivi() {
    }

    public Suivi(Stage stage, SuiviRequest r) {
        this.stage = stage;
        this.type = r.type();
        this.titre = r.titre();
        this.contenu = r.contenu();
        this.lien = r.lien();
        this.date = r.date();
    }

    public void valider() {
        if (type != TypeSuivi.ETAPE) throw new IllegalArgumentException("Seule une étape peut être validée");
        valide = true;
    }

    public Long getId() { return id; }
    public Stage getStage() { return stage; }
    public TypeSuivi getType() { return type; }
    public String getTitre() { return titre; }
    public String getContenu() { return contenu; }
    public String getLien() { return lien; }
    public LocalDate getDate() { return date; }
    public boolean isValide() { return valide; }
}
