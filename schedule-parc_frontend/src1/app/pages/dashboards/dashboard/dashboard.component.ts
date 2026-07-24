import { Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef } from '@angular/core'
import { Container, DashboardStats, Program } from 'src/models/Container';
import { ContainerService } from 'src/services/container.service';
import { forkJoin } from 'rxjs';



@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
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
  
  constructor(private containerService: ContainerService, private cdr: ChangeDetectorRef) { }

  ngOnInit(): void {
    this.loadDashboardData();
  }

  loadDashboardData(): void {
    this.loading = true;

    forkJoin({
      stats: this.containerService.getDashboardStats(),
      programs: this.containerService.getTopPrograms(50),
      pending: this.containerService.getPendingContainers(),
      completed: this.containerService.getCompletedContainers()
    }).subscribe(({ stats, programs, pending, completed }) => {
      this.stats = stats;
      this.topPrograms = programs;
      this.pendingContainers = (pending || []).slice(0, 10); // Afficher les 10 premiers
      this.completedContainers = (completed || []).slice(0, 10); // Afficher les 10 premiers
      this.loading = false;
      this.cdr.markForCheck();
    });
  }

  // Formater la date pour l'affichage
  formatDate(date: Date | undefined): string {
    if (!date) return 'N/A';
    return new Date(date).toLocaleDateString('fr-FR');
  }
}
