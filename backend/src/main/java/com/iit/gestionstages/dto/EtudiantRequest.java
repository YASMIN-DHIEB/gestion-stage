package com.iit.gestionstages.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
/** Data received from the client to create or update a student. */
public record EtudiantRequest(
        @NotBlank(message = "Le matricule est obligatoire") @Size(max = 255) String matricule,
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 255) String nom,
        @NotBlank(message = "Le prénom est obligatoire") @Size(max = 255) String prenom,
        @NotBlank(message = "L'email est obligatoire") @Email(message = "Email invalide") String email,
        @Size(max = 255) String telephone,
        @Size(max = 255) String filiere,
        @Size(max = 255) String niveau) {
}