import { ThemeToggle } from '../core/theme';
import { DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { errorMessage } from '../core/api';
import { Row, overview } from '../core/overview';

@Component({
  selector: 'app-teacher',
  imports: [ThemeToggle, DatePipe, RouterLink],
  template: `
    <header><div><h1>Tableau de bord Enseignant</h1><small>Supervision des stagiaires affectés, réunions et validations</small></div>
      <div class="tools"><app-theme-toggle /><a class="primary button" routerLink="/encadrant/suivi"><span class="icon">event</span>Planifier une réunion</a></div></header>
    <p class="error">{{ error() }}</p>
    <div class="kpis">
      @for (k of kpis(); track k[1]) {
        <div class="panel"><span class="ico icon">{{ k[0] }}</span><small>{{ k[1] }}</small><b class="big">{{ k[2] }}</b></div>
      }
    </div>
    <div class="columns wide">
      <section>
        <h2>Demandes de validation</h2>
        <div class="stack">
          @for (p of pending(); track p.entry.id) {
            <article class="panel">
              <div class="head"><h3>{{ p.row.stage['etudiantNom'] }} · {{ p.entry.titre }}</h3><span class="pill EN_ATTENTE">En attente</span></div>
              <small>{{ p.row.stage['entrepriseNom'] }} · {{ p.entry.date | date: 'dd/MM/yyyy' }}</small>
              <p>{{ p.entry.contenu }}</p>
              <div class="end"><a class="button" routerLink="/encadrant/suivi" [queryParams]="{ stage: p.row.stage.id }">Ajouter une observation</a>
                <button type="button" class="primary" (click)="validate(p.entry.id)">Valider l’étape</button></div>
            </article>
          } @empty { <p class="panel">Aucune étape en attente.</p> }
        </div>
      </section>
      <div class="side">
        <section class="panel"><h2>Prochaines réunions</h2>
          @for (m of meetings(); track m.entry.id) {
            <p class="meet"><b class="day">{{ m.entry.date | date: 'dd/MM' }}</b><span><b>{{ m.row.stage['etudiantNom'] }}</b><small>{{ m.entry.titre }}</small></span></p>
          } @empty { <p>Aucune réunion prévue.</p> }
        </section>
        <section class="panel"><h2>Progression des stagiaires</h2>
          @for (r of rows(); track r.stage.id) {
            <p class="line"><span>{{ r.stage['etudiantNom'] }}</span><b>{{ r.progress }}%</b></p>
            <div class="bar full"><i [style.width.%]="r.progress"></i></div>
          }
        </section>
      </div>
    </div>
  `,
})
export class Teacher {
  private http = inject(HttpClient);
  private load = overview();
  rows = signal<Row[]>([]);
  error = signal('');

  private all = computed(() => this.rows().flatMap(row => row.entries.map(entry => ({ row, entry }))));
  pending = computed(() => this.all().filter(x => x.entry.type === 'ETAPE' && !x.entry.valide));
  meetings = computed(() => {
    const today = new Date().toISOString().slice(0, 10);
    return this.all().filter(x => x.entry.type === 'REUNION' && x.entry.date >= today)
      .sort((a, b) => a.entry.date.localeCompare(b.entry.date));
  });
  kpis = computed(() => {
    const r = this.rows();
    return [['groups', 'Étudiants encadrés', new Set(r.map(x => x.stage['etudiantId'])).size],
      ['rule', 'Validations en attente', this.pending().length],
      ['event', 'Réunions à venir', this.meetings().length],
      ['trending_up', 'Avancement moyen', Math.round(r.reduce((s, x) => s + x.progress, 0) / (r.length || 1)) + '%']];
  });

  constructor() {
    this.refresh();
  }

  refresh() {
    this.load().subscribe({ next: r => this.rows.set(r), error: e => this.error.set(errorMessage(e)) });
  }

  validate(id: number) {
    this.http.put(`/api/suivis/${id}/valider`, {}).subscribe({
      next: () => this.refresh(), error: e => this.error.set(errorMessage(e)) });
  }
}
