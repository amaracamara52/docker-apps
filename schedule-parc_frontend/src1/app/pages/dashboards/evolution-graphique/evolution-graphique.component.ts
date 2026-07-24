// evolution-graphique.component.ts
import { Component, Input, OnChanges, SimpleChanges, OnInit, ChangeDetectionStrategy, ChangeDetectorRef } from '@angular/core';

interface EvolutionJournaliere {
  date: Date;
  dateFormatee: string;
  nomJour: string;
  conteneursSortis: number;
  colisTotal: number;
  declarationsTraitees: number;
}

interface ConfigurationGraphique {
  type: 'day' | 'week' | 'month';
  labelFormat: string;
  tooltipFormat: string;
  maxPoints: number;
  titre: string;
}

@Component({
  selector: 'app-evolution-graphique',  // ✅ Doit correspondre au HTML
  templateUrl: './evolution-graphique.component.html',
  styleUrls: ['./evolution-graphique.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})

export class EvolutionGraphiqueComponent implements OnInit, OnChanges {
  
  @Input() evolutionJournaliere: EvolutionJournaliere[] = [];
  @Input() configurationGraphique: ConfigurationGraphique = {
    type: 'day',
    labelFormat: 'EEEE',
    tooltipFormat: 'EEEE dd MMMM yyyy',
    maxPoints: 7,
    titre: 'Évolution des 7 derniers jours'
  };
  @Input() isLoading: boolean = false;

  // Propriétés locales pour le graphique
  chartData: any = null;
  chartBars: Array<{ label: string; conteneurs: number; details: any; dateComplete: string | null }> = [];
  maxValueInPeriod: number = 10;
  totalWeekContainers: number = 0;
  maxHeight = 250;
  minHeightActive = 20;
  minHeightZero = 8;

  constructor(private cdr: ChangeDetectorRef) {}

  ngOnInit(): void {
    this.generateChartData();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['evolutionJournaliere'] || changes['configurationGraphique']) {
      this.generateChartData();
    }
  }

  /**
   * Génère les données du graphique
   */
  generateChartData(): void {
    if (!this.evolutionJournaliere || this.evolutionJournaliere.length === 0) {
      this.chartData = this.generateFallbackChartData();
      this.recomputeDerived();
      return;
    }

    const labels = this.evolutionJournaliere.map(item => {
      if (this.configurationGraphique?.labelFormat === 'dd/MM') {
        const dateParts = item.dateFormatee.split('-');
        return `${dateParts[2]}/${dateParts[1]}`;
      } else {
        return item.nomJour ? item.nomJour.substring(0, 3) : 'N/A';
      }
    });

    const conteneurs = this.evolutionJournaliere.map(item => item.conteneursSortis || 0);

    this.chartData = {
      labels,
      conteneurs,
      titre: this.configurationGraphique?.titre || 'Évolution des sorties',
      totalPoints: this.evolutionJournaliere.length,
      evolution: this.evolutionJournaliere
    };
    this.recomputeDerived();
    this.cdr.markForCheck();
  }

  /**
   * Génère des données de fallback
   */
  generateFallbackChartData(): any {
    return {
      labels: ['Lun', 'Mar', 'Mer', 'Jeu', 'Ven', 'Sam', 'Dim'],
      conteneurs: [0, 0, 0, 0, 0, 0, 0],
      titre: 'Évolution des 7 derniers jours',
      totalPoints: 7,
      evolution: []
    };
  }

  /**
   * Obtient les barres du graphique
   */
  private recomputeDerived(): void {
    if (!this.chartData) {
      this.chartBars = [];
      this.maxValueInPeriod = 10;
      this.totalWeekContainers = 0;
      return;
    }
    this.chartBars = this.chartData.labels.map((label: string, index: number) => ({
      label: label,
      conteneurs: this.chartData.conteneurs[index] || 0,
      details: this.chartData.evolution ? this.chartData.evolution[index] : null,
      dateComplete: this.chartData.evolution ? this.chartData.evolution[index]?.dateFormatee : null
    }));
    const values = (this.evolutionJournaliere || []).map(jour => jour.conteneursSortis || 0);
    const max = values.length ? Math.max(...values) : 0;
    this.maxValueInPeriod = max > 0 ? max : 10;
    this.totalWeekContainers = (this.evolutionJournaliere || []).reduce((sum, jour) => sum + (jour.conteneursSortis || 0), 0);
  }

  /**
   * Calcule la hauteur d'une barre
   */
  getBarHeight(value: number): number {
    if (!value || value === 0) {
      return this.minHeightZero;
    }

    const maxConteneurs = this.maxValueInPeriod;
    const ratio = maxConteneurs > 0 ? value / maxConteneurs : 0;
    const calculatedHeight = this.minHeightActive + (ratio * (this.maxHeight - this.minHeightActive));
    
    return Math.max(this.minHeightActive, Math.min(this.maxHeight, calculatedHeight));
  }

  /**
   * Obtient la valeur maximale de la période
   */
  // maxValueInPeriod is precomputed in recomputeDerived

  /**
   * Calcule le total des conteneurs
   */
  // totalWeekContainers is precomputed in recomputeDerived

  /**
   * Obtient le style d'une barre
   */
  getBarStyle(value: number): any {
    const baseStyle = {
      width: '30px',
      borderRadius: '4px',
      minHeight: '2px',
      position: 'relative',
      transition: 'all 0.3s ease'
    };
    
    if (value === 0) {
      return {
        ...baseStyle,
        background: 'linear-gradient(135deg, #e9ecef, #ced4da)',
        opacity: 0.5
      };
    } else {
      return {
        ...baseStyle,
        background: 'linear-gradient(135deg, #007bff, #0056b3)'
      };
    }
  }

  trackByLabel(index: number, bar: { label: string }): string {
    return bar.label;
  }
}