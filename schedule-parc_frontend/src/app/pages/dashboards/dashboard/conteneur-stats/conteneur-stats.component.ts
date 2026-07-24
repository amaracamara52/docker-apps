import { Component } from '@angular/core';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { ChartDataset, ChartOptions, ChartType } from 'chart.js';
import { Container, CustomsCheck } from 'src/models/Dash';


@Component({
  selector: 'app-conteneur-stats',
  templateUrl: './conteneur-stats.component.html',
  styleUrl: './conteneur-stats.component.scss'
})
export class ConteneurStatsComponent {
  containers: Container[] = [];
  customsChecks: CustomsCheck[] = [];
  
  selectedContainer: Container | null = null;
  officerId: string = 'OFF-001';
  officerName: string = 'Pierre Lemoine';
  checkNotes: string = '';
  
  qrCodeVisible: boolean = false;
  scanningAnimation: boolean = false;
  
  constructor(
    private modalService: NgbModal
  ) { }

  ngOnInit(): void {
    // this.containerService.getContainers().subscribe(containers => {
    //   this.containers = containers.filter(c => c.status === 'processing' && !c.customsChecked);
    // });
    
    // this.containerService.getCustomsChecks().subscribe(checks => {
    //   this.customsChecks = checks;
    // });
  }

  // Méthode pour sélectionner un conteneur
  selectContainer(container: Container) {
    this.selectedContainer = container;
    this.qrCodeVisible = true;
    
    // Simuler l'animation de scan
    setTimeout(() => {
      this.scanningAnimation = true;
      setTimeout(() => {
        this.scanningAnimation = false;
      }, 2000);
    }, 500);
  }

  // Méthode pour ouvrir la modal de détails du conteneur
  openContainerDetails(content: any) {
    this.modalService.open(content, { centered: true });
  }

  // Méthode pour effectuer un contrôle douanier
  performCustomsCheck(approved: boolean) {
    if (!this.selectedContainer) return;
    
    // this.containerService.performCustomsCheck(
    //   this.selectedContainer.id,
    //   this.officerId,
    //   this.officerName,
    //   approved,
    //   this.checkNotes
    // );
    
    this.modalService.dismissAll();
    this.checkNotes = '';
    this.selectedContainer = null;
    this.qrCodeVisible = false;
  }

  // Générer un QR code pour un conteneur (simulation)
  getQRCodeUrl(containerId: string): string {
    // Dans une application réelle, utilisez une bibliothèque pour générer un QR code
    // Pour la démonstration, nous utilisons une image de placeholder
    return `/api/placeholder/150/150?text=${containerId}`;
  }
}
