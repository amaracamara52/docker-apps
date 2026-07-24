import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-unauthorized',
  standalone: true,
  imports: [RouterLink],
  template: `
    <section class="unauthorized">
      <div class="unauthorized__icon">🔒</div>
      <h2>Accès refusé</h2>
      <p>Vous n'avez pas les permissions nécessaires pour accéder à cette page.</p>
      <a routerLink="/" class="btn btn--primary">Retour au portail</a>
    </section>
  `,
  styles: [`
    .unauthorized {
      max-width: 480px;
      margin: 4rem auto;
      padding: 2rem;
      text-align: center;
      background: #fff;
      border-radius: 16px;
      border: 1px solid var(--border);
      box-shadow: var(--shadow-sm);
    }
    .unauthorized__icon { font-size: 3rem; margin-bottom: 1rem; }
    h2 { margin: 0 0 0.75rem; color: var(--dgd-navy); }
    p { color: var(--text-muted); margin: 0 0 1.5rem; line-height: 1.5; }
    a { text-decoration: none; }
  `],
})
export class UnauthorizedComponent {}
