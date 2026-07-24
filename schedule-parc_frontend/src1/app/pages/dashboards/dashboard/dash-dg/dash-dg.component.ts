// dash-dg.component.ts - Version optimisée
import { Component, OnInit, OnDestroy, ChangeDetectionStrategy, ChangeDetectorRef } from '@angular/core';
import { DashbordService } from 'src/services/dashbord.service';
import { debounceTime, distinctUntilChanged, Subject, takeUntil } from 'rxjs';

// Interfaces principales (gardées inchangées)
interface ConteneurDetail {
  uuid: string;
  numeroConteneur: string;
  refBonsortie: string;
  poidNet: number;
  typecolis: string;
  naturecolis: string;
  refmanifeste: string;
  status: boolean;
  mark_1: string;
  mark_2: string;
  titreTransport: string;
}

interface ConteneurSorti {
  uuid: string;
  reference: string;
  nomcompletDriver: string;
  phoneDriver: string;
  permitDriver: string;
  destination: string;
  commune: string;
  immarticulation: string;
  status: boolean;
  numero: string;
  referenceBolorer: string;
  referenceCompagnie: string;
  quittance: string;
  referenceDeclaration: string;
  compagnie: string;
  dateSortie?: string;
  detailAffectationConteneurDtos: ConteneurDetail[];
}

interface DashboardData {
  roleUtilisateur: string;
  codeDeclarantFiltre: string;
  dateDebut: string;
  dateFin: string;
  totalConteneursSortisAujourdhui: number;
  totalConteneursSortisSemaine: number;
  totalConteneursSortisMois: number;
  totalConteneursSortisTotal: number;
  totalConteneursEnAttente: number;
  listeConteneursSortis: {
    page: {
      size: number;
      totalElements: number;
      totalPages: number;
      pageNumber: number;
    };
    data: ConteneurSorti[];
  };
  titreTableauDeBord: string;
  messageContextuel: string;
  filtered: boolean;
}

interface EvolutionJournaliere {
  date: Date;
  dateFormatee: string;
  nomJour: string;
  conteneursSortis: number;
  colisTotal: number;
  declarationsTraitees: number;
}

@Component({
  selector: 'app-dash-dg',
  templateUrl: './dash-dg.component.html',
  styleUrl: './dash-dg.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class DashDgComponent implements OnInit, OnDestroy {
  dashboardData!: DashboardData;
  
  // Propriété pour utiliser Math dans le template
  Math = Math;
  
  // DONNÉES POUR LES COMPOSANTS ENFANTS
  evolutionJournaliere: EvolutionJournaliere[] = [];
  statistiquesDestinations: any[] = [];
  showDestinationsSection = false;
  statCards: Array<{ title: string; value: number; icon: string; color: string; description: string }> = [];

  // NOUVELLES PROPRIÉTÉS pour la gestion des modes
  private modeAffichage: 'defaut' | 'recherche' = 'defaut';
  private premiereConnexion = true;

  // CONFIGURATION du graphique
  configurationGraphique: {
    type: 'day' | 'week' | 'month';
    labelFormat: string;
    tooltipFormat: string;
    maxPoints: number;
    titre: string;
  } = {
    type: 'day',
    labelFormat: 'EEEE',
    tooltipFormat: 'EEEE dd MMMM yyyy',
    maxPoints: 7,
    titre: 'Évolution des 7 derniers jours'
  };

  // Critères de recherche
  searchCriteria = {
    searchKey: '',
    codeDeclarant: '',
    dateDebut: null as Date | null,
    dateFin: null as Date | null
  };
  
  // Propriétés pour le filtrage
  dateDebutString: string = '';
  dateFinString: string = '';
  codeDeclarantSearch: string = '';
  
  // Propriétés pour la pagination
  currentPage = 1;
  itemsPerPage = 20;
  goToPageNumber: number | null = null;

  // Propriétés pour les modals
  selectedConteneur: ConteneurSorti | null = null;
  selectedConteneurDetail: ConteneurDetail | null = null;
  selectedConteneurPhysical: any | null = null;
  showModal = false;
  showDetailModal = false;
  showPhysicalModal = false;

  // Propriétés pour l'état de chargement
  isLoading = false;
  isLoadingEvolution = false;
  isLoadingDestinations = false;
  error: string | null = null;

  // Subject pour la recherche avec debounce
  private searchSubject = new Subject<string>();
  private destroy$ = new Subject<void>();

  constructor(private dashboardService: DashbordService, private cdr: ChangeDetectorRef) {
    this.setDefaultDates();
  }

  ngOnInit(): void {
    console.log('🔄 Initialisation dashboard - Mode par défaut (7 derniers jours)');
    
    this.modeAffichage = 'defaut';
    this.premiereConnexion = true;
    
    // Synchroniser les critères de recherche
    this.syncSearchCriteria();
    this.setupSearch();
    
    // Chargements séparés pour optimiser les performances
    this.loadDashboardData();
    this.loadEvolutionDefaut();
  }

  ngOnDestroy(): void {
    this.searchSubject.complete();
    this.destroy$.next();
    this.destroy$.complete();
  }

  /**
   * SYNCHRONISATION DES CRITÈRES
   */
  private syncSearchCriteria(): void {
    this.searchCriteria.codeDeclarant = this.codeDeclarantSearch;
    this.searchCriteria.dateDebut = this.dateDebutString ? new Date(this.dateDebutString) : null;
    this.searchCriteria.dateFin = this.dateFinString ? new Date(this.dateFinString) : null;
  }

  /**
   * DATES PAR DÉFAUT
   */
  private setDefaultDates(): void {
    const today = new Date();
    const thirtyDaysAgo = new Date();
    thirtyDaysAgo.setDate(today.getDate() - 30);
    
    this.dateFinString = today.toISOString().split('T')[0];
    this.dateDebutString = thirtyDaysAgo.toISOString().split('T')[0];
  }

  /**
   * CONFIGURATION RECHERCHE
   */
  private setupSearch(): void {
    this.searchSubject
      .pipe(
        debounceTime(300),
        distinctUntilChanged(),
        takeUntil(this.destroy$)
      )
      .subscribe(() => {
        this.currentPage = 1;
        this.loadDashboardData();
      });
  }

  /**
   * CHARGEMENT ÉVOLUTION PAR DÉFAUT (7 derniers jours)
   */
  loadEvolutionDefaut(): void {
    console.log('📊 Chargement évolution par défaut - 7 derniers jours');
    this.modeAffichage = 'defaut';
    this.isLoadingEvolution = true;
    
    this.dashboardService.getEvolutionJournaliere(this.codeDeclarantSearch, 7)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data) => {
          console.log('✅ Évolution 7 jours reçue:', data);
          this.evolutionJournaliere = data || [];
          this.adapterGraphiqueDefaut();
          this.isLoadingEvolution = false;
        },
        error: (error) => {
          console.error('❌ Erreur évolution 7 jours:', error);
          this.evolutionJournaliere = this.generateDemoEvolutionData();
          this.adapterGraphiqueDefaut();
          this.isLoadingEvolution = false;
        }
      });
  }

  /**
   * CHARGEMENT ÉVOLUTION PÉRIODE RECHERCHE
   */
  loadEvolutionRecherche(): void {
    console.log('🔍 Chargement évolution période de recherche');
    this.modeAffichage = 'recherche';
    this.premiereConnexion = false;
    this.isLoadingEvolution = true;
    
    const dateDebut = this.dateDebutString;
    const dateFin = this.dateFinString;
    const codeDeclarant = this.codeDeclarantSearch;
    
    if (!dateDebut || !dateFin) {
      console.error('❌ Dates invalides:', { dateDebut, dateFin });
      this.isLoadingEvolution = false;
      return;
    }
    
    const debut = new Date(dateDebut);
    const fin = new Date(dateFin);
    const nombreJours = Math.ceil((fin.getTime() - debut.getTime()) / (1000 * 60 * 60 * 24)) + 1;
    
    this.dashboardService.getEvolutionPeriode(dateDebut, dateFin, codeDeclarant)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data) => {
          console.log('✅ Évolution période reçue:', data?.length, 'jours');
          this.evolutionJournaliere = data || [];
          this.adapterGraphiqueSelonPeriode(nombreJours);
          this.isLoadingEvolution = false;
        },
        error: (error) => {
          console.error('❌ Erreur évolution période:', error);
          this.evolutionJournaliere = [];
          this.adapterGraphiqueSelonPeriode(nombreJours);
          this.isLoadingEvolution = false;
        }
      });
  }

  /**
   * ADAPTATION GRAPHIQUE
   */
  private adapterGraphiqueDefaut(): void {
    this.configurationGraphique = {
      type: 'day',
      labelFormat: 'EEEE',
      tooltipFormat: 'EEEE dd MMMM yyyy',
      maxPoints: 7,
      titre: 'Évolution des 7 derniers jours'
    };
  }

  private adapterGraphiqueSelonPeriode(nombreJours: number): void {
    if (nombreJours <= 7) {
      this.configurationGraphique = {
        type: 'day',
        labelFormat: 'EEEE',
        tooltipFormat: 'EEEE dd MMMM yyyy',
        maxPoints: 7,
        titre: `Évolution sur ${nombreJours} jour(s)`
      };
    } else if (nombreJours <= 31) {
      this.configurationGraphique = {
        type: 'day',
        labelFormat: 'dd/MM',
        tooltipFormat: 'EEEE dd MMMM yyyy',
        maxPoints: 31,
        titre: `Évolution sur ${nombreJours} jours`
      };
    } else {
      this.configurationGraphique = {
        type: 'week',
        labelFormat: 'SEMAINE',
        tooltipFormat: 'Semaine du dd MMMM yyyy',
        maxPoints: 52,
        titre: `Évolution sur ${Math.ceil(nombreJours/7)} semaines`
      };
    }
  }

  private computeStatCards(): void {
    if (!this.dashboardData) {
      this.statCards = [];
      return;
    }
    this.statCards = [
      {
        title: "Aujourd'hui",
        value: this.dashboardData.totalConteneursSortisAujourdhui || 0,
        icon: "fas fa-calendar-day",
        color: "primary",
        description: "Conteneurs sortis"
      },
      {
        title: "Cette semaine",
        value: this.dashboardData.totalConteneursSortisSemaine || 0,
        icon: "fas fa-calendar-week",
        color: "success",
        description: "Conteneurs sortis"
      },
      {
        title: "Ce mois",
        value: this.dashboardData.totalConteneursSortisMois || 0,
        icon: "fas fa-calendar-alt",
        color: "info",
        description: "Conteneurs sortis"
      },
      {
        title: "Total sortis",
        value: this.dashboardData.totalConteneursSortisTotal || 0,
        icon: "fas fa-shipping-fast",
        color: "success",
        description: "Conteneurs sortis"
      },
      {
        title: "En attente",
        value: this.dashboardData.totalConteneursEnAttente || 0,
        icon: "fas fa-clock",
        color: "warning",
        description: "Conteneurs"
      }
    ];
  }

  /**
   * CHARGEMENT DONNÉES DASHBOARD
   */
  loadDashboardData(): void {
    this.isLoading = true;
    this.error = null;

    console.log('Chargement des données avec paramètres:', {
      page: this.currentPage - 1,
      size: this.itemsPerPage,
      codeDeclarant: this.codeDeclarantSearch,
      dateDebut: this.dateDebutString,
      dateFin: this.dateFinString
    });

    this.dashboardService.dashboard(
      this.currentPage - 1,
      this.itemsPerPage,
      this.codeDeclarantSearch,
      this.dateDebutString,
      this.dateFinString
    ).subscribe({
      next: (response: any) => {
        this.dashboardData = response;
        this.isLoading = false;
        console.log('Données du dashboard chargées:', this.dashboardData);
        
        // Vérifier les destinations après chargement
        this.checkIfDGUser();
        this.loadDestinationDataFromDashboard();
        this.computeStatCards();
        this.cdr.markForCheck();
      },
      error: (err: any) => {
        this.error = err.message || 'Erreur lors du chargement des données';
        this.isLoading = false;
        console.error('Erreur lors du chargement:', err);
      }
    });
  }

  /**
   * GESTION DESTINATIONS
   */
  private checkIfDGUser(): void {
    if (this.dashboardData?.roleUtilisateur === 'DG') {
      this.showDestinationsSection = true;
      console.log('👤 Section destinations activée pour DG');
    } else {
      this.showDestinationsSection = false;
      console.log('👤 Section destinations désactivée (non-DG)');
    }
  }

  loadDestinationDataFromDashboard(): void {
    if (!this.showDestinationsSection || !this.dashboardData) {
      return;
    }

    
    console.log('🗺️ Extraction des données destinations du dashboard...');
    this.isLoadingDestinations = true;

    try {
      const destinationsData = this.dashboardService.extractDestinationsFromDashboard(this.dashboardData);
      
      if (destinationsData.statistiquesCompletes.length > 0) {
        this.statistiquesDestinations = destinationsData.statistiquesCompletes;
      } else {
        console.log('⚠️ Pas de données destinations, utilisation des données mock');
        //const mockData = this.dashboardService.generateMockDestinationsData();
        //this.statistiquesDestinations = mockData.statistiquesCompletes;
      }
      
      this.isLoadingDestinations = false;
      console.log(`📄 Destinations chargées: ${this.statistiquesDestinations.length} éléments`);
      
    } catch (error) {
      console.error('❌ Erreur extraction destinations:', error);
      //const mockData = this.dashboardService.generateMockDestinationsData();
      //this.statistiquesDestinations = mockData.statistiquesCompletes;
      this.isLoadingDestinations = false;
    }
  }

  /**
   * ACTIONS UTILISATEUR
   */
  filterByDate(): void {
    if (!this.validateDates()) {
      return;
    }
    
    console.log('🔍 Filtrage par date:', this.dateDebutString, this.dateFinString);
    this.currentPage = 1;
    this.isLoading = true;
    
    this.syncSearchCriteria();
    this.loadDashboardData();
    
    if (this.dateDebutString && this.dateFinString) {
      console.log('📅 Dates spécifiées → Mode recherche période');
      this.loadEvolutionRecherche();
    } else {
      console.log('📅 Pas de dates → Retour mode par défaut');
      this.loadEvolutionDefaut();
    }
  }

  clearFilters(): void {
    console.log('🔄 Réinitialisation des filtres → Retour mode par défaut');
    
    this.codeDeclarantSearch = '';
    this.setDefaultDates();
    this.currentPage = 1;
    this.error = null;
    
    this.searchCriteria = {
      searchKey: '',
      codeDeclarant: '',
      dateDebut: null,
      dateFin: null
    };
    
    this.loadDashboardData();
    this.loadEvolutionDefaut();
  }

  refreshData(): void {
    console.log('Actualisation des données...');
    this.isLoading = true;
    this.loadDashboardData();
    
    if (this.modeAffichage === 'defaut') {
      this.loadEvolutionDefaut();
    } else {
      this.loadEvolutionRecherche();
    }
  }

  onSearchChange(searchTerm: string): void {
    this.codeDeclarantSearch = searchTerm;
    this.searchSubject.next(searchTerm);
  }

  /**
   * VALIDATION
   */
  private validateDates(): boolean {
    if (this.dateDebutString && this.dateFinString) {
      const startDate = new Date(this.dateDebutString);
      const endDate = new Date(this.dateFinString);
      
      if (startDate > endDate) {
        this.error = 'La date de début ne peut pas être postérieure à la date de fin';
        return false;
      }
      
      const twoYearsAgo = new Date();
      twoYearsAgo.setFullYear(twoYearsAgo.getFullYear() - 2);
      
      if (startDate < twoYearsAgo) {
        this.error = 'La date de début ne peut pas être antérieure à 2 ans';
        return false;
      }
    }
    
    this.error = null;
    return true;
  }

  /**
   * CARTES STATISTIQUES
   */
  getStatCards() {
    return this.statCards;
  }

  /**
   * DONNÉES DE DÉMO
   */
  generateDemoEvolutionData(): EvolutionJournaliere[] {
    const labels = ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi', 'Dimanche'];
    const conteneurs = [8, 12, 15, 18, 22, 5, 2];
    const colis = [24, 36, 45, 54, 66, 15, 6];
    
    return labels.map((jour, index) => ({
      date: new Date(Date.now() - (6 - index) * 24 * 60 * 60 * 1000),
      dateFormatee: new Date(Date.now() - (6 - index) * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
      nomJour: jour,
      conteneursSortis: conteneurs[index],
      colisTotal: colis[index],
      declarationsTraitees: Math.floor(conteneurs[index] * 0.6)
    }));
  }

  /**
   * UTILITAIRES
   */
  formatDate(dateString: string): string {
    if (!dateString) return '';
    return new Date(dateString).toLocaleDateString('fr-FR');
  }

  /**
   * EXPORT
   */
  exportData(): void {
    if (!this.dashboardData) {
      this.error = 'Aucune donnée à exporter';
      return;
    }

    const csvData = this.generateCSV();
    const blob = new Blob([csvData], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);
    link.setAttribute('href', url);
    link.setAttribute('download', `conteneurs_sortis_${new Date().toISOString().split('T')[0]}.csv`);
    link.style.visibility = 'hidden';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  }

  private generateCSV(): string {
    if (!this.dashboardData?.listeConteneursSortis?.data) return '';
    
    const headers = [
      'Référence', 'Numéro RDV', 'Numéro Conteneur', 'Chauffeur', 'Téléphone', 'Destination', 
      'Commune', 'Immatriculation', 'Compagnie', 'Poids', 'Statut'
    ];
    
    const rows: string[][] = [];
    
    this.dashboardData.listeConteneursSortis.data.forEach(conteneur => {
      conteneur.detailAffectationConteneurDtos.forEach(detail => {
        rows.push([
          conteneur.reference,
          conteneur.numero,
          detail.numeroConteneur,
          conteneur.nomcompletDriver,
          conteneur.phoneDriver,
          conteneur.destination,
          conteneur.commune,
          conteneur.immarticulation,
          conteneur.compagnie,
          detail.poidNet.toString(),
          detail.status ? 'Actif' : 'Inactif'
        ]);
      });
    });
    
    return [headers, ...rows].map(row => row.join(',')).join('\n');
  }

  // MÉTHODES DE COMPATIBILITÉ (pour éviter les erreurs dans le template existant)
  getGroupedContainers(conteneur: ConteneurSorti): any[] {
    const grouped: { [key: string]: any } = {};
    
    conteneur.detailAffectationConteneurDtos.forEach(detail => {
      if (!grouped[detail.numeroConteneur]) {
        grouped[detail.numeroConteneur] = {
          numeroConteneur: detail.numeroConteneur,
          colis: [],
          poidsTotal: 0,
          nombreColis: 0,
          statusGlobal: true,
          typePrincipal: detail.typecolis
        };
      }
      
      grouped[detail.numeroConteneur].colis.push(detail);
      grouped[detail.numeroConteneur].poidsTotal += detail.poidNet;
      grouped[detail.numeroConteneur].nombreColis++;
      
      if (!detail.status) {
        grouped[detail.numeroConteneur].statusGlobal = false;
      }
    });
    
    return Object.values(grouped);
  }

  // Autres méthodes utilitaires conservées pour la compatibilité
  getTotalPhysicalContainers(): number {
    if (!this.dashboardData?.listeConteneursSortis?.data) return 0;
    
    const uniqueContainers = new Set<string>();
    
    this.dashboardData.listeConteneursSortis.data.forEach(conteneur => {
      conteneur.detailAffectationConteneurDtos.forEach(detail => {
        uniqueContainers.add(detail.numeroConteneur);
      });
    });
    
    return uniqueContainers.size;
  }

  getTotalIndividualContainers(): number {
    if (!this.dashboardData?.listeConteneursSortis?.data) return 0;
    
    return this.dashboardData.listeConteneursSortis.data.reduce((total, conteneur) => {
      return total + conteneur.detailAffectationConteneurDtos.length;
    }, 0);
  }

  // Modal et autres méthodes UI
  openConteneurDetail(conteneur: ConteneurSorti): void {
    this.selectedConteneur = conteneur;
    this.showModal = true;
  }

  closeModal(): void {
    this.showModal = false;
    this.showDetailModal = false;
    this.showPhysicalModal = false;
    this.selectedConteneur = null;
    this.selectedConteneurDetail = null;
    this.selectedConteneurPhysical = null;
  }

  // Pagination
  onPageChange(page: number): void {
    if (page < 1 || page > this.getTotalPages()) return;
    
    this.currentPage = page;
    this.loadDashboardData();
  }

  getTotalPages(): number {
    if (!this.dashboardData?.listeConteneursSortis?.page) return 1;
    return this.dashboardData.listeConteneursSortis.page.totalPages || 1;
  }

  getPageNumbers(): number[] {
    const totalPages = this.getTotalPages();
    const pages = [];
    const maxPagesToShow = 5;
    
    let startPage = Math.max(1, this.currentPage - Math.floor(maxPagesToShow / 2));
    let endPage = Math.min(totalPages, startPage + maxPagesToShow - 1);
    
    if (endPage - startPage + 1 < maxPagesToShow) {
      startPage = Math.max(1, endPage - maxPagesToShow + 1);
    }
    
    for (let i = startPage; i <= endPage; i++) {
      pages.push(i);
    }
    
    return pages;
  }

  trackByCard(index: number, card: { title: string }): string {
    return card.title;
  }
}