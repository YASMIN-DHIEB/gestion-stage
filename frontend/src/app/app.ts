import { ThemeToggle } from './core/theme';
import { Component, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Auth, Role } from './core/auth';

@Component({
  selector: 'app-root',
  imports: [ThemeToggle, RouterOutlet, RouterLink, RouterLinkActive],
  styles: ':host { display: contents }',
  template: `
    @if (auth.user(); as u) {
      <aside class="side-bar">
        <a class="brand" routerLink="/"><i>ST</i><span>StageTrack<small>Portail universitaire</small></span></a>
        <p class="space">Espace actif<br><span class="pill" [class]="u.role">{{ spaces[u.role] }}</span></p>
        <nav>
          @for (l of links[u.role]; track l[0]) {
            <a class="link" [routerLink]="l[0]" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">
              <span class="icon">{{ l[1] }}</span>{{ l[2] }}</a>
          }
        </nav>
        <div class="user"><i>{{ initials(u.nom) }}</i><span>{{ u.nom }}<small>{{ spaces[u.role] }}</small></span>
          <button type="button" class="square" aria-label="Se déconnecter" (click)="auth.logout()"><span class="icon">logout</span></button></div>
      </aside>
      <main><router-outlet /></main>
    } @else {
      <div class="sign">
        <div class="corner"><app-theme-toggle /></div>
        <section class="hero">
          <span class="brand"><i>ST</i><span>StageTrack<small>Plateforme universitaire</small></span></span>
          <div>
            <h1>Pilotez chaque stage de la convention à la soutenance.</h1>
            <p>Centralisez les affectations, le suivi, les livrables et les validations pour toute l’université.</p>
            @for (r of intro; track r[1]) {
              <div class="role"><span class="ico icon">{{ r[0] }}</span><span><b>{{ r[1] }}</b><small>{{ r[2] }}</small></span></div>
            }
          </div>
          <small class="mono">Spring Boot · Angular</small>
        </section>
        <form class="panel" (submit)="signIn($event)">
          <div><h2>Connexion à votre espace</h2><small>Sélectionnez votre profil et saisissez vos identifiants.</small></div>
          <div class="tabs">
            @for (r of roles; track r) {
              <button type="button" [class.on]="tab() === r" (click)="tab.set(r)">{{ shortNames[r] }}</button>
            }
          </div>
          <label>Adresse e-mail universitaire<input name="email" type="email" required autocomplete="username"></label>
          <label>Mot de passe<input name="password" [type]="visible() ? 'text' : 'password'" required autocomplete="current-password"></label>
          <label class="check"><input type="checkbox" (change)="visible.set(!visible())">Afficher le mot de passe</label>
          <p class="error" role="alert">{{ error() }}</p>
          <button class="primary">Accéder à mon espace <span class="icon">arrow_forward</span></button>
        </form>
      </div>
    }
  `,
})
export class App {
  auth = inject(Auth);
  error = signal('');
  visible = signal(false);
  tab = signal<Role>('ADMIN');
  roles: Role[] = ['ADMIN', 'TEACHER', 'STUDENT'];
  shortNames = { ADMIN: 'Administrateur', TEACHER: 'Enseignant', STUDENT: 'Étudiant' };
  spaces = { ADMIN: 'Administrateur', TEACHER: 'Enseignant encadrant', STUDENT: 'Étudiant stagiaire' };
  intro = [['shield_person', 'Administrateur pédagogique', 'Étudiants, entreprises, affectations et statistiques'],
    ['supervisor_account', 'Enseignant encadrant', 'Supervision, réunions de suivi et validation'],
    ['school', 'Étudiant stagiaire', 'Déclaration d’avancement, livrables et retours']];
  links: Record<Role, string[][]> = {
    ADMIN: [['/', 'dashboard', 'Tableau de bord'], ['/etudiants', 'school', 'Étudiants'],
      ['/enseignants', 'supervisor_account', 'Enseignants'], ['/entreprises', 'apartment', 'Entreprises'], ['/stages', 'work', 'Stages']],
    TEACHER: [['/encadrant', 'dashboard', 'Tableau de bord'], ['/encadrant/suivi', 'folder_shared', 'Détails étudiant']],
    STUDENT: [['/etudiant', 'dashboard', 'Tableau de bord']],
  };

  initials(name: string) {
    return name.split(' ').map(w => w[0]).join('').slice(0, 2).toUpperCase();
  }

  signIn(event: Event) {
    event.preventDefault();
    const data = new FormData(event.target as HTMLFormElement);
    this.error.set('');
    this.auth.login(String(data.get('email')), String(data.get('password')))
      .catch(() => this.error.set('Email ou mot de passe incorrect.'));
  }
}
