import { bootstrapApplication } from '@angular/platform-browser';
import { installPkceCryptoPolyfill } from './app/core/config/pkce-crypto-polyfill';
import { appConfig } from './app/app.config';
import { AppComponent } from './app/app.component';

installPkceCryptoPolyfill();

bootstrapApplication(AppComponent, appConfig)
  .catch((err) => console.error(err));
