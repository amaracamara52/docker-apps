import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export function roleGuard(...roles: string[]): CanActivateFn {
  return () => {
    const auth = inject(AuthService);
    const router = inject(Router);

    if (auth.hasAnyRole('SUPER_ADMIN', ...roles)) {
      return true;
    }
    return router.createUrlTree(['/acces-refuse']);
  };
}
