import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

// Component pages
import { DashboardComponent } from "./dashboards/dashboard/dashboard.component";
import { ConteneurStatsComponent } from './dashboards/dashboard/conteneur-stats/conteneur-stats.component';
import { DashDgComponent } from './dashboards/dashboard/dash-dg/dash-dg.component';
import { ProfileComponent } from './profile/profile.component';

const routes: Routes = [
    {
        path: "",
        component: DashDgComponent,
         
    },
    {
      path: "dashboard-dg",
      component: DashDgComponent
    },
    {
      path: '', loadChildren: () => import('./dashboards/dashboards.module').then(m => m.DashboardsModule)
    },
    {
      path: 'profile',
      component: ProfileComponent
    },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class PagesRoutingModule { }
