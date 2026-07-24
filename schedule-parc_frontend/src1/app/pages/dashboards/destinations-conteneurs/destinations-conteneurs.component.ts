// destinations-conteneurs.component.ts
import { Component, Input, OnChanges, SimpleChanges, OnInit } from '@angular/core';

interface StatistiqueDestination {
  destination: string;
  total: number;
  sortis: number;
  enAttente: number;
  tauxSortie: number;
}

@Component({
  selector: 'app-destinations-conteneurs',  // ✅ Doit correspondre au HTML
  templateUrl: './destinations-conteneurs.component.html',
  styleUrls: ['./destinations-conteneurs.component.scss']
})
export class DestinationsConteneursComponent implements OnInit, OnChanges {
  
  @Input() statistiquesDestinations: StatistiqueDestination[] = [];
  @Input() isLoading: boolean = false;
  @Input() showSection: boolean = false;

  // Propriétés pour la pagination
  destinationsCurrentPage = 1;
  destinationsItemsPerPage = 10;
  destinationsTotalPages = 0;

  // Propriété pour utiliser Math dans le template
  Math = Math;

  ngOnInit(): void {
    this.loadPaginationPreferences();
    this.calculateDestinationsTotalPages();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['statistiquesDestinations']) {
      this.calculateDestinationsTotalPages();
    }
  }

  /**
   * Calcule le nombre total de pages pour les destinations
   */
  calculateDestinationsTotalPages(): void {
    if (this.statistiquesDestinations.length > 0) {
      this.destinationsTotalPages = Math.ceil(this.statistiquesDestinations.length / this.destinationsItemsPerPage);
    } else {
      this.destinationsTotalPages = 0;
    }
  }

  /**
   * Obtient les destinations pour la page courante
   */
  getPaginatedDestinations(): StatistiqueDestination[] {
    if (!this.statistiquesDestinations || this.statistiquesDestinations.length === 0) {
      return [];
    }

    const startIndex = (this.destinationsCurrentPage - 1) * this.destinationsItemsPerPage;
    const endIndex = startIndex + this.destinationsItemsPerPage;
    
    return this.statistiquesDestinations.slice(startIndex, endIndex);
  }

  /**
   * Navigation vers la page suivante des destinations
   */
  nextDestinationsPage(): void {
    if (this.destinationsCurrentPage < this.destinationsTotalPages) {
      this.destinationsCurrentPage++;
    }
  }

  /**
   * Navigation vers la page précédente des destinations
   */
  previousDestinationsPage(): void {
    if (this.destinationsCurrentPage > 1) {
      this.destinationsCurrentPage--;
    }
  }

  /**
   * Aller à une page spécifique
   */
  goToDestinationsPage(page: number): void {
    if (page >= 1 && page <= this.destinationsTotalPages) {
      this.destinationsCurrentPage = page;
    }
  }

  /**
   * Obtenir les numéros de pages à afficher
   */
  getDestinationsPageNumbers(): number[] {
    const pages = [];
    const maxPagesToShow = 3;
    
    let startPage = Math.max(1, this.destinationsCurrentPage - 1);
    let endPage = Math.min(this.destinationsTotalPages, startPage + maxPagesToShow - 1);
    
    if (endPage - startPage + 1 < maxPagesToShow) {
      startPage = Math.max(1, endPage - maxPagesToShow + 1);
    }
    
    for (let i = startPage; i <= endPage; i++) {
      pages.push(i);
    }
    
    return pages;
  }

  /**
   * Gère le changement de taille de page
   */
  onDestinationsPageSizeChange(newSize: number): void {
    this.destinationsItemsPerPage = newSize;
    this.destinationsCurrentPage = 1;
    this.calculateDestinationsTotalPages();
    this.saveDestinationsPaginationPreference();
  }

  /**
   * Sauvegarde les préférences de pagination
   */
  saveDestinationsPaginationPreference(): void {
    localStorage.setItem('destinationsPaginationSize', this.destinationsItemsPerPage.toString());
  }

  /**
   * Charge les préférences de pagination
   */
  loadPaginationPreferences(): void {
    const savedSize = localStorage.getItem('destinationsPaginationSize');
    if (savedSize) {
      this.destinationsItemsPerPage = parseInt(savedSize);
    } else {
      this.destinationsItemsPerPage = 10;
    }
  }

  /**
   * MÉTHODES UTILITAIRES POUR LES DESTINATIONS
   */

  getTotalConteneursDestinations(): number {
    return this.statistiquesDestinations.reduce((total, dest) => total + (dest.total || 0), 0);
  }

  getTotalSortisDestinations(): number {
    if (!this.statistiquesDestinations || this.statistiquesDestinations.length === 0) {
      return 0;
    }
    return this.statistiquesDestinations.reduce((total, dest) => total + (dest.sortis || 0), 0);
  }

  getTotalEnAttenteDestinations(): number {
    if (!this.statistiquesDestinations || this.statistiquesDestinations.length === 0) {
      return 0;
    }
    return this.statistiquesDestinations.reduce((total, dest) => total + (dest.enAttente || 0), 0);
  }

  getTauxSortieGlobalDestinations(): number {
    const totalConteneurs = this.getTotalConteneursDestinations();
    const totalSortis = this.statistiquesDestinations.reduce((total, dest) => total + (dest.sortis || 0), 0);
    
    return totalConteneurs > 0 ? Math.round((totalSortis / totalConteneurs) * 100 * 100) / 100 : 0;
  }

  getMeilleureDestination(): StatistiqueDestination | null {
    if (this.statistiquesDestinations.length === 0) return null;
    
    return this.statistiquesDestinations.reduce((best, current) => {
      return (current.tauxSortie || 0) > (best.tauxSortie || 0) ? current : best;
    });
  }

  getDestinationMaxAttente(): StatistiqueDestination | null {
    if (this.statistiquesDestinations.length === 0) return null;
    
    return this.statistiquesDestinations.reduce((max, current) => {
      return (current.enAttente || 0) > (max.enAttente || 0) ? current : max;
    });
  }

  getTauxSortieClass(tauxSortie: number): string {
    if (tauxSortie >= 80) return 'bg-success';
    if (tauxSortie >= 50) return 'bg-warning';
    return 'bg-danger';
  }

  getPerformanceLabel(tauxSortie: number): string {
    if (tauxSortie >= 90) {
      return 'Excellent';
    } else if (tauxSortie >= 80) {
      return 'Très Bon';
    } else if (tauxSortie >= 70) {
      return 'Bon';
    } else if (tauxSortie >= 50) {
      return 'Moyen';
    } else if (tauxSortie >= 30) {
      return 'Faible';
    } else {
      return 'Très Faible';
    }
  }

  /**
   * MÉTHODES POUR LES GRAPHIQUES
   */

  getDonutChartData(): any[] {
    if (!this.statistiquesDestinations || this.statistiquesDestinations.length === 0) {
      return [];
    }

    const total = this.getTotalConteneursDestinations();
    let currentAngle = 0;
    const centerX = 150;
    const centerY = 150;
    const outerRadius = 90;
    const innerRadius = 60;

    return this.statistiquesDestinations.map((dest, index) => {
      const percentage = (dest.total / total) * 100;
      const angle = (dest.total / total) * 360;
      
      const startAngle = (currentAngle * Math.PI) / 180;
      const endAngle = ((currentAngle + angle) * Math.PI) / 180;
      
      const x1 = centerX + outerRadius * Math.cos(startAngle);
      const y1 = centerY + outerRadius * Math.sin(startAngle);
      const x2 = centerX + outerRadius * Math.cos(endAngle);
      const y2 = centerY + outerRadius * Math.sin(endAngle);
      
      const x3 = centerX + innerRadius * Math.cos(endAngle);
      const y3 = centerY + innerRadius * Math.sin(endAngle);
      const x4 = centerX + innerRadius * Math.cos(startAngle);
      const y4 = centerY + innerRadius * Math.sin(startAngle);
      
      const largeArcFlag = angle > 180 ? 1 : 0;
      
      const path = [
        `M ${x1} ${y1}`,
        `A ${outerRadius} ${outerRadius} 0 ${largeArcFlag} 1 ${x2} ${y2}`,
        `L ${x3} ${y3}`,
        `A ${innerRadius} ${innerRadius} 0 ${largeArcFlag} 0 ${x4} ${y4}`,
        'Z'
      ].join(' ');
      
      currentAngle += angle;
      
      return {
        destination: dest.destination,
        total: dest.total,
        percentage: Math.round(percentage * 10) / 10,
        path: path,
        color: this.getDestinationColor(index)
      };
    });
  }

  getDestinationColor(index: number): string {
    const colors = [
      '#28a745', '#007bff', '#ffc107', '#dc3545', '#6c757d',
      '#17a2b8', '#6f42c1', '#fd7e14', '#e83e8c', '#20c997'
    ];
    return colors[index % colors.length];
  }

  getDestinationPercentage(destinationTotal: number): number {
    const total = this.getTotalConteneursDestinations();
    if (total === 0) return 0;
    return Math.round((destinationTotal / total) * 100 * 10) / 10;
  }

  /**
   * Fonction de tracking pour *ngFor
   */
  trackByDestination(index: number, destination: StatistiqueDestination): string {
    return destination.destination || index.toString();
  }
}