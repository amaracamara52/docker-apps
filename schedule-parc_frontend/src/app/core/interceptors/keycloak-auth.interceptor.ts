import { Injectable } from '@angular/core';
import {
  HTTP_INTERCEPTORS,
  HttpEvent,
  HttpHandler,
  HttpInterceptor,
  HttpRequest,
} from '@angular/common/http';
import { Observable, from } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { KeycloakService } from 'keycloak-angular';
import { environment } from '../../../environments/environment';

@Injectable()
export class KeycloakAuthInterceptor implements HttpInterceptor {
  constructor(private keycloak: KeycloakService) {}

  intercept(req: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    const apiBase = environment.apiUrl || environment.defaultauth;
    if (apiBase && !req.url.startsWith(apiBase)) {
      return next.handle(req);
    }

    return from(this.keycloak.getToken()).pipe(
      switchMap((token) => {
        if (!token) {
          return next.handle(req);
        }
        return next.handle(
          req.clone({
            setHeaders: { Authorization: `Bearer ${token}` },
          })
        );
      })
    );
  }
}

export const keycloakInterceptorProviders = [
  { provide: HTTP_INTERCEPTORS, useClass: KeycloakAuthInterceptor, multi: true },
];
