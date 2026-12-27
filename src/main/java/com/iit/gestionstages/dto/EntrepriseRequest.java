package com.iit.gestionstages.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record EntrepriseRequest(
        @NotBlank(message = "La raison sociale est obligatoire") @Size(max = 255) String raisonSociale,
        @Size(max = 255) String adresse,
        @Size(max = 255) String secteurActivite,
        @Email(message = "Email invalide") String email,
        @Size(max = 255) String telephone,
        @Size(max = 255) String siteWeb) {
}
