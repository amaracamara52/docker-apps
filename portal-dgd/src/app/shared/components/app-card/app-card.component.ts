import { Component, Input, inject } from '@angular/core';
import { AuthService } from '../../../core/auth/auth.service';
import { PortalApplication } from '../../../core/models/application.model';

@Component({
  selector: 'app-app-card',
  standalone: true,
  templateUrl: './app-card.component.html',
  styleUrl: './app-card.component.scss',
})
export class AppCardComponent {
  private readonly auth = inject(AuthService);

  @Input({ required: true }) app!: PortalApplication;
  @Input() accessible = true;

  openApp(): void {
    if (!this.accessible) return;

    if (this.app.portalOnly) {
      this.auth.launchApplication(this.app);
      return;
    }

    window.open(this.app.url, '_blank', 'noopener,noreferrer');
  }
}
