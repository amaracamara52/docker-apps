import { inject } from '@angular/core';
import { CanActivateFn } from '@angular/router';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = async () => {
  const auth = inject(AuthService);
  if (auth.isAuthenticated()) {
    await auth.ensureRolesLoaded();
    return true;
  }
  await auth.login();
  return false;
};
