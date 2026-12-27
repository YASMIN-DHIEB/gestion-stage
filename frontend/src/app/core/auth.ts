import { HttpClient, HttpInterceptorFn } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { finalize, firstValueFrom, tap } from 'rxjs';

export type Role = 'ADMIN' | 'TEACHER' | 'STUDENT';
export interface User { role: Role; id: number | null; nom: string; }

const HOME: Record<Role, string> = { ADMIN: '/', TEACHER: '/encadrant', STUDENT: '/etudiant' };
const read = (key: string) => JSON.parse(sessionStorage.getItem(key) ?? 'null');

@Injectable({ providedIn: 'root' })
export class Auth {
  private http = inject(HttpClient);
  user = signal<User | null>(read('user'));

  async login(email: string, password: string) {
    const bytes = new TextEncoder().encode(`${email}:${password}`);
    sessionStorage.setItem('token', JSON.stringify('Basic ' + btoa(String.fromCharCode(...bytes))));
    const user = await firstValueFrom(this.http.get<User>('/api/me'));
    sessionStorage.setItem('user', JSON.stringify(user));
    this.user.set(user);
    location.hash = HOME[user.role];
    location.reload(); // start the new session from a clean state
  }

  logout() {
    sessionStorage.clear();
    location.reload();
  }
}

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const token = read('token');
  const headers: Record<string, string> = { 'X-Requested-With': 'XMLHttpRequest' };
  if (token) headers['Authorization'] = token;
  const writing = request.method !== 'GET';
  if (writing) document.body.dataset['busy'] = '1'; // blocks double clicks
  return next(request.clone({ setHeaders: headers })).pipe(
    tap({ error: e => {
      // Expired session, e.g. the server restarted and erased the accounts
      if (e.status === 401 && sessionStorage.getItem('user')) {
        sessionStorage.clear();
        location.reload();
      }
    } }),
    finalize(() => { if (writing) delete document.body.dataset['busy']; }),
  );
};

export function roleGuard(role: Role): CanActivateFn {
  return () => {
    const user = inject(Auth).user();
    if (!user) return true; // the app shows the sign-in form instead of the page
    return user.role === role || inject(Router).parseUrl(HOME[user.role]);
  };
}
