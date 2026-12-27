package com.iit.gestionstages.controller.rest;

import com.iit.gestionstages.security.Access;
import com.iit.gestionstages.security.Compte;
import com.iit.gestionstages.security.CompteRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AccountController {
    public record CompteRequest(@NotBlank @Email String email,
                                @NotBlank @Size(min = 8, max = 72, message = "8 caractères minimum") String motDePasse) {
    }

    private final Access access;
    private final CompteRepository comptes;
    private final PasswordEncoder encoder;

    public AccountController(Access access, CompteRepository comptes, PasswordEncoder encoder) {
        this.access = access;
        this.comptes = comptes;
        this.encoder = encoder;
    }

    @GetMapping("/me")
    public Access.Me me() {
        return access.me();
    }

    @GetMapping("/comptes") // emails that already have an account
    public java.util.List<String> list() {
        return comptes.findAll().stream().map(Compte::getEmail).toList();
    }

    @PostMapping("/comptes") // administrator only, see SecurityConfig
    public void save(@Valid @RequestBody CompteRequest r) {
        comptes.save(new Compte(r.email().toLowerCase(), encoder.encode(r.motDePasse())));
    }
}
