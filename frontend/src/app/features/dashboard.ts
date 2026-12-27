import { ThemeToggle } from '../core/theme';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Api, errorMessage } from '../core/api';
import { LABELS, Statut } from '../core/models';
import { Row, overview } from '../core/overview';

@Component({
  selector: 'app-dashboard',
  imports: [ThemeToggle, RouterLink],
  template: `
    <header><div><h1>Tableau de bord Administrateur</h1><small>Pilotage des affectations et suivi de la promotion</small></div>
      <div class="tools"><app-theme-toggle /><a class="primary button" routerLink="/stages" [queryParams]="{ new: 1 }"><span class="icon">add</span>Nouvelle affectation</a></div></header>
    <p class="error">{{ error() }}</p>
    <div class="kpis">
      @for (k of kpis(); track k[1]) {
        <div class="panel"><span class="ico icon">{{ k[0] }}</span><small>{{ k[1] }}</small><b class="big">{{ k[2] }}</b></div>
      }
    </div>
    <div class="columns wide">
      <section>
        <h2>Suivi des stages et affectations</h2>
        <div class="list scroll"><table>
          <tr><th>Étudiant</th><th>Entreprise</th><th>Encadrant</th><th>Progression</th><th>Statut</th></tr>
          @for (r of rows(); track r.stage.id) {
            <tr><td><b>{{ r.stage['etudiantNom'] }}</b></td><td>{{ r.stage['entrepriseNom'] }}</td><td>{{ r.stage['enseignantNom'] }}</td>
              <td><div class="bar"><i [style.width.%]="r.progress"></i></div>{{ r.progress }}%</td>
              <td><span class="pill" [class]="r.stage['statut']">{{ label(r) }}</span></td></tr>
          }
        </table></div>
      </section>
      <section class="panel"><h2>Répartition des stages</h2>
        <div class="ring" [style.background]="ring()"><b>{{ rows().length }}</b></div>
        @for (c of counts(); track c.key) { <p class="line"><span><i class="dot" [style.background]="c.color"></i>{{ c.label }}</span><b>{{ c.n }}</b></p> }
      </section>
    </div>
  `,
})
export class Dashboard {
  rows = signal<Row[]>([]);
  people = signal([0, 0, 0]);
  error = signal('');

  counts = computed(() => (Object.keys(LABELS) as Statut[]).map((key, i) => ({
    key, label: LABELS[key], color: ['#f59e0b', '#0891b2', '#10b981', '#dc2626'][i],
    n: this.rows().filter(r => r.stage['statut'] === key).length,
  })));
  kpis = computed(() => [
    ['school', 'Étudiants inscrits', this.people()[0]], ['supervisor_account', 'Encadrants actifs', this.people()[1]],
    ['apartment', 'Entreprises partenaires', this.people()[2]], ['work', 'Stages en cours', this.counts()[1].n]]);
  ring = computed(() => {
    let at = 0;
    const total = this.rows().length || 1;
    const parts = this.counts().map(c => `${c.color} ${at}% ${(at += 100 * c.n / total)}%`);
    return `conic-gradient(${parts.join(',')}, var(--low) 0)`;
  });

  constructor() {
    const api = inject(Api), load = overview();
    const fail = (e: any) => this.error.set(errorMessage(e));
    load().subscribe({ next: r => this.rows.set(r), error: fail });
    ['etudiants', 'enseignants', 'entreprises'].forEach((path, i) => api.list(path).subscribe({
      next: list => this.people.update(p => p.map((n, j) => (i === j ? list.length : n))), error: fail }));
  }

  label(r: Row) {
    return LABELS[r.stage['statut'] as Statut];
  }
}
