import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { LayoutComponent } from './layouts/layout.component';

import { AuthGuard } from './core/guards/auth.guard';
import { PortalEntryGuard } from './core/guards/portal-entry.guard';

const appGuards = [PortalEntryGuard, AuthGuard];

const routes: Routes = [
  { path: '', component: LayoutComponent, loadChildren: () => import('./pages/pages.module').then(m => m.PagesModule), canActivate: appGuards },
  { path: 'douane', component: LayoutComponent, loadChildren: () => import('./douane-payment/douane-payment.module').then(m => m.DouanePaymentModule), canActivate: appGuards },
  { path: 'douane', component: LayoutComponent, loadChildren: () => import('./schedule-parc/schedule-parc.module').then(m => m.ScheduleParcModule), canActivate: appGuards },
  { path: 'auth', loadChildren: () => import('./account/account.module').then(m => m.AccountModule)  },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
