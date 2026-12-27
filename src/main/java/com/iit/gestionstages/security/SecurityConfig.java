package com.iit.gestionstages.security;

import com.iit.gestionstages.service.EnseignantService;
import com.iit.gestionstages.service.EtudiantService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService users(CompteRepository comptes, EtudiantService etudiants, EnseignantService enseignants,
                             PasswordEncoder encoder,
                             @Value("${app.admin.email:admin@demo.tn}") String adminEmail,
                             @Value("${app.admin.password:}") String adminPassword) {
        String adminHash = adminPassword.isBlank() ? null : encoder.encode(adminPassword);
        return email -> {
            if (adminHash != null && email.equalsIgnoreCase(adminEmail)) {
                return User.withUsername(email).password(adminHash).roles("ADMIN").build();
            }
            Compte compte = comptes.findById(email.toLowerCase())
                    .orElseThrow(() -> new UsernameNotFoundException(email));
            String role;
            if (enseignants.findAll().stream().anyMatch(t -> t.getEmail().equalsIgnoreCase(email))) role = "TEACHER";
            else if (etudiants.findAll().stream().anyMatch(s -> s.getEmail().equalsIgnoreCase(email))) role = "STUDENT";
            else throw new UsernameNotFoundException(email);
            return User.withUsername(compte.getEmail()).password(compte.getMotDePasse()).roles(role).build();
        };
    }

    @Bean
    SecurityFilterChain chain(HttpSecurity http,
                              @Value("${app.security.enabled:true}") boolean enabled) throws Exception {
        if (!enabled) { // automated tests only
            return http.csrf(c -> c.disable()).authorizeHttpRequests(a -> a.anyRequest().permitAll()).build();
        }
        return http
                // The API uses a header, not cookies; Thymeleaf forms keep CSRF protection
                .csrf(c -> c.ignoringRequestMatchers(r ->
                        r.getRequestURI().startsWith(r.getContextPath() + "/api/") && r.getHeader("Authorization") != null))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/login", "/app/**", "/css/**", "/js/**", "/error").permitAll()
                        .requestMatchers("/api/me").authenticated()
                        .requestMatchers("/api/stages/statistiques").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/stages/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/stages/*/suivis").hasAnyRole("TEACHER", "STUDENT")
                        .requestMatchers("/api/suivis/**").hasRole("TEACHER")
                        .anyRequest().hasRole("ADMIN"))
                .httpBasic(Customizer.withDefaults())
                // Login page for the Thymeleaf interface; only the administrator has SSR pages
                .formLogin(f -> f.loginPage("/login")
                        .successHandler((req, res, auth) -> {
                            boolean admin = auth.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                            res.sendRedirect(req.getContextPath() + (admin ? "/" : "/app/index.html"));
                        })
                        .permitAll())
                .logout(l -> l.logoutSuccessUrl("/login?logout").permitAll())
                // No browser popup for calls made by Angular
                .exceptionHandling(e -> e.defaultAuthenticationEntryPointFor(
                        (req, res, ex) -> res.sendError(401),
                        req -> "XMLHttpRequest".equals(req.getHeader("X-Requested-With"))))
                .build();
    }
}
