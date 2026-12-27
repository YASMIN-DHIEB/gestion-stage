import { Routes } from '@angular/router';
import { RESOURCES } from './core/resources';
import { roleGuard } from './core/auth';

const page = () => import('./features/resource-page').then(m => m.ResourcePage);

const routesList: Routes = [
  { path: '', loadComponent: () => import('./features/dashboard').then(m => m.Dashboard) },
  ...Object.values(RESOURCES).map(resource => ({
    path: resource.path, loadComponent: page, data: { resource },
  })),
  { path: 'encadrant', loadComponent: () => import('./features/teacher').then(m => m.Teacher) },
  { path: 'encadrant/suivi', loadComponent: () => import('./features/space').then(m => m.Space), data: { teacher: true } },
  { path: 'etudiant', loadComponent: () => import('./features/student').then(m => m.Student) },
  { path: '**', redirectTo: '' },
];

// Each page belongs to one role; the server enforces the same rules
export const routes: Routes = routesList.map(route => route.path === '**' ? route : {
  ...route,
  canActivate: [roleGuard(route.path === 'etudiant' ? 'STUDENT' : route.path?.startsWith('encadrant') ? 'TEACHER' : 'ADMIN')],
});
