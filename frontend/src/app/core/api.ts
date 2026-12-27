import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Item, Stats } from './models';

@Injectable({ providedIn: 'root' })
export class Api {
  private http = inject(HttpClient);

  list = (path: string) => this.http.get<Item[]>(`/api/${path}`);
  stats = () => this.http.get<Stats>('/api/stages/statistiques');
  save = (path: string, body: object, id?: number) =>
    id ? this.http.put(`/api/${path}/${id}`, body) : this.http.post(`/api/${path}`, body);
  remove = (path: string, id: number) => this.http.delete(`/api/${path}/${id}`);
}

/** Turns the Spring ApiError format into one readable sentence. */
export function errorMessage(e: HttpErrorResponse): string {
  const details = Object.values(e.error?.fields ?? {}).join(', ');
  const message = e.error?.message ?? `Le serveur ne répond pas (erreur ${e.status})`;
  return details ? `${message} : ${details}` : message;
}
