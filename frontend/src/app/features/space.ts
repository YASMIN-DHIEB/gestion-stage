import { ThemeToggle } from '../core/theme';
import { DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, OnInit, inject, input, signal } from '@angular/core';
import { Api, errorMessage } from '../core/api';
import { Item } from '../core/models';

interface Entry { id: number; type: string; titre: string; contenu: string; lien: string; date: string; valide: boolean; }

@Component({
  selector: 'app-space',
  imports: [ThemeToggle, DatePipe],
  template: `
    <header>
      <h1>Mes étudiants</h1>
      <app-theme-toggle />
    </header>
    <p class="error" role="alert">{{ error() }}</p>
    <div class="split">
      <nav class="list">
        @for (s of stages(); track s.id) {
          <button type="button" class="row" [class.selected]="stage()?.id === s.id" (click)="open(s)">
            <span class="who"><b>{{ teacher() ? s['etudiantNom'] : s['sujet'] }}</b>
              <small>{{ teacher() ? s['sujet'] : s['entrepriseNom'] }}</small></span>
          </button>
        } @empty { <p class="empty">Aucun étudiant ne vous est affecté.</p> }
      </nav>
      @if (stage(); as s) {
        <section>
          <div class="card">
            <h2>{{ s['sujet'] }}</h2>
            <small>{{ s['etudiantNom'] }} chez {{ s['entrepriseNom'] }}, encadré par {{ s['enseignantNom'] }}</small>
            <small>Du {{ $any(s['dateDebut']) | date: 'dd/MM/yyyy' }} au {{ $any(s['dateFin']) | date: 'dd/MM/yyyy' }}</small>
          </div>
          <form class="composer" (submit)="add($event)">
            <select name="type" aria-label="Type">
              @for (t of types(); track t[0]) { <option [value]="t[0]">{{ t[1] }}</option> }
            </select>
            <input name="titre" placeholder="Titre" required>
            <input name="date" type="date" aria-label="Date" required>
            <input name="contenu" placeholder="Détails" maxlength="255">
            <input name="lien" type="url" placeholder="Lien du livrable (facultatif)">
            <button class="primary">Ajouter</button>
          </form>
          <ol class="timeline">
            @for (e of entries(); track e.id) {
              <li [class.done]="e.valide">
                <small>{{ names[e.type] }}, {{ e.date | date: 'dd/MM/yyyy' }}</small>
                <b>{{ e.titre }}</b>
                <span>{{ e.contenu }}</span>
                @if (e.lien) { <a [href]="e.lien" target="_blank" rel="noopener">Ouvrir le livrable</a> }
                @if (teacher()) { <button type="button" class="danger" (click)="remove(e)">Supprimer</button> }
                @if (e.type === 'ETAPE') {
                  @if (e.valide) { <span class="pill TERMINE">Étape validée</span> }
                  @else if (teacher()) { <button type="button" (click)="validate(e)">Valider l’étape</button> }
                  @else { <span class="pill">En attente de validation</span> }
                }
              </li>
            } @empty { <li>Aucune entrée pour ce stage.</li> }
          </ol>
        </section>
      }
    </div>
  `,
})
export class Space implements OnInit {
  private api = inject(Api);
  private http = inject(HttpClient);
  teacher = input(false);
  requested = input<string | undefined>(undefined, { alias: 'stage' });
  stages = signal<Item[]>([]);
  stage = signal<Item | null>(null);
  entries = signal<Entry[]>([]);
  error = signal('');
  names: Record<string, string> = { REUNION: 'Réunion', OBSERVATION: 'Observation',
    RECOMMANDATION: 'Recommandation', ETAPE: 'Étape', AVANCEMENT: 'Avancement', LIVRABLE: 'Livrable' };

  private fail = (e: any) => this.error.set(errorMessage(e));

  types() {
    const keys = this.teacher() ? ['REUNION', 'OBSERVATION', 'RECOMMANDATION', 'ETAPE'] : ['AVANCEMENT', 'LIVRABLE'];
    return keys.map(k => [k, this.names[k]]);
  }

  ngOnInit() {
    this.api.list('stages').subscribe({ next: s => {
      this.stages.set(s);
      const wanted = s.find(x => x.id === Number(this.requested())) ?? s[0];
      if (wanted) this.open(wanted); // no need to select the student again
    }, error: this.fail });
  }

  open(stage: Item) {
    this.stage.set(stage);
    this.entries.set([]);
    this.error.set('');
    this.load();
  }

  load() {
    this.http.get<Entry[]>(`/api/stages/${this.stage()!.id}/suivis`)
      .subscribe({ next: e => this.entries.set(e), error: this.fail });
  }

  add(event: Event) {
    event.preventDefault();
    const form = event.target as HTMLFormElement;
    this.api.save(`stages/${this.stage()!.id}/suivis`, Object.fromEntries(new FormData(form)))
      .subscribe({ next: () => { form.reset(); this.error.set(''); this.load(); }, error: this.fail });
  }

  remove(entry: Entry) {
    if (!confirm('Supprimer cette entrée ?')) return;
    this.http.delete(`/api/suivis/${entry.id}`).subscribe({ next: () => this.load(), error: this.fail });
  }

  validate(entry: Entry) {
    this.http.put(`/api/suivis/${entry.id}/valider`, {}).subscribe({ next: () => this.load(), error: this.fail });
  }
}
