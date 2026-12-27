import { Component, signal } from '@angular/core';

const KEY = 'stagetrack-theme';
const theme = signal(document.documentElement.dataset['theme'] === 'light' ? 'light' : 'dark');

/** Light / dark switch, same behaviour as the prototype: dark by default, choice remembered. */
@Component({
  selector: 'app-theme-toggle',
  template: `
    <button type="button" class="square" aria-label="Changer de thème" title="Mode clair / sombre" (click)="toggle()">
      <span class="icon">{{ theme() === 'dark' ? 'light_mode' : 'dark_mode' }}</span>
    </button>`,
})
export class ThemeToggle {
  theme = theme;

  toggle() {
    const next = theme() === 'dark' ? 'light' : 'dark';
    theme.set(next);
    document.documentElement.dataset['theme'] = next;
    try { localStorage.setItem(KEY, next); } catch { /* storage blocked: keep for this visit */ }
  }
}
