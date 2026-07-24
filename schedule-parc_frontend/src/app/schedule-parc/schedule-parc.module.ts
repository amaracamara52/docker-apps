import { NgModule } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { NgbDatepickerModule, NgbDropdownModule, NgbNavModule, NgbPaginationModule, NgbToastModule, NgbTooltipModule, NgbTypeaheadModule } from '@ng-bootstrap/ng-bootstrap';
import { FeatherModule } from 'angular-feather';
import { allIcons } from 'angular-feather/icons';
import { CountUpModule } from 'ngx-countup';
import { LeafletModule } from '@asymmetrik/ngx-leaflet';
import { SimplebarAngularModule } from 'simplebar-angular';
import { NgApexchartsModule } from 'ng-apexcharts';
import { SlickCarouselModule } from 'ngx-slick-carousel';
import { FlatpickrModule } from 'angularx-flatpickr';
import { SharedModule } from '../shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { BonSortieComponent } from './bon-sortie/bon-sortie.component';
import { ScheduleParcRoutingModule } from './schedule-parc-routing';
import { InfoDeclarationComponent } from './info-declaration/info-declaration.component';
import { InfoBonSortieComponent } from './info-bon-sortie/info-bon-sortie.component';
import { BonCompagnieComponent } from './bon-compagnie/bon-compagnie.component';
import { BonBolorerComponent } from './bon-bolorer/bon-bolorer.component';
import { DeclarationFormComponent } from './segment-generale/declaration/declaration-form/declaration-form.component';
import { DeclarationListComponent } from './segment-generale/declaration/declaration-list/declaration-list.component';
import { IndexBonComponent } from './segment-generale/declaration/index-bon/index-bon.component';
import { ConteneurComponent } from './segment-generale/declaration/conteneur/conteneur.component';
import { PdfDownloadComponent } from './segment-generale/declaration/pdf-download/pdf-download.component';
import { AffectationConteneurComponent } from './segment-generale/declaration/affectation-conteneur/affectation-conteneur.component';
import { RecuAffectationComponent } from './segment-generale/declaration/recu-affectation/recu-affectation.component';
import { QRCodeComponent } from 'angularx-qrcode';
import { NgxPrintModule } from 'ngx-print';
import { QrcodeScannerComponent } from './segment-generale/declaration/qrcode-scanner/qrcode-scanner.component';
import { ResultModalComponent } from './segment-generale/declaration/result-modal/result-modal.component';
import { IndexQrCodeComponent } from './segment-generale/declaration/index-qr-code/index-qr-code.component';
import { ZXingScannerModule } from '@zxing/ngx-scanner';
import { QrcodeScannerTwoComponent } from './segment-generale/declaration/qrcode-scanner-two/qrcode-scanner-two.component';
import { ResultatScannerComponent } from './segment-generale/declaration/resultat-scanner/resultat-scanner.component';
import { ListeAppurementComponent } from './segment-generale/declaration/liste-appurement/liste-appurement.component';
import { DetailContainerDeclarationComponent } from './segment-generale/declaration/detail-container-declaration/detail-container-declaration.component';
import { DetailContainerAppureComponent } from './segment-generale/declaration/detail-container-appure/detail-container-appure.component';
import { UtilisateurListComponent } from './utilisateur/utilisateur-list/utilisateur-list.component';
import { UtilisateurFormComponent } from './utilisateur/utilisateur-form/utilisateur-form.component';
import { StatistiqueComponent } from './statistique/statistique.component';
import { DestinationsConteneursComponent } from '../pages/dashboards/destinations-conteneurs/destinations-conteneurs.component';
import { StatistiqueDouaneComponent } from './statistique-douane/statistique-douane.component';
// ✅ AJOUT de l'import du composant ModificationChauffeur
import { ModificationChauffeurComponent } from './segment-generale/declaration/modification-chauffeur/modification-chauffeur.component';
import { ChangePasswordComponent } from '../account/change-password/change-password.component';

@NgModule({
  declarations: [
    BonSortieComponent,
    InfoDeclarationComponent,
    InfoBonSortieComponent,
    BonCompagnieComponent,
    BonBolorerComponent,
    DeclarationFormComponent,
    DeclarationListComponent,
    IndexBonComponent,
    ConteneurComponent,
    PdfDownloadComponent,
    AffectationConteneurComponent,
    RecuAffectationComponent,
    QrcodeScannerComponent,
    ResultModalComponent,
    IndexQrCodeComponent,
    QrcodeScannerTwoComponent,
    ResultatScannerComponent,
    ListeAppurementComponent,
    DetailContainerDeclarationComponent,
    DetailContainerAppureComponent,
    UtilisateurListComponent,
    UtilisateurFormComponent,
    StatistiqueComponent,
    ModificationChauffeurComponent ,
    ChangePasswordComponent,
    DestinationsConteneursComponent,
    StatistiqueDouaneComponent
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
        SharedModule,
        NgbPaginationModule,
        NgbTypeaheadModule,
        FormsModule,
        ReactiveFormsModule,
        NgbTooltipModule,
        ScheduleParcRoutingModule,
        NgbDatepickerModule,
        QRCodeComponent,
        NgxPrintModule,
        ZXingScannerModule
    
  ]
})
export class ScheduleParcModule {
  
}