import { Component, OnInit } from '@angular/core'
import { Container, DashboardStats, Program } from 'src/models/Container';
import { ContainerService } from 'src/services/container.service';



@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})

/**
 * Ecommerce Component
 */
export class DashboardComponent implements OnInit {

  stats: DashboardStats = {
    pendingContainers: 0,
    completedContainers: 0,
    purgedContainers: 0,
    notPurgedContainers: 0,
    totalContainers: 0
  };
  
  topPrograms: Program[] = [];
  pendingContainers: Container[] = [];
  completedContainers: Container[] = [];
  loading = true;
  
  constructor(private containerService: ContainerService) { }

  ngOnInit(): void {
    this.loadDashboardData();
  }

  loadDashboardData(): void {
    this.loading = true;
    
    // Récupérer les statistiques
    this.containerService.getDashboardStats().subscribe(stats => {
      this.stats = stats;
    });
    
    // Récupérer les 50 premiers programmes
    this.containerService.getTopPrograms(50).subscribe(programs => {
      this.topPrograms = programs;
    });
    
    // Récupérer les conteneurs en attente
    this.containerService.getPendingContainers().subscribe(containers => {
      this.pendingContainers = containers.slice(0, 10); // Afficher les 10 premiers
      this.loading = false;
    });
    
    // Récupérer les conteneurs complétés
    this.containerService.getCompletedContainers().subscribe(containers => {
      this.completedContainers = containers.slice(0, 10); // Afficher les 10 premiers
    });
  }

  // Formater la date pour l'affichage
  formatDate(date: Date | undefined): string {
    if (!date) return 'N/A';
    return new Date(date).toLocaleDateString('fr-FR');
  }
}
