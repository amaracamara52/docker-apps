import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { AppComponent } from './app/app.component';
import { ensureCryptoSubtleForPkce } from './app/core/polyfills/crypto-subtle-pkce.polyfill';

ensureCryptoSubtleForPkce();

bootstrapApplication(AppComponent, appConfig)
  .catch((err) => console.error(err));
