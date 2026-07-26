import { HttpClient } from '@angular/common/http';
import { TranslateLoader } from '@ngx-translate/core';
import { Observable, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';

/** Préfixe assets tenant compte du base href (/syrev/). */
export function getSyrevI18nPrefix(): string {
  if (typeof document !== 'undefined') {
    const base = document.querySelector('base')?.getAttribute('href') ?? '/';
    const normalized = base.endsWith('/') ? base : `${base}/`;
    return `${normalized}assets/i18n/`;
  }
  return '/syrev/assets/i18n/';
}

/**
 * Charge les fichiers i18n — ne propage pas d'erreur si nginx renvoie du HTML (SPA fallback).
 */
export class SyrevTranslateLoader implements TranslateLoader {
  constructor(
    private readonly http: HttpClient,
    private readonly prefix: string = getSyrevI18nPrefix(),
    private readonly suffix = '.json'
  ) {}

  getTranslation(lang: string): Observable<Record<string, unknown>> {
    const url = `${this.prefix}${lang}${this.suffix}`;
    return this.http.get(url, { responseType: 'text' }).pipe(
      map((body) => this.parseTranslationBody(body)),
      catchError((err) => {
        console.warn('[SYREV i18n] Fichier indisponible, traductions vides:', url, err?.status ?? err);
        return of({});
      })
    );
  }

  private parseTranslationBody(body: string): Record<string, unknown> {
    const trimmed = (body ?? '').trim();
    if (!trimmed.startsWith('{') && !trimmed.startsWith('[')) {
      console.warn('[SYREV i18n] Réponse non-JSON (souvent index.html) — traductions vides');
      return {};
    }
    try {
      return JSON.parse(trimmed) as Record<string, unknown>;
    } catch {
      console.warn('[SYREV i18n] JSON invalide — traductions vides');
      return {};
    }
  }
}

export function createSyrevTranslateLoader(http: HttpClient): TranslateLoader {
  return new SyrevTranslateLoader(http);
}
