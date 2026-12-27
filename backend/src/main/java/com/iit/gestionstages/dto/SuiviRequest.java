package com.iit.gestionstages.dto;

import com.iit.gestionstages.entity.TypeSuivi;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record SuiviRequest(@NotNull TypeSuivi type,
                           @NotBlank(message = "Le titre est obligatoire") @Size(max = 255) String titre,
                           @Size(max = 255) String contenu,
                           @Size(max = 255) String lien,
                           @NotNull(message = "La date est obligatoire") LocalDate date) {
}
