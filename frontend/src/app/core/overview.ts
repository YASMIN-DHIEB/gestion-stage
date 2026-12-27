import { HttpClient } from '@angular/common/http';
import { inject } from '@angular/core';
import { forkJoin, map, of, switchMap } from 'rxjs';
import { Item } from './models';

export interface Entry { id: number; type: string; titre: string; contenu: string; date: string; lien: string; valide: boolean; }
export interface Row { stage: Item; entries: Entry[]; progress: number; }

/** Stages visible to the signed-in user, each with its journal. */
export function overview() {
  const http = inject(HttpClient);
  return () => http.get<Item[]>('/api/stages').pipe(switchMap(stages => stages.length
    ? forkJoin(stages.map(stage => http.get<Entry[]>(`/api/stages/${stage.id}/suivis`).pipe(map(entries => {
        const steps = entries.filter(e => e.type === 'ETAPE');
        const progress = steps.length ? Math.round(100 * steps.filter(e => e.valide).length / steps.length) : 0;
        return { stage, entries, progress } as Row;
      }))))
    : of([] as Row[])));
}
