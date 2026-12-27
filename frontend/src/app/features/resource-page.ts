import { ThemeToggle } from '../core/theme';
import { DatePipe } from '@angular/common';
import { Component, ElementRef, computed, inject, input, signal, viewChild, OnInit } from '@angular/core';
import { FormControl, FormRecord, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { Api, errorMessage } from '../core/api';
import { Item, LABELS, Resource, Statut } from '../core/models';

type Option = [string | number, string];

@Component({
  selector: 'app-resource-page',
  imports: [ThemeToggle, ReactiveFormsModule, DatePipe],
  templateUrl: './resource-page.html',
})
export class ResourcePage implements OnInit {
  private api = inject(Api);
  private drawer = viewChild.required<ElementRef<HTMLDialogElement>>('drawer');

  resource = input.required<Resource>(); // given by the route
  labels = LABELS;
  items = signal<Item[]>([]);
  options = signal<Record<string, Option[]>>({});
  query = signal('');
  studentId = signal('');
  teacherId = signal('');
  error = signal('');
  accounts = signal<string[]>([]);
  formError = signal('');
  form = new FormRecord<FormControl<string>>({});
  editing?: number;

  visible = computed(() => this.items().filter(x =>
    Object.values(x).join(' ').toLowerCase().includes(this.query().toLowerCase())
    && (!this.studentId() || x['etudiantId'] === +this.studentId())
    && (!this.teacherId() || x['enseignantId'] === +this.teacherId())));

  ngOnInit() {
    this.load();
    if (location.hash.includes('new=1')) setTimeout(() => this.open());
  }

  hasAccess(item: Item) {
    return this.accounts().includes(String(item['email']).toLowerCase());
  }

  load() {
    if (['etudiants', 'enseignants'].includes(this.resource().path)) {
      this.api.list('comptes').subscribe(list => this.accounts.set(list as unknown as string[]));
    }
    const fail = (e: any) => this.error.set(errorMessage(e));
    this.api.list(this.resource().path).subscribe({ next: d => this.items.set(d), error: fail });
    if (this.resource().path !== 'stages') return;
    forkJoin([this.api.list('etudiants'), this.api.list('enseignants'), this.api.list('entreprises')])
      .subscribe({ next: ([s, t, c]) => {
        const person = (p: Item): Option => [p.id, `${p['nom']} ${p['prenom']}`];
        this.options.set({
          statuts: Object.entries(LABELS),
          etudiants: s.map(person),
          enseignants: t.map(person),
          entreprises: c.map(x => [x.id, String(x['raisonSociale'])]),
        });
      }, error: fail });
  }

  open(item?: Item) {
    this.editing = item?.id;
    this.formError.set('');
    this.form = new FormRecord<FormControl<string>>({});
    for (const f of this.resource().fields) {
      const rules = f.required ? [Validators.required] : [];
      if (f.type === 'email') rules.push(Validators.email);
      this.form.addControl(f.name,
        new FormControl(String(item?.[f.name] ?? ''), { nonNullable: true, validators: rules }));
    }
    this.drawer().nativeElement.showModal();
  }

  close() {
    this.drawer().nativeElement.close();
  }

  save() {
    if (this.form.invalid) {
      this.formError.set('Remplissez les champs obligatoires et vérifiez l’email.');
      return;
    }
    const body = Object.fromEntries(
      Object.entries(this.form.getRawValue()).map(([k, v]) => [k, v.trim() || null]));
    this.api.save(this.resource().path, body, this.editing).subscribe({
      next: () => { this.close(); this.load(); },
      error: e => this.formError.set(errorMessage(e)),
    });
  }

  createAccess(item: Item) {
    const motDePasse = prompt(`Mot de passe pour ${item['email']} (8 caractères minimum)`);
    if (!motDePasse) return;
    this.api.save('comptes', { email: item['email'], motDePasse }).subscribe({
      next: () => { this.error.set(''); this.load(); },
      error: e => this.error.set(errorMessage(e)),
    });
  }

  remove(item: Item) {
    if (!confirm('Supprimer définitivement ?')) return;
    this.api.remove(this.resource().path, item.id).subscribe({
      next: () => { this.error.set(''); this.load(); },
      error: e => this.error.set(errorMessage(e)),
    });
  }

  label(status: string | number | null) {
    return LABELS[status as Statut];
  }

  progress(x: Item) {
    const start = Date.parse(String(x['dateDebut'])), end = Date.parse(String(x['dateFin']));
    return Math.min(100, Math.max(0, ((Date.now() - start) / (end - start)) * 100));
  }
}
