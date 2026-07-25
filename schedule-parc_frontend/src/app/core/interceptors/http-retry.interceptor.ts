import { Injectable } from '@angular/core';
import {
  HTTP_INTERCEPTORS,
  HttpErrorResponse,
  HttpEvent,
  HttpHandler,
  HttpInterceptor,
  HttpRequest,
} from '@angular/common/http';
import { Observable, throwError, timer } from 'rxjs';
import { catchError, mergeMap, timeout } from 'rxjs/operators';
import { environment } from '../../../environments/environment';

const REQUEST_TIMEOUT_MS = 45_000;
const MAX_RETRIES = 3;
const INITIAL_RETRY_DELAY_MS = 1_000;

@Injectable()
export class HttpRetryInterceptor implements HttpInterceptor {
  intercept(req: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    const apiBase = environment.apiUrl || environment.defaultauth;
    if (apiBase && !req.url.startsWith(apiBase)) {
      return next.handle(req).pipe(timeout(REQUEST_TIMEOUT_MS));
    }

    return next.handle(req).pipe(
      timeout(REQUEST_TIMEOUT_MS),
      catchError((error: HttpErrorResponse) => this.retry(req, next, error, 0))
    );
  }

  private retry(
    req: HttpRequest<unknown>,
    next: HttpHandler,
    error: HttpErrorResponse,
    attempt: number
  ): Observable<HttpEvent<unknown>> {
    if (attempt >= MAX_RETRIES || !this.isRetryable(error)) {
      return throwError(() => error);
    }

    const delayMs = INITIAL_RETRY_DELAY_MS * Math.pow(2, attempt);
    return timer(delayMs).pipe(
      mergeMap(() =>
        next.handle(req).pipe(
          timeout(REQUEST_TIMEOUT_MS),
          catchError((retryError: HttpErrorResponse) =>
            this.retry(req, next, retryError, attempt + 1)
          )
        )
      )
    );
  }

  private isRetryable(error: HttpErrorResponse): boolean {
    return (
      error.status === 0 ||
      error.status === 408 ||
      error.status === 429 ||
      error.status === 502 ||
      error.status === 503 ||
      error.status === 504
    );
  }
}

export const httpRetryInterceptorProviders = [
  { provide: HTTP_INTERCEPTORS, useClass: HttpRetryInterceptor, multi: true },
];
