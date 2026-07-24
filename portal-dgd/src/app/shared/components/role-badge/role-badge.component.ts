import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-role-badge',
  standalone: true,
  template: `<span class="role-badge">{{ label }}</span>`,
  styles: [`
    .role-badge {
      display: inline-block;
      padding: 0.25rem 0.65rem;
      font-size: 0.75rem;
      font-weight: 600;
      border-radius: 999px;
      background: color-mix(in srgb, var(--dgd-gold) 20%, white);
      color: var(--dgd-navy);
      border: 1px solid color-mix(in srgb, var(--dgd-gold) 50%, transparent);
    }
  `],
})
export class RoleBadgeComponent {
  @Input({ required: true }) label!: string;
}
