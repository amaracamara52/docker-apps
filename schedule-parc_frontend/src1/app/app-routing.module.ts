import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { LayoutComponent } from './layouts/layout.component';

// Auth
import { AuthGuard } from './core/guards/auth.guard';

const routes: Routes = [
  { path: '', component: LayoutComponent, loadChildren: () => import('./pages/pages.module').then(m => m.PagesModule), canActivate: [AuthGuard] },
  { path: 'douane', component: LayoutComponent, loadChildren: () => import('./douane-payment/douane-payment.module').then(m => m.DouanePaymentModule), canActivate: [AuthGuard] },
  { path: 'douane', component: LayoutComponent, loadChildren: () => import('./schedule-parc/schedule-parc.module').then(m => m.ScheduleParcModule), canActivate: [AuthGuard] },
  { path: 'auth', loadChildren: () => import('./account/account.module').then(m => m.AccountModule)  },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
