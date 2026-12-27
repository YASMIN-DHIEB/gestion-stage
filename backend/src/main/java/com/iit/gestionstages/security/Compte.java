package com.iit.gestionstages.security;

import jakarta.persistence.*;

@Entity
@Table(name = "comptes")
public class Compte {
    @Id
    private String email;
    private String motDePasse;

    protected Compte() {
    }

    public Compte(String email, String motDePasse) {
        this.email = email;
        this.motDePasse = motDePasse;
    }

    public String getEmail() { return email; }
    public String getMotDePasse() { return motDePasse; }
}
