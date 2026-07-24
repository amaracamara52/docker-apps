import { CUSTOM_ELEMENTS_SCHEMA, NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  NgbToastModule
} from '@ng-bootstrap/ng-bootstrap';
import { NgbPaginationModule, NgbTypeaheadModule, NgbDropdownModule, NgbNavModule, NgbTooltipModule } from '@ng-bootstrap/ng-bootstrap';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

// Feather Icon
import { FeatherModule } from 'angular-feather';
import { allIcons } from 'angular-feather/icons';
import { CountUpModule } from 'ngx-countup';
import { LeafletModule } from '@asymmetrik/ngx-leaflet';
import { SimplebarAngularModule } from 'simplebar-angular';
// Apex Chart Package
import { NgApexchartsModule } from 'ng-apexcharts';
// Swiper Slider
import { SlickCarouselModule } from 'ngx-slick-carousel';

// Flat Picker
import { FlatpickrModule } from 'angularx-flatpickr';


//Module
import { DashboardsRoutingModule } from "./dashboards-routing.module";
import { SharedModule } from '../../shared/shared.module';
import { ConteneurStatsComponent } from './dashboard/conteneur-stats/conteneur-stats.component';
import { TruckAnimationComponent } from './dashboard/truck-animation/truck-animation.component';
import { DashDgComponent } from './dashboard/dash-dg/dash-dg.component';
import { EvolutionGraphiqueComponent } from '../dashboards/evolution-graphique/evolution-graphique.component';
import { DestinationsConteneursComponent } from '../dashboards/destinations-conteneurs/destinations-conteneurs.component';



@NgModule({
  declarations: [
  
   
  
    ConteneurStatsComponent,
    TruckAnimationComponent,
    DashDgComponent,
    EvolutionGraphiqueComponent, // NOUVEAU
    DestinationsConteneursComponent // NOUVEAU
  ],
  imports: [
    CommonModule,
    NgbToastModule,
    FeatherModule.pick(allIcons),
    CountUpModule,
    LeafletModule,
    NgbDropdownModule,
    NgbNavModule,
    SimplebarAngularModule,
    NgApexchartsModule,
    SlickCarouselModule,
    FlatpickrModule.forRoot(),
    DashboardsRoutingModule,
    SharedModule,
    NgbPaginationModule,
    NgbTypeaheadModule,
    FormsModule,
    ReactiveFormsModule,
    NgbTooltipModule,
    NgApexchartsModule
  ],
  schemas:[CUSTOM_ELEMENTS_SCHEMA]
})
export class DashboardsModule { }
