import { Component, computed, inject } from '@angular/core';
import { AuthService } from '../../core/auth/auth.service';
import { AppCardComponent } from '../../shared/components/app-card/app-card.component';
import { RoleBadgeComponent } from '../../shared/components/role-badge/role-badge.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [AppCardComponent, RoleBadgeComponent],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
})
export class DashboardComponent {
  readonly auth = inject(AuthService);

  readonly accessibleApps = computed(() => {
    this.auth.authVersion();
    return this.auth.getAccessibleApplications();
  });
  readonly lockedApps = computed(() => {
    this.auth.authVersion();
    return this.auth.getLockedApplications();
  });
  readonly roleLabels = computed(() => {
    this.auth.authVersion();
    return this.auth.getRoleLabels();
  });

  readonly metierApps = computed(() =>
    this.accessibleApps().filter((a) => a.category === 'metier')
  );
  readonly adminApps = computed(() =>
    this.accessibleApps().filter((a) => a.category === 'admin')
  );
}
