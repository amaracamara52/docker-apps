import { enableProdMode } from '@angular/core';
import { platformBrowserDynamic } from '@angular/platform-browser-dynamic';

import { installPkceCryptoPolyfill } from './app/core/config/pkce-crypto-polyfill';
import { AppModule } from './app/app.module';
import { environment } from './environments/environment';

installPkceCryptoPolyfill();

if (environment.production) {
  enableProdMode();
}

platformBrowserDynamic().bootstrapModule(AppModule)
  .catch(err => console.error(err));
