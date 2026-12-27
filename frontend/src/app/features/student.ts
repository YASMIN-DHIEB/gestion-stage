import { DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { Api, errorMessage } from '../core/api';
import { Item } from '../core/models';

interface Entry { id: number; type: string; titre: string; contenu: string; lien: string; date: string; valide: boolean; }

@Component({
  selector: 'app-student',
  imports: [DatePipe],
  template: `
    <header id="top">
      <div><h1>Tableau de bord Étudiant</h1>
        <small>{{ stage()?.['sujet'] ?? 'Aucun stage pour le moment' }}</small></div>
      <div class="tools">
        <button type="button" class="square" aria-label="Changer de thème" (click)="theme()"><span class="icon">light_mode</span></button>
        <button type="button" class="square" aria-label="Avis et réunions" (click)="show('feedback')">
          <span class="icon">notifications</span>@if (news()) { <em>{{ news() }}</em> }</button>
        <button type="button" class="primary" [disabled]="!stage()" (click)="dialog.showModal()">
          <span class="icon">task_alt</span>Déclarer un avancement</button>
      </div>
    </header>
    <p class="error" role="alert">{{ error() }}</p>

    @if (stage(); as s) {
      <section class="panel" id="progress">
        <div class="head">
          <div><h2>Parcours du stage</h2>
            <small>Étapes validées à {{ percent() }}% · Fin prévue le {{ $any(s['dateFin']) | date: 'dd/MM/yyyy' }}</small></div>
          <span class="chip">{{ statusName() }} · {{ percent() }}%</span>
        </div>
        <ol class="steps">
          @for (step of steps(); track step.title) {
            <li [class]="step.state"><b>{{ step.title }}</b><span>{{ step.note }}</span></li>
          }
        </ol>
      </section>

      <div class="columns">
        <section id="deliverables">
          <h2>Avancement & Livrables déposés</h2>
          <div class="list">
            @for (e of work(); track e.id) {
              <article class="item">
                <div class="head"><h3>{{ e.titre }}</h3>
                  @if (e.type === 'ETAPE') {
                    <span class="pill" [class]="e.valide ? 'TERMINE' : 'EN_ATTENTE'">{{ e.valide ? 'Validé' : 'En attente' }}</span>
                  }
                </div>
                <small>Déposé le {{ e.date | date: 'dd/MM/yyyy' }}@if (e.contenu) { · {{ e.contenu }} }</small>
                @if (e.lien) { <a class="file" [href]="e.lien" target="_blank" rel="noopener"><span class="icon">link</span>{{ e.lien }}</a> }
              </article>
            } @empty { <p class="item">Aucun avancement déclaré pour le moment.</p> }
          </div>
        </section>
        <div class="side">
          <section class="panel" id="stage">
            <h2>Mon stage en bref</h2>
            <dl>
              <div><dt>Entreprise</dt><dd>{{ s['entrepriseNom'] }}</dd></div>
              <div><dt>Encadrant</dt><dd>{{ s['enseignantNom'] }}</dd></div>
              <div><dt>Période</dt><dd class="mono">{{ $any(s['dateDebut']) | date: 'dd/MM' }} – {{ $any(s['dateFin']) | date: 'dd/MM/yyyy' }}</dd></div>
              <div><dt>Prochaine réunion</dt><dd class="mono">{{ meeting() ? (meeting()!.date | date: 'dd/MM/yyyy') : 'Non planifiée' }}</dd></div>
            </dl>
          </section>
          <section class="panel" id="feedback">
            <h2>Avis de l’encadrant</h2>
            @for (f of feedback(); track f.id) {
              <p><b>{{ f.titre }}</b><br>{{ f.contenu }}</p>
              <small class="ok">{{ s['enseignantNom'] }} · {{ f.date | date: 'dd/MM/yyyy' }}</small>
            } @empty { <p>Pas encore d’avis.</p> }
          </section>
        </div>
      </div>
    }

    <dialog #dialog>
      <form (submit)="add($event, dialog)">
        <h2>Déclarer un avancement</h2>
        <label>Type<select name="type"><option value="AVANCEMENT">Avancement</option><option value="LIVRABLE">Livrable</option></select></label>
        <label>Titre<input name="titre" required maxlength="255"></label>
        <label>Date<input name="date" type="date" required></label>
        <label>Détails<input name="contenu" maxlength="255"></label>
        <label>Lien du livrable<input name="lien" type="url" maxlength="255"></label>
        <p class="error">{{ error() }}</p>
        <button class="primary">Enregistrer</button>
        <button type="button" (click)="dialog.close()">Annuler</button>
      </form>
    </dialog>
  `,
})
export class Student {
  private api = inject(Api);
  private http = inject(HttpClient);
  stage = signal<Item | null>(null);
  entries = signal<Entry[]>([]);
  error = signal('');

  work = computed(() => this.entries().filter(e => ['ETAPE', 'AVANCEMENT', 'LIVRABLE'].includes(e.type)));
  feedback = computed(() => this.entries().filter(e => ['OBSERVATION', 'RECOMMANDATION'].includes(e.type)));
  meetings = computed(() => this.entries().filter(e => e.type === 'REUNION'));
  meeting = computed(() => {
    const today = new Date().toISOString().slice(0, 10);
    return this.meetings().filter(e => e.date >= today).sort((a, b) => a.date.localeCompare(b.date))[0];
  });
  news = computed(() => this.feedback().length + this.meetings().length);
  percent = computed(() => {
    const all = this.entries().filter(e => e.type === 'ETAPE');
    return all.length ? Math.round((100 * all.filter(e => e.valide).length) / all.length) : 0;
  });
  statusName = computed(() => ({ EN_ATTENTE: 'Non démarré', EN_COURS: 'En cours', TERMINE: 'Terminé', ANNULE: 'Annulé' })
    [String(this.stage()?.['statut'])]);
  steps = computed(() => {
    const status = this.stage()?.['statut'], done = status === 'TERMINE', p = this.percent();
    return [
      { title: '1. Non démarré', note: 'Stage enregistré', state: status === 'EN_ATTENTE' ? 'current' : 'done' },
      { title: '2. En cours', note: 'Travaux du stage', state: done ? 'done' : status === 'EN_COURS' ? 'current' : '' },
      { title: '3. Validé', note: 'Validation encadrant', state: p === 100 ? 'done' : '' },
      { title: '4. Terminé', note: 'Clôture du stage', state: done ? 'done' : '' },
    ];
  });

  private fail = (e: any) => this.error.set(errorMessage(e));

  constructor() {
    // The server returns only the signed-in student's internship
    this.api.list('stages').subscribe({ next: list => {
      this.stage.set(list[0] ?? null);
      if (list[0]) this.load();
    }, error: this.fail });
  }

  load() {
    this.http.get<Entry[]>(`/api/stages/${this.stage()!.id}/suivis`)
      .subscribe({ next: e => this.entries.set(e), error: this.fail });
  }

  add(event: Event, dialog: HTMLDialogElement) {
    event.preventDefault();
    const form = event.target as HTMLFormElement;
    this.api.save(`stages/${this.stage()!.id}/suivis`, Object.fromEntries(new FormData(form)))
      .subscribe({ next: () => { form.reset(); dialog.close(); this.error.set(''); this.load(); }, error: this.fail });
  }

  show(id: string) {
    document.getElementById(id)?.scrollIntoView({ behavior: 'smooth' });
  }

  theme() {
    const root = document.documentElement;
    root.dataset['theme'] = root.dataset['theme'] === 'light' ? 'dark' : 'light';
  }
}
