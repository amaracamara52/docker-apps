import { NgModule } from "@angular/core";
import { RouterModule, Routes } from '@angular/router';
import { BonSortieComponent } from "./bon-sortie/bon-sortie.component";
import { DeclarationFormComponent } from "./segment-generale/declaration/declaration-form/declaration-form.component";
import { DeclarationListComponent } from "./segment-generale/declaration/declaration-list/declaration-list.component";
import { ConteneurComponent } from "./segment-generale/declaration/conteneur/conteneur.component";
import { AffectationConteneurComponent } from "./segment-generale/declaration/affectation-conteneur/affectation-conteneur.component";
import { IndexQrCodeComponent } from "./segment-generale/declaration/index-qr-code/index-qr-code.component";
import { QrcodeScannerTwoComponent } from "./segment-generale/declaration/qrcode-scanner-two/qrcode-scanner-two.component";
import { ResultatScannerComponent } from "./segment-generale/declaration/resultat-scanner/resultat-scanner.component";
import { ListeAppurementComponent } from "./segment-generale/declaration/liste-appurement/liste-appurement.component";
import { UtilisateurListComponent } from "./utilisateur/utilisateur-list/utilisateur-list.component";
import { StatistiqueComponent } from "./statistique/statistique.component";
import { ChangePasswordComponent } from '../account/change-password/change-password.component';
import { DestinationsConteneursComponent } from '../pages/dashboards/destinations-conteneurs/destinations-conteneurs.component';
import { StatistiqueDouaneComponent } from '../schedule-parc/statistique-douane/statistique-douane.component';
const routes: Routes = [
  {
    path: "appurement/:reference",
    component: AffectationConteneurComponent
  },
  {
    path: "appurement",
    component: ListeAppurementComponent
  },
  {
    path: "resultat/:reference",
    component: ResultatScannerComponent
  },
 {
    path: 'change-password',
    component: ChangePasswordComponent
  },


  {
    path: "scanner",
    component: QrcodeScannerTwoComponent
  },
  
  {
    path: "segment-general-form",
    component: DeclarationFormComponent
  },
  {
    path: "segment-general",
    component: DeclarationListComponent
  },
  {
    path: "utilisateur",
    component: UtilisateurListComponent
  },
  {
    path: "stats",
    component: StatistiqueComponent
  },
  {
      path: "destination",
      component: DestinationsConteneursComponent
    },
    {
      path: "statistiques",
      component: StatistiqueDouaneComponent
    }

];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class ScheduleParcRoutingModule { }