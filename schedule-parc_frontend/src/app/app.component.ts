import { Component, OnInit } from '@angular/core';
import { capturePortalEntryFromUrl } from './core/config/keycloak.config';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent implements OnInit {
  title = 'SYREV';

  ngOnInit(): void {
    capturePortalEntryFromUrl();
  }
}
