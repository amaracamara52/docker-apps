import { Component, OnInit, OnDestroy } from '@angular/core';
import { DashbordService } from 'src/services/dashbord.service';
import { TokenStorageService } from 'src/app/core/services/token-storage.service';
import { debounceTime, distinctUntilChanged, Subject, takeUntil } from 'rxjs';

// Interfaces locales pour le composant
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
  codeDeclarantUtilisateur?: string;
  dateDebut: string;
  dateFin: string;
  totalConteneursSortisAujourdhui: number;
  totalConteneursSortisSemaine: number;
  totalConteneursSortisMois: number;
  totalConteneursSortisTotal: number;
  totalConteneursEnAttente: number;
  totalDeclarationsActives?: number;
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

// ✅ Interface pour l'évolution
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
  styleUrl: './dash-dg.component.scss'
})
export class DashDgComponent implements OnInit, OnDestroy {
  dashboardData!: DashboardData;
  
  // Propriété pour utiliser Math dans le template
  Math = Math;
  
  // ✅ Propriété pour l'évolution journalière
  evolutionJournaliere: EvolutionJournaliere[] = [];
  
  // ✅ NOUVELLES PROPRIÉTÉS pour la gestion des modes
  private modeAffichage: 'defaut' | 'recherche' = 'defaut';
  private premiereConnexion = true;
  statistiquesDestinations: any[] = [];
statistiquesCompletesDestinations: any[] = [];
evolutionDestinations: any[] = [];
showDestinationsSection = false;


  // ✅ NOUVELLES PROPRIÉTÉS pour la configuration du graphique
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

  // ✅ NOUVELLES PROPRIÉTÉS pour les critères de recherche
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
  error: string | null = null;

  // Subject pour la recherche avec debounce
  private searchSubject = new Subject<string>();
  private destroy$ = new Subject<void>();

  constructor(
    private dashboardService: DashbordService,
    private tokenStorage: TokenStorageService
  ) {
    this.setDefaultDates();
  }

  ngOnInit(): void {
    console.log('🔄 Initialisation dashboard - Mode par défaut (7 derniers jours)');
    this.modeAffichage = 'defaut';
    this.premiereConnexion = true;
    
    // Synchroniser les critères de recherche avec vos variables existantes
    this.syncSearchCriteria();
    
    this.setupSearch();
    this.loadDashboardData();
    this.loadEvolutionDefaut(); // ✅ Changé de loadEvolutionJournaliere() à loadEvolutionDefaut()
  }
/**
   * 🗺️ Vérifie si l'utilisateur est DG pour afficher les destinations
   */
  private checkIfDGUser(): void {
    // Vérifier selon vos données dashboard
    if (this.dashboardData?.roleUtilisateur === 'DG') {
      this.showDestinationsSection = true;
      console.log('👤 Section destinations activée pour DG');
    } else {
      this.showDestinationsSection = false;
      console.log('👤 Section destinations désactivée (non-DG)');
    }
  }
  /**
   * 🗺️ Charge les données destinations depuis le dashboard existant
   */
  loadDestinationDataFromDashboard(): void {
    if (!this.showDestinationsSection || !this.dashboardData) {
      return;
    }

    console.log('🗺️ Extraction des données destinations du dashboard...');

    try {
      // Extraire les données destinations du dashboard
      const destinationsData = this.dashboardService.extractDestinationsFromDashboard(this.dashboardData);
      
      if (destinationsData.statistiquesCompletes.length > 0) {
        this.statistiquesDestinations = destinationsData.statistiquesCompletes;
        this.evolutionDestinations = destinationsData.evolution;
        console.log('✅ Données destinations extraites:', {
          statistiques: this.statistiquesDestinations.length,
          evolution: this.evolutionDestinations.length
        });
      } else {
        console.log('⚠️ Pas de données destinations, utilisation des données mock');
        const mockData = this.dashboardService.generateMockDestinationsData();
        this.statistiquesDestinations = mockData.statistiquesCompletes;
        this.evolutionDestinations = mockData.evolution;
      }
    } catch (error) {
      console.error('❌ Erreur extraction destinations:', error);
      // Fallback sur les données mock
      const mockData = this.dashboardService.generateMockDestinationsData();
      this.statistiquesDestinations = mockData.statistiquesCompletes;
      this.evolutionDestinations = mockData.evolution;
    }
  }
  /**
   * 📊 Méthodes utilitaires pour les destinations
   */
  getTotalConteneursDestinations(): number {
    return this.statistiquesDestinations.reduce((total, dest) => total + (dest.total || 0), 0);
  }

  getTauxSortieGlobalDestinations(): number {
    const totalConteneurs = this.getTotalConteneursDestinations();
    const totalSortis = this.statistiquesDestinations.reduce((total, dest) => total + (dest.sortis || 0), 0);
    
    return totalConteneurs > 0 ? Math.round((totalSortis / totalConteneurs) * 100 * 100) / 100 : 0;
  }

  getMeilleureDestination(): any {
    if (this.statistiquesDestinations.length === 0) return null;
    
    return this.statistiquesDestinations.reduce((best, current) => {
      return (current.tauxSortie || 0) > (best.tauxSortie || 0) ? current : best;
    });
  }

  getDestinationMaxAttente(): any {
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

  trackByDestination(index: number, destination: any): string {
    return destination.destination || index.toString();
  }
  ngOnDestroy(): void {
    this.searchSubject.complete();
    this.destroy$.next();
    this.destroy$.complete();
  }

  /**
   * ✅ NOUVELLE MÉTHODE - Synchronise les critères de recherche
   */
  private syncSearchCriteria(): void {
    this.searchCriteria.codeDeclarant = this.codeDeclarantSearch;
    this.searchCriteria.dateDebut = this.dateDebutString ? new Date(this.dateDebutString) : null;
    this.searchCriteria.dateFin = this.dateFinString ? new Date(this.dateFinString) : null;
  }

  /**
   * Initialise les dates par défaut (30 derniers jours)
   */
  private setDefaultDates(): void {
    const today = new Date();
    const thirtyDaysAgo = new Date();
    thirtyDaysAgo.setDate(today.getDate() - 30);
    
    this.dateFinString = today.toISOString().split('T')[0];
    this.dateDebutString = thirtyDaysAgo.toISOString().split('T')[0];
  }

  /**
   * Configure la recherche avec debounce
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
   * ✅ NOUVELLE MÉTHODE - Charge l'évolution par défaut (7 derniers jours)
   */
  loadEvolutionDefaut(): void {
    console.log('📊 Chargement évolution par défaut - 7 derniers jours');
    this.modeAffichage = 'defaut';

    const codeDeclarant = this.isLivreurUser() ? '' : this.codeDeclarantSearch;

    this.dashboardService.getEvolutionJournaliere(codeDeclarant, 7)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data) => {
          console.log('✅ Évolution 7 jours reçue:', data);
          this.evolutionJournaliere = data || [];
          this.adapterGraphiqueDefaut();
        },
        error: (error) => {
          console.error('❌ Erreur évolution 7 jours:', error);
          this.evolutionJournaliere = this.generateDemoEvolutionData();
          this.adapterGraphiqueDefaut();
        }
      });
  }

  /**
   * ✅ NOUVELLE MÉTHODE - Charge l'évolution selon la période de recherche
   */
  loadEvolutionRecherche(): void {
  console.log('🔍 Chargement évolution période de recherche');
  this.modeAffichage = 'recherche';
  this.premiereConnexion = false;
  
  const dateDebut = this.dateDebutString;
  const dateFin = this.dateFinString;
  const codeDeclarant = this.isLivreurUser() ? '' : this.codeDeclarantSearch;
  
  if (!dateDebut || !dateFin) {
    console.error('❌ Dates invalides:', { dateDebut, dateFin });
    return;
  }
  
  const debut = new Date(dateDebut);
  const fin = new Date(dateFin);
  const nombreJours = Math.ceil((fin.getTime() - debut.getTime()) / (1000 * 60 * 60 * 24)) + 1;
  
  console.log('🗓️ Période de recherche:', { dateDebut, dateFin, nombreJours, codeDeclarant });
  
  this.dashboardService.getEvolutionPeriode(dateDebut, dateFin, codeDeclarant)
    .pipe(takeUntil(this.destroy$))
    .subscribe({
      next: (data) => {
        console.log('✅ Évolution période reçue:', data?.length, 'jours');
        this.evolutionJournaliere = data || [];
        
        // ✅ Debug des dates
        setTimeout(() => {
          this.debugDatesMapping();
        }, 100);
        
        this.adapterGraphiqueSelonPeriode(nombreJours);
      },
      error: (error) => {
        console.error('❌ Erreur évolution période:', error);
        this.evolutionJournaliere = [];
        this.adapterGraphiqueSelonPeriode(nombreJours);
      }
    });
}
  /**
 * 🚨 DEBUG D'URGENCE - Ajoutez cette méthode dans votre composant
 */
debugDataReception(): void {
  console.log('🚨 === DEBUG URGENCE - RÉCEPTION DONNÉES ===');
  console.log('1. evolutionJournaliere existe?', !!this.evolutionJournaliere);
  console.log('2. evolutionJournaliere length:', this.evolutionJournaliere?.length);
  console.log('3. evolutionJournaliere RAW:', this.evolutionJournaliere);
  
  if (this.evolutionJournaliere) {
    console.log('4. Type de evolutionJournaliere:', typeof this.evolutionJournaliere);
    console.log('5. Is Array?', Array.isArray(this.evolutionJournaliere));
    
    // Vérifier chaque élément
    this.evolutionJournaliere.forEach((item, index) => {
      console.log(`6. Item ${index}:`, {
        dateFormatee: item?.dateFormatee,
        conteneursSortis: item?.conteneursSortis,
        colisTotal: item?.colisTotal,
        typeContSortis: typeof item?.conteneursSortis,
        typeColisTotal: typeof item?.colisTotal,
        rawItem: item
      });
    });
    
    // Test du calcul immédiat
    let totalTest = 0;
    this.evolutionJournaliere.forEach(item => {
      const val = item?.conteneursSortis;
      console.log(`7. Ajout de ${val} (type: ${typeof val}) au total ${totalTest}`);
      totalTest += (val || 0);
    });
    console.log('8. Total calculé manuellement:', totalTest);
  }
  
  console.log('9. dashboardData existe?', !!this.dashboardData);
  if (this.dashboardData) {
    console.log('10. dashboardData.totalConteneursSortisTotal:', this.dashboardData.totalConteneursSortisTotal);
  }
  
  console.log('================================================');
}

  /**
   * ✅ NOUVELLE MÉTHODE - Adapte le graphique pour l'affichage par défaut
   */
  private adapterGraphiqueDefaut(): void {
    this.configurationGraphique = {
      type: 'day',
      labelFormat: 'EEEE',
      tooltipFormat: 'EEEE dd MMMM yyyy',
      maxPoints: 7,
      titre: 'Évolution des 7 derniers jours'
    };
    
    console.log('🎨 Configuration graphique par défaut (7 jours):', this.configurationGraphique);
  }

  /**
   * ✅ NOUVELLE MÉTHODE - Adapte le graphique selon la période de recherche
   */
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
    } else if (nombreJours <= 365) {
      this.configurationGraphique = {
        type: 'week',
        labelFormat: 'SEMAINE',
        tooltipFormat: 'Semaine du dd MMMM yyyy',
        maxPoints: 52,
        titre: `Évolution sur ${Math.ceil(nombreJours/7)} semaines`
      };
    } else {
      this.configurationGraphique = {
        type: 'month',
        labelFormat: 'MMM yyyy',
        tooltipFormat: 'MMMM yyyy',
        maxPoints: 24,
        titre: `Évolution sur ${Math.ceil(nombreJours/30)} mois`
      };
    }
    
    console.log('🎨 Configuration graphique recherche:', this.configurationGraphique);
  }

  /**
   * ✅ NOUVELLE MÉTHODE - Formate une date pour l'API (yyyy-MM-dd)
   */
  private formatDateForAPI(date: Date | string | null): string {
    if (!date) return '';
    
    let d: Date;
    if (typeof date === 'string') {
      // Si format "08/07/2025 11:33", convertir correctement
      if (date.includes('/') && date.includes(' ')) {
        const [datePart, timePart] = date.split(' ');
        const [day, month, year] = datePart.split('/');
        d = new Date(parseInt(year), parseInt(month) - 1, parseInt(day));
      } else {
        d = new Date(date);
      }
    } else {
      d = date;
    }
    
    // Format yyyy-MM-dd
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    
    const formatted = `${year}-${month}-${day}`;
    console.log('📅 Date formatée pour API:', date, '→', formatted);
    
    return formatted;
  }

  /**
   * Charge les données du dashboard en utilisant l'endpoint unique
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
    ).pipe(
      takeUntil(this.destroy$)
    ).subscribe({
      next: (response: any) => {
        this.dashboardData = response;
        this.isLoading = false;
        console.log('Données du dashboard chargées:', this.dashboardData);
        
        this.debugPagination();
        
        // 🗺️ NOUVEAU : Vérifier les destinations après chargement
        this.checkIfDGUser();
        this.loadDestinationDataFromDashboard();
      },
      error: (err: any) => {
        this.error = err.message || 'Erreur lors du chargement des données';
        this.isLoading = false;
        console.error('Erreur lors du chargement:', err);
      }
    });
  }
  /**
   * Debug de la pagination
   */
  debugPagination(): void {
    console.log('=== DEBUG PAGINATION ===');
    console.log('Paramètres actuels:');
    console.log('- currentPage:', this.currentPage);
    console.log('- itemsPerPage:', this.itemsPerPage);
    console.log('- Page envoyée à l\'API:', this.currentPage - 1);

    if (this.dashboardData?.listeConteneursSortis) {
      console.log('Données de pagination reçues:');
      console.log('- totalElements:', this.dashboardData.listeConteneursSortis.page.totalElements);
      console.log('- totalPages:', this.dashboardData.listeConteneursSortis.page.totalPages);
      console.log('- pageNumber:', this.dashboardData.listeConteneursSortis.page.pageNumber);
      console.log('- size:', this.dashboardData.listeConteneursSortis.page.size);
      console.log('- Nombre d\'éléments reçus:', this.dashboardData.listeConteneursSortis.data.length);
    }
    console.log('========================');
  }

  /**
   * ✅ Debug des données d'évolution
   */
  debugEvolutionDonnees(): void {
    console.log('=== DEBUG ÉVOLUTION API ===');
    console.log('Données brutes reçues:', this.evolutionJournaliere);
    console.log('Nombre de jours:', this.evolutionJournaliere.length);
    
    if (this.evolutionJournaliere.length > 0) {
      console.log('Premier jour:', this.evolutionJournaliere[0]);
      console.log('Dernier jour:', this.evolutionJournaliere[this.evolutionJournaliere.length - 1]);
      
      const totalConteneurs = this.evolutionJournaliere.reduce((sum, jour) => sum + (jour.conteneursSortis || 0), 0);
      const totalColis = this.evolutionJournaliere.reduce((sum, jour) => sum + (jour.colisTotal || 0), 0);
      
      console.log('Totaux calculés:');
      console.log('- Conteneurs:', totalConteneurs);
      console.log('- Colis:', totalColis);
    }
    
    console.log('Données graphique générées:', this.generateChartData());
    console.log('===========================');
  }

  /**
   * Génère les cartes statistiques
   */
  getStatCards() {
    if (!this.dashboardData) return [];

    const cards = [
      {
        title: "Aujourd'hui",
        value: this.dashboardData.totalConteneursSortisAujourdhui || 0,
        icon: "ri-calendar-line",
        iconClass: "stat-card__icon--primary",
        description: "Conteneurs sortis"
      },
      {
        title: "Cette semaine",
        value: this.dashboardData.totalConteneursSortisSemaine || 0,
        icon: "ri-calendar-2-line",
        iconClass: "stat-card__icon--success",
        description: "Conteneurs sortis"
      },
      {
        title: "Ce mois",
        value: this.dashboardData.totalConteneursSortisMois || 0,
        icon: "ri-calendar-event-line",
        iconClass: "stat-card__icon--info",
        description: "Conteneurs sortis"
      },
      {
        title: "Total sortis",
        value: this.dashboardData.totalConteneursSortisTotal || 0,
        icon: "ri-truck-line",
        iconClass: "stat-card__icon--success",
        description: "Conteneurs sortis"
      },
      {
        title: "En attente",
        value: this.dashboardData.totalConteneursEnAttente || 0,
        icon: "ri-time-line",
        iconClass: "stat-card__icon--warning",
        description: "Conteneurs"
      }
    ];

    if (this.isLivreurUser() && (this.dashboardData.totalDeclarationsActives ?? 0) > 0) {
      cards.unshift({
        title: "Déclarations",
        value: this.dashboardData.totalDeclarationsActives || 0,
        icon: "ri-file-list-3-line",
        iconClass: "stat-card__icon--info",
        description: "En cours"
      });
    }

    return cards;
  }

  isLivreurUser(): boolean {
    if (this.dashboardData?.roleUtilisateur === 'LIVREUR') {
      return true;
    }
    return this.tokenStorage.getRole() === 'LIVREUR';
  }

  getDeclarantLabel(): string {
    if (!this.dashboardData) return '—';
    if (this.isLivreurUser()) {
      return this.dashboardData.codeDeclarantUtilisateur || 'Non renseigné';
    }
    return this.dashboardData.codeDeclarantFiltre || 'Tous';
  }

  hasActivities(): boolean {
    return (this.dashboardData?.listeConteneursSortis?.data?.length ?? 0) > 0;
  }

  getEmptyActivitiesMessage(): string {
    if (this.isLivreurUser() && (this.dashboardData?.totalDeclarationsActives ?? 0) > 0) {
      return 'Vous avez des déclarations en cours, mais aucun conteneur sorti pour le moment.';
    }
    return 'Aucun conteneur ne correspond aux critères de recherche sélectionnés.';
  }

  /**
   * Charge tous les conteneurs (sans pagination)
   */
  loadAllConteneurs(): void {
    console.log('Chargement de tous les conteneurs...');
    this.itemsPerPage = 100; // Nombre élevé pour récupérer tous les éléments
    this.currentPage = 1;
    this.loadDashboardData();
  }

  /**
   * Actualise les données
   */
   refreshData(): void {
    console.log('Actualisation des données...');
    this.loadDashboardData(); // Cette méthode gérera aussi les destinations maintenant
  }

  /**
   * ✅ MODIFIÉE - Filtre par date avec validation et gestion des modes
   */
  filterByDate(): void {
    if (!this.validateDates()) {
      return;
    }
    
    console.log('🔍 Filtrage par date:', this.dateDebutString, this.dateFinString);
    this.currentPage = 1;
    
    this.syncSearchCriteria();
    this.loadDashboardData(); // Cette méthode gérera aussi les destinations maintenant
    
    if (this.dateDebutString && this.dateFinString) {
      console.log('📅 Dates spécifiées → Mode recherche période');
      this.loadEvolutionRecherche();
    } else {
      console.log('📅 Pas de dates → Retour mode par défaut');
      this.loadEvolutionDefaut();
    }
  }
  /**
   * Gère le changement de recherche
   */
  onSearchChange(searchTerm: string): void {
    this.codeDeclarantSearch = searchTerm;
    this.searchSubject.next(searchTerm);
  }

  /**
   * ✅ MODIFIÉE - Clear filters avec retour au mode par défaut
   */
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
    
    this.loadDashboardData(); // Cette méthode gérera aussi les destinations maintenant
    this.loadEvolutionDefaut();
  }
  /**
   * Valide les dates
   */
  private validateDates(): boolean {
    if (this.dateDebutString && this.dateFinString) {
      const startDate = new Date(this.dateDebutString);
      const endDate = new Date(this.dateFinString);
      
      if (startDate > endDate) {
        this.error = 'La date de début ne peut pas être postérieure à la date de fin';
        return false;
      }
      
      // Vérifier que les dates ne sont pas trop anciennes (plus de 2 ans)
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
   * Exporte les données (simulation)
   */
  exportData(): void {
    if (!this.dashboardData) {
      this.error = 'Aucune donnée à exporter';
      return;
    }

    // Simulation d'export - à adapter selon vos besoins
    console.log('Export des données:', this.dashboardData);
    
    // Créer un CSV simple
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

  /**
   * Génère un CSV simple
   */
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

  /**
   * Vérifie si c'est le premier conteneur d'un rendez-vous
   */
  isFirstContainerOfRendezVous(conteneur: ConteneurSorti, numeroConteneur: string): boolean {
    const groupedContainers = this.getGroupedContainers(conteneur);
    return groupedContainers[0]?.numeroConteneur === numeroConteneur;
  }

  /**
   * Groupe les conteneurs par numéro de conteneur physique
   */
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
      
      // Si au moins un colis est inactif, le conteneur est considéré comme ayant un problème
      if (!detail.status) {
        grouped[detail.numeroConteneur].statusGlobal = false;
      }
    });
    
    return Object.values(grouped);
  }

  /**
   * Calcule le nombre total de conteneurs physiques uniques
   */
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

  /**
   * Calcule le nombre total de conteneurs individuels
   */
  getTotalIndividualContainers(): number {
    if (!this.dashboardData?.listeConteneursSortis?.data) return 0;
    
    return this.dashboardData.listeConteneursSortis.data.reduce((total, conteneur) => {
      return total + conteneur.detailAffectationConteneurDtos.length;
    }, 0);
  }

  /**
   * Ouvre le modal de détail
   */
  openConteneurDetail(conteneur: ConteneurSorti): void {
    this.selectedConteneur = conteneur;
    this.showModal = true;
  }

  /**
   * Ouvre le modal de détail pour un conteneur spécifique
   */
  openConteneurSpecificDetail(conteneur: ConteneurSorti, detail: ConteneurDetail): void {
    this.selectedConteneur = conteneur;
    this.selectedConteneurDetail = detail;
    this.showDetailModal = true;
  }

  /**
   * Ouvre le modal de détail pour un conteneur physique groupé
   */
  openConteneurPhysicalDetail(conteneur: ConteneurSorti, conteneurPhysical: any): void {
    this.selectedConteneur = conteneur;
    this.selectedConteneurPhysical = conteneurPhysical;
    this.showPhysicalModal = true;
  }

  /**
   * Ferme le modal
   */
  closeModal(): void {
    this.showModal = false;
    this.showDetailModal = false;
    this.showPhysicalModal = false;
    this.selectedConteneur = null;
    this.selectedConteneurDetail = null;
    this.selectedConteneurPhysical = null;
  }

  /**
   * Formate une date
   */
  formatDate(dateString: string): string {
    if (!dateString) return '';
    return new Date(dateString).toLocaleDateString('fr-FR');
  }

  /**
   * Retourne la classe CSS pour le badge de statut
   */
  getStatusBadgeClass(status: boolean): string {
    return status ? 'bg-success' : 'bg-danger';
  }

  /**
   * Retourne le texte du statut
   */
  getStatusText(status: boolean): string {
    return status ? 'Actif' : 'Inactif';
  }

  /**
   * Calcule le poids total de tous les conteneurs
   */
  getTotalPoids(): number {
    if (!this.dashboardData?.listeConteneursSortis?.data) return 0;
    
    return this.dashboardData.listeConteneursSortis.data.reduce((total, conteneur) => {
      return total + conteneur.detailAffectationConteneurDtos.reduce((sum, detail) => sum + detail.poidNet, 0);
    }, 0);
  }

  /**
   * Gère le changement de page
   */
  onPageChange(page: number): void {
    if (page < 1 || page > this.getTotalPages()) return;
    
    this.currentPage = page;
    this.loadDashboardData();
  }

  /**
   * Gère le changement du nombre d'éléments par page
   */
  onItemsPerPageChange(): void {
    this.currentPage = 1; // Retour à la première page
    this.loadDashboardData();
  }

  /**
   * Navigation rapide vers une page spécifique
   */
  goToSpecificPage(): void {
    if (this.goToPageNumber && this.goToPageNumber >= 1 && this.goToPageNumber <= this.getTotalPages()) {
      this.onPageChange(this.goToPageNumber);
      this.goToPageNumber = null; // Reset du champ
    }
  }

  /**
   * Retourne le nombre total de pages
   */
  getTotalPages(): number {
    if (!this.dashboardData?.listeConteneursSortis?.page) return 1;
    return this.dashboardData.listeConteneursSortis.page.totalPages || 1;
  }

  /**
   * Retourne les numéros de page à afficher
   */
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

  /**
   * Calcule le poids total d'un conteneur
   */
  getTotalPoidsConteneur(conteneur: ConteneurSorti): number {
    return conteneur.detailAffectationConteneurDtos.reduce((sum, detail) => sum + detail.poidNet, 0);
  }

  /**
   * Compte le nombre de colis d'un conteneur
   */
  getTotalColisConteneur(conteneur: ConteneurSorti): number {
    return conteneur.detailAffectationConteneurDtos.length;
  }

  /**
   * Imprime les détails du conteneur
   */
  printConteneurDetails(): void {
    if (this.selectedConteneur) {
      window.print();
    }
  }

  /**
   * Fonction de tracking pour *ngFor
   */
  trackByConteneur(index: number, conteneur: ConteneurSorti): string {
    return conteneur.uuid;
  }

  /**
   * Calcule le nombre d'éléments affichés jusqu'à la page courante
   */
  getDisplayedItemsCount(): number {
    if (!this.dashboardData?.listeConteneursSortis?.page) return 0;
    return Math.min(
      this.currentPage * this.itemsPerPage, 
      this.dashboardData.listeConteneursSortis.page.totalElements
    );
  }

  /**
   * Calcule l'index de début pour l'affichage de pagination
   */
  getStartIndex(): number {
    return (this.currentPage - 1) * this.itemsPerPage + 1;
  }

  /**
   * ✅ MODIFIÉE - Génère les données du graphique selon le mode actuel
   */
  generateChartData(): any {
  if (!this.evolutionJournaliere || this.evolutionJournaliere.length === 0) {
    console.log('⚠️ Pas de données évolution');
    
    if (this.modeAffichage === 'defaut') {
      return this.generateFallbackChartData7Jours();
    } else {
      return this.generateFallbackChartDataRecherche();
    }
  }

  console.log(`📊 Génération graphique mode ${this.modeAffichage} avec`, this.evolutionJournaliere.length, 'points');

  // ✅ Utiliser directement dateFormatee pour les labels
  const labels = this.evolutionJournaliere.map(item => {
    if (this.modeAffichage === 'defaut') {
      // Mode par défaut : noms des jours courts
      return item.nomJour ? item.nomJour.substring(0, 3) : 'N/A';
    } else {
      // Mode recherche : utiliser dateFormatee sans conversion
      if (this.configurationGraphique?.labelFormat === 'dd/MM') {
        const dateParts = item.dateFormatee.split('-');
        return `${dateParts[2]}/${dateParts[1]}`;
      } else {
        return item.nomJour ? item.nomJour.substring(0, 3) : 'N/A';
      }
    }
  });

  const conteneurs = this.evolutionJournaliere.map(item => item.conteneursSortis || 0);
  const colis = this.evolutionJournaliere.map(item => item.colisTotal || 0);

  const chartData = {
    labels,
    conteneurs,
    colis,
    mode: this.modeAffichage,
    titre: this.configurationGraphique?.titre || 'Évolution des sorties',
    totalPoints: this.evolutionJournaliere.length,
    evolution: this.evolutionJournaliere
  };

  console.log('📊 Données graphique générées:', chartData);
  return chartData;
}

  /**
   * ✅ NOUVELLE MÉTHODE - Formate les labels selon la configuration
   */
  private formatLabelSelonConfig(item: any): string {
  // ✅ Utiliser dateFormatee du backend au lieu de parser la date
  if (item.dateFormatee) {
    const dateParts = item.dateFormatee.split('-'); // "2025-07-10" → ["2025", "07", "10"]
    const year = parseInt(dateParts[0]);
    const month = parseInt(dateParts[1]) - 1; // Mois en base 0
    const day = parseInt(dateParts[2]);
    
    // Créer une date en local sans décalage de fuseau
    const dateLocal = new Date(year, month, day);
    
    switch (this.configurationGraphique?.type) {
      case 'day':
        return this.configurationGraphique.labelFormat === 'dd/MM' 
          ? `${day.toString().padStart(2, '0')}/${(month + 1).toString().padStart(2, '0')}`
          : dateLocal.toLocaleDateString('fr-FR', { weekday: 'short' });
      case 'week':
        return `S${Math.ceil(day / 7)}`;
      case 'month':
        return dateLocal.toLocaleDateString('fr-FR', { month: 'short', year: 'numeric' });
      default:
        return `${day.toString().padStart(2, '0')}/${(month + 1).toString().padStart(2, '0')}`;
    }
  }
  
  // Fallback sur nomJour si dateFormatee n'existe pas
  return item.nomJour ? item.nomJour.substring(0, 3) : 'N/A';
}

  /**
   * ✅ NOUVELLE MÉTHODE - Formate une date pour l'affichage
   */
  private formatDateLabel(dateStr: string): string {
    if (!dateStr) return 'N/A';
    
    const date = new Date(dateStr);
    
    switch (this.configurationGraphique?.type) {
      case 'day':
        return this.configurationGraphique.labelFormat === 'dd/MM' 
          ? date.toLocaleDateString('fr-FR', { day: '2-digit', month: '2-digit' })
          : date.toLocaleDateString('fr-FR', { weekday: 'short' });
      case 'week':
        return `S${Math.ceil(date.getDate() / 7)}`;
      case 'month':
        return date.toLocaleDateString('fr-FR', { month: 'short', year: 'numeric' });
      default:
        return date.toLocaleDateString('fr-FR', { day: '2-digit', month: '2-digit' });
    }
  }

  /**
   * ✅ NOUVELLE MÉTHODE - Fallback pour le mode par défaut
   */
  private generateFallbackChartData7Jours(): any {
    return {
      labels: ['Lun', 'Mar', 'Mer', 'Jeu', 'Ven', 'Sam', 'Dim'],
      conteneurs: [0, 0, 0, 0, 0, 0, 0],
      colis: [0, 0, 0, 0, 0, 0, 0],
      mode: 'defaut',
      titre: 'Évolution des 7 derniers jours',
      totalPoints: 7,
      evolution: []
    };
  }

  /**
   * ✅ NOUVELLE MÉTHODE - Fallback pour le mode recherche
   */
  private generateFallbackChartDataRecherche(): any {
    if (this.dashboardData) {
      return {
        labels: ['Période sélectionnée'],
        conteneurs: [this.dashboardData.totalConteneursSortisTotal || 0],
        colis: [this.getTotalIndividualContainers()],
        mode: 'recherche',
        titre: 'Données de la période recherchée',
        totalPoints: 1,
        evolution: []
      };
    }
    
    return {
      labels: ['Aucune donnée'],
      conteneurs: [0],
      colis: [0],
      mode: 'recherche',
      titre: 'Aucune donnée pour cette période',
      totalPoints: 0,
      evolution: []
    };
  }

  /**
   * ✅ MISE À JOUR - Utilise les vraies données pour les barres du graphique
   */
  getChartBars(): any[] {
    const chartData = this.generateChartData();
    return chartData.labels.map((label: string, index: number) => ({
      label: label,
      conteneurs: chartData.conteneurs[index] || 0,
      colis: chartData.colis[index] || 0,
      // Données détaillées pour les tooltips
      details: chartData.evolution ? chartData.evolution[index] : null,
      dateComplete: chartData.evolution ? chartData.evolution[index]?.dateFormatee : null
    }));
  }

  /**
   * ✅ NOUVEAU - Calcule le total de conteneurs basé sur les vraies données
   */
 getTotalWeekContainers(): number {
  if (!this.evolutionJournaliere || this.evolutionJournaliere.length === 0) {
    return this.dashboardData?.totalConteneursSortisTotal || 0;
  }

  return this.evolutionJournaliere.reduce((somme, jour) => {
    return somme + (jour.conteneursSortis || 0);
  }, 0);
}

  /**
   * ✅ NOUVEAU - Calcule le total de colis basé sur les vraies données
   */
  getTotalWeekColis(): number {
  if (!this.evolutionJournaliere || this.evolutionJournaliere.length === 0) {
    return this.getTotalIndividualContainers();
  }

  return this.evolutionJournaliere.reduce((somme, jour) => {
    return somme + (jour.colisTotal || 0);
  }, 0);
}
/**
 * ✅ Test immédiat : Ajoutez cette méthode temporaire pour vérifier
 */
testCalculTotalImmediat(): void {
  console.log('🧪 === TEST CALCUL TOTAL IMMÉDIAT ===');
  
  if (this.evolutionJournaliere) {
    console.log('📊 Données reçues du backend:');
    this.evolutionJournaliere.forEach((jour, index) => {
      console.log(`  ${index}: ${jour.dateFormatee} → ${jour.conteneursSortis} conteneurs, ${jour.colisTotal} colis`);
    });
    
    // Calcul manuel pour vérification
    let totalManuel = 0;
    this.evolutionJournaliere.forEach(jour => {
      totalManuel += (jour.conteneursSortis || 0);
    });
    
    console.log('📊 RÉSULTATS:');
    console.log('- Total manuel calculé:', totalManuel);
    console.log('- getTotalWeekContainers():', this.getTotalWeekContainers());
    console.log('- getTotalWeekColis():', this.getTotalWeekColis());
    
    // Vérification avec vos données attendues
    console.log('📊 VÉRIFICATION:');
    console.log('- Attendu: 3 conteneurs (1 + 2)');
    console.log('- Calculé:', totalManuel);
    console.log('- Correct:', totalManuel === 3 ? '✅' : '❌');
  }
  
  console.log('=====================================');
}

  /**
   * ✅ NOUVEAU - Calcule la moyenne par jour
   */
 getAveragePerDay(): number {
  const totalContainers = this.getTotalWeekContainers();
  const nombreJours = this.evolutionJournaliere?.length || 7;
  return nombreJours > 0 ? Math.round(totalContainers / nombreJours) : 0;
}

  /**
   * ✅ NOUVEAU - Données de démonstration si API en erreur
   */
  generateDemoEvolution(): any {
    const labels = ['Lun', 'Mar', 'Mer', 'Jeu', 'Ven', 'Sam', 'Dim'];
    const conteneurs = [8, 12, 15, 18, 22, 5, 2]; // Données réalistes
    const colis = [24, 36, 45, 54, 66, 15, 6]; // 3x les conteneurs

    return {
      labels,
      conteneurs,
      colis,
      evolution: labels.map((label, index) => ({
        nomJour: label,
        conteneursSortis: conteneurs[index],
        colisTotal: colis[index],
        dateFormatee: new Date(Date.now() - (6 - index) * 24 * 60 * 60 * 1000).toISOString().split('T')[0]
      }))
    };
  }

  /**
   * ✅ NOUVEAU - Génère des données de démo pour l'évolution
   */
  generateDemoEvolutionData(): EvolutionJournaliere[] {
    const labels = ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi', 'Dimanche'];
    const conteneurs = [8, 12, 15, 18, 22, 5, 2]; // Données réalistes
    const colis = [24, 36, 45, 54, 66, 15, 6]; // 3x les conteneurs
    
    return labels.map((jour, index) => ({
      date: new Date(Date.now() - (6 - index) * 24 * 60 * 60 * 1000),
      dateFormatee: new Date(Date.now() - (6 - index) * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
      nomJour: jour,
      conteneursSortis: conteneurs[index],
      colisTotal: colis[index],
      declarationsTraitees: Math.floor(conteneurs[index] * 0.6) // Estimation
    }));
  }

  /**
   * ✅ NOUVEAU - Affiche les détails d'un jour dans un tooltip
   */
  getJourDetails(index: number): string {
    if (this.evolutionJournaliere && this.evolutionJournaliere[index]) {
      const jour = this.evolutionJournaliere[index];
      return `${jour.nomJour} ${jour.dateFormatee}:
• ${jour.conteneursSortis} conteneurs sortis
• ${jour.colisTotal} colis traités
• ${jour.declarationsTraitees || 0} déclarations`;
    }
    return 'Pas de données disponibles';
  }

  /**
   * ✅ NOUVEAU - Méthode pour déboguer les données d'évolution
   */
  debugEvolution(): void {
    console.log('=== DEBUG ÉVOLUTION JOURNALIÈRE ===');
    console.log('Données brutes:', this.evolutionJournaliere);
    console.log('Données graphique:', this.generateChartData());
    console.log('Barres du graphique:', this.getChartBars());
    console.log('Total conteneurs semaine:', this.getTotalWeekContainers());
    console.log('Total colis semaine:', this.getTotalWeekColis());
    console.log('Moyenne par jour:', this.getAveragePerDay());
    console.log('=====================================');
  }

  /**
   * ✅ NOUVEAU - Vérifie si les données d'évolution sont disponibles
   */
  hasEvolutionData(): boolean {
    return this.evolutionJournaliere && this.evolutionJournaliere.length > 0;
  }

  /**
   * ✅ NOUVEAU - Retourne le maximum de conteneurs pour calibrer le graphique
   */
  getMaxConteneurs(): number {
    if (!this.hasEvolutionData()) return 100;
    
    const max = Math.max(...this.evolutionJournaliere.map(jour => jour.conteneursSortis));
    return Math.max(max, 10); // Minimum 10 pour avoir un graphique visible
  }

  /**
   * ✅ NOUVEAU - Retourne le maximum de colis pour calibrer le graphique
   */
  getMaxColis(): number {
    if (!this.hasEvolutionData()) return 100;
    
    const max = Math.max(...this.evolutionJournaliere.map(jour => jour.colisTotal));
    return Math.max(max, 10); // Minimum 10 pour avoir un graphique visible
  }

  /**
   * ✅ NOUVEAU - Formate les nombres pour l'affichage
   */
  formatNumber(value: number): string {
    if (value >= 1000000) {
      return (value / 1000000).toFixed(1) + 'M';
    } else if (value >= 1000) {
      return (value / 1000).toFixed(1) + 'k';
    }
    return value.toString();
  }

  /**
   * ✅ NOUVEAU - Retourne la tendance (hausse/baisse) par rapport à la veille
   */
  getTendanceJour(index: number): { type: string, valeur: number } {
    if (!this.hasEvolutionData() || index === 0) {
      return { type: 'stable', valeur: 0 };
    }
    
    const aujourdhui = this.evolutionJournaliere[index].conteneursSortis;
    const hier = this.evolutionJournaliere[index - 1].conteneursSortis;
    
    if (aujourdhui > hier) {
      return { type: 'hausse', valeur: aujourdhui - hier };
    } else if (aujourdhui < hier) {
      return { type: 'baisse', valeur: hier - aujourdhui };
    } else {
      return { type: 'stable', valeur: 0 };
    }
  }

  /**
   * ✅ NOUVEAU - Retourne l'icône pour la tendance
   */
  getTendanceIcon(tendance: { type: string, valeur: number }): string {
    switch (tendance.type) {
      case 'hausse': return 'fas fa-arrow-up text-success';
      case 'baisse': return 'fas fa-arrow-down text-danger';
      default: return 'fas fa-minus text-muted';
    }
  }

  /**
   * ✅ NOUVEAU - Calcule le pourcentage d'activité d'un jour
   */
  getPourcentageActivite(jour: EvolutionJournaliere): number {
    const maxSemaine = this.getMaxConteneurs();
    if (maxSemaine === 0) return 0;
    return Math.round((jour.conteneursSortis / maxSemaine) * 100);
  }

  /**
   * ✅ NOUVEAU - Retourne la classe CSS pour le niveau d'activité
   */
  getClasseActivite(pourcentage: number): string {
    if (pourcentage >= 80) return 'text-success fw-bold';
    if (pourcentage >= 50) return 'text-warning fw-bold';
    if (pourcentage >= 20) return 'text-info fw-bold';
    return 'text-muted';
  }

 
  

  
  /**
 * ✅ CORRECTION : Debug pour vérifier les dates
 */
debugDatesMapping(): void {
  console.log('🔍 === DEBUG MAPPING DATES ===');
  
  if (this.evolutionJournaliere) {
    this.evolutionJournaliere.forEach((item, index) => {
      const dateBackend = new Date(item.date);
      const dateFormatee = item.dateFormatee;
      
      console.log(`📅 Jour ${index + 1}:`);
      console.log(`  - Backend date: ${item.date}`);
      console.log(`  - Backend dateFormatee: ${dateFormatee}`);
      console.log(`  - Date parsed: ${dateBackend.toLocaleDateString('fr-FR')}`);
      console.log(`  - Conteneurs: ${item.conteneursSortis}`);
      
      if (item.conteneursSortis > 0) {
        console.log(`  🎯 ACTIVITÉ: ${dateFormatee} = ${item.conteneursSortis} conteneurs`);
      }
    });
  }
  
  console.log('================================');
}

/**
 * Calcule la valeur maximale sur la période pour un type donné
 */
getMaxValueInPeriod(type: 'conteneurs' | 'colis'): number {
  if (!this.evolutionJournaliere || this.evolutionJournaliere.length === 0) {
    return 10; // Valeur par défaut
  }
  
  const values = this.evolutionJournaliere.map(jour => {
    return type === 'conteneurs' ? (jour.conteneursSortis || 0) : (jour.colisTotal || 0);
  });
  
  const max = Math.max(...values);
  return max > 0 ? max : 10; // Minimum 10 pour avoir une échelle visible
}

/**
 * ✅ NOUVEAU : Méthode pour obtenir des statistiques sur le graphique
 */
getChartStats(): any {
  const bars = this.getChartBars();
  const activeBars = bars.filter(bar => bar.isActive);
  
  return {
    totalDays: bars.length,
    activeDays: activeBars.length,
    maxConteneurs: this.getMaxValueInPeriod('conteneurs'),
    maxColis: this.getMaxValueInPeriod('colis'),
    totalConteneurs: this.getTotalWeekContainers(),
    totalColis: this.getTotalWeekColis()
  };
}

/**
 * 🎨 BONUS : Ajouter des effets hover CSS (optionnel)
 */
addChartStyles(): void {
  // Vous pouvez ajouter ces styles dans votre CSS component
  const styles = `
    .bar {
      transition: all 0.3s ease;
      cursor: pointer;
    }
    
    .bar:hover {
      transform: scaleY(1.1);
      filter: brightness(1.1);
      box-shadow: 0 4px 8px rgba(0,0,0,0.2);
    }
    
    .day-column:hover .day-label {
      font-weight: bold;
      color: #495057 !important;
    }
    
    .chart-wrapper {
      background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
    }
  `;
}
/**
 * 🧪 DEBUG : Vérifier les hauteurs calculées
 */
debugBarHeights(): void {
  console.log('🧪 === DEBUG HAUTEURS BARRES ===');
  
  const stats = this.getChartStats();
  console.log('📊 Statistiques graphique:', stats);
  
  const bars = this.getChartBars();
  bars.forEach((bar, index) => {
    if (bar.isActive) {
      const heightConteneurs = this.getBarHeight(bar.conteneurs, 'conteneurs');
      const heightColis = this.getBarHeight(bar.colis, 'colis');
      
      console.log(`📊 Barre ${index} (${bar.dateComplete}):`);
      console.log(`  - Conteneurs: ${bar.conteneurs} → hauteur: ${heightConteneurs}px`);
      console.log(`  - Colis: ${bar.colis} → hauteur: ${heightColis}px`);
    }
  });
  
  console.log('===============================');
}
/**
 * 🎨 OPTION : Si vous voulez garder les barres zéro visibles
 * Modifiez la méthode getBarHeight()
 */
getBarHeight(value: number, type: 'conteneurs' | 'colis'): number {
  // Hauteur maximale disponible
  const maxHeight = 250;
  const minHeightActive = 20; // Pour les valeurs > 0
  const minHeightZero = 8;    // Pour les valeurs = 0 (visible mais petite)
  
  if (!value || value === 0) {
    return minHeightZero; // ✅ Barre visible pour les zéros
  }
  
  // Calculer le maximum pour l'échelle
  const maxConteneurs = this.getMaxValueInPeriod('conteneurs');
  const maxColis = this.getMaxValueInPeriod('colis');
  
  let calculatedHeight: number;
  
  if (type === 'conteneurs') {
    const ratio = maxConteneurs > 0 ? value / maxConteneurs : 0;
    calculatedHeight = minHeightActive + (ratio * (maxHeight - minHeightActive));
  } else {
    const ratio = maxColis > 0 ? value / maxColis : 0;
    calculatedHeight = minHeightActive + (ratio * (maxHeight - minHeightActive));
  }
  
  return Math.max(minHeightActive, Math.min(maxHeight, calculatedHeight));
}
/**
 * 🎨 OPTION ALTERNATIVE : Barres avec couleur différente pour les zéros
 */
getBarStyle(value: number, type: 'conteneurs' | 'colis'): any {
  const baseStyle = {
    width: '30px',
    borderRadius: '4px',
    minHeight: '2px',
    position: 'relative',
    transition: 'all 0.3s ease'
  };
  
  if (value === 0) {
    // Style pour les valeurs nulles (gris clair)
    return {
      ...baseStyle,
      background: 'linear-gradient(135deg, #e9ecef, #ced4da)',
      opacity: 0.5
    };
  } else {
    // Style normal pour les valeurs positives
    const gradient = type === 'conteneurs' 
      ? 'linear-gradient(135deg, #007bff, #0056b3)'
      : 'linear-gradient(135deg, #28a745, #1e7e34)';
    
    return {
      ...baseStyle,
      background: gradient
    };
  }
}

getTotalSortisDestinations(): number {
  if (!this.statistiquesDestinations || this.statistiquesDestinations.length === 0) {
    return 0;
  }
  
  return this.statistiquesDestinations.reduce((total, dest) => total + (dest.sortis || 0), 0);
}

/**
 * 🗺️ Calcule le total des conteneurs en attente pour toutes les destinations
 */
getTotalEnAttenteDestinations(): number {
  if (!this.statistiquesDestinations || this.statistiquesDestinations.length === 0) {
    return 0;
  }
  
  return this.statistiquesDestinations.reduce((total, dest) => total + (dest.enAttente || 0), 0);
}
/**
 * 🎨 Génère les données pour le graphique en secteurs (donut)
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
    
    // Convertir en radians
    const startAngle = (currentAngle * Math.PI) / 180;
    const endAngle = ((currentAngle + angle) * Math.PI) / 180;
    
    // Calculer les points du secteur
    const x1 = centerX + outerRadius * Math.cos(startAngle);
    const y1 = centerY + outerRadius * Math.sin(startAngle);
    const x2 = centerX + outerRadius * Math.cos(endAngle);
    const y2 = centerY + outerRadius * Math.sin(endAngle);
    
    const x3 = centerX + innerRadius * Math.cos(endAngle);
    const y3 = centerY + innerRadius * Math.sin(endAngle);
    const x4 = centerX + innerRadius * Math.cos(startAngle);
    const y4 = centerY + innerRadius * Math.sin(startAngle);
    
    const largeArcFlag = angle > 180 ? 1 : 0;
    
    // Créer le path SVG pour le secteur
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

/**
 * 🎨 Retourne une couleur pour chaque destination
 */
getDestinationColor(index: number): string {
  const colors = [
    '#28a745', // Vert
    '#007bff', // Bleu
    '#ffc107', // Jaune
    '#dc3545', // Rouge
    '#6c757d', // Gris
    '#17a2b8', // Cyan
    '#6f42c1', // Violet
    '#fd7e14', // Orange
    '#e83e8c', // Rose
    '#20c997'  // Teal
  ];
  return colors[index % colors.length];
}

/**
 * 🎨 Calcule le pourcentage d'une destination
 */
getDestinationPercentage(destinationTotal: number): number {
  const total = this.getTotalConteneursDestinations();
  if (total === 0) return 0;
  return Math.round((destinationTotal / total) * 100 * 10) / 10;
}

/**
 * 📈 Génère les points pour la courbe de performance
 */
getPerformanceCurvePoints(): string {
  const data = this.getPerformanceCurveData();
  return data.map(point => `${point.x},${point.y}`).join(' ');
}

/**
 * 📈 Génère les données pour la courbe de performance
 */
getPerformanceCurveData(): any[] {
  if (!this.statistiquesDestinations || this.statistiquesDestinations.length === 0) {
    return [];
  }

  const padding = 50;
  const chartWidth = 800 - (padding * 2);
  const chartHeight = 200;
  const maxY = 250 - padding;
  const minY = 50;

  return this.statistiquesDestinations.map((dest, index) => {
    const x = padding + (index * (chartWidth / (this.statistiquesDestinations.length - 1 || 1)));
    const y = maxY - ((dest.tauxSortie / 100) * chartHeight);
    
    return {
      x: x,
      y: y,
      destination: dest.destination,
      tauxSortie: dest.tauxSortie,
      total: dest.total,
      sortis: dest.sortis,
      enAttente: dest.enAttente
    };
  });
}

/**
 * 📊 Génère des données d'évolution temporelle simulées
 */
getEvolutionTemporelleDestinations(): any[] {
  if (!this.statistiquesDestinations || this.statistiquesDestinations.length === 0) {
    return [];
  }

  const jours = ['Lun', 'Mar', 'Mer', 'Jeu', 'Ven', 'Sam', 'Dim'];
  
  return this.statistiquesDestinations.slice(0, 5).map(dest => ({
    destination: dest.destination,
    couleur: this.getDestinationColor(this.statistiquesDestinations.indexOf(dest)),
    donnees: jours.map(jour => ({
      jour: jour,
      valeur: Math.floor(Math.random() * dest.total) + 1,
      tauxSortie: Math.floor(Math.random() * 30) + 70 // Entre 70% et 100%
    }))
  }));
}

/**
 * 🎯 Obtient les insights des destinations
 */
getDestinationsInsights(): any {
  if (!this.statistiquesDestinations || this.statistiquesDestinations.length === 0) {
    return {
      meilleure: null,
      pirePerformance: null,
      plusActif: null,
      moyenneTauxSortie: 0
    };
  }

  const meilleure = this.statistiquesDestinations.reduce((best, current) => 
    (current.tauxSortie > best.tauxSortie) ? current : best
  );

  const pirePerformance = this.statistiquesDestinations.reduce((worst, current) => 
    (current.tauxSortie < worst.tauxSortie) ? current : worst
  );

  const plusActif = this.statistiquesDestinations.reduce((most, current) => 
    (current.total > most.total) ? current : most
  );

  const moyenneTauxSortie = Math.round(
    this.statistiquesDestinations.reduce((sum, dest) => sum + dest.tauxSortie, 0) / 
    this.statistiquesDestinations.length
  );

  return {
    meilleure,
    pirePerformance,
    plusActif,
    moyenneTauxSortie
  };
}

/**
 * 🎨 Méthode pour animer l'apparition des graphiques
 */
animateGraphiques(): void {
  // Animation des secteurs du donut
  setTimeout(() => {
    const sectors = document.querySelectorAll('.donut-sector');
    sectors.forEach((sector, index) => {
      setTimeout(() => {
        (sector as HTMLElement).style.transform = 'scale(1)';
        (sector as HTMLElement).style.opacity = '1';
      }, index * 100);
    });
  }, 100);

  // Animation des barres de performance
  setTimeout(() => {
    const bars = document.querySelectorAll('.progress-bar');
    bars.forEach((bar, index) => {
      setTimeout(() => {
        (bar as HTMLElement).style.width = (bar as HTMLElement).getAttribute('style')?.match(/width:\s*(\d+\.?\d*)%/)?.[1] + '%' || '0%';
      }, index * 150);
    });
  }, 500);
}

/**
 * 🎯 Méthode appelée après le chargement des données destinations
 */
onDestinationsDataLoaded(): void {
  // Attendre que le DOM soit mis à jour
  setTimeout(() => {
    this.animateGraphiques();
  }, 100);
}

/**
 * 🎨 Obtient le style CSS pour une destination
 */
getDestinationCardStyle(index: number): any {
  const colors = [
    { bg: 'linear-gradient(135deg, #28a745, #20c997)', shadow: 'rgba(40, 167, 69, 0.3)' },
    { bg: 'linear-gradient(135deg, #007bff, #6610f2)', shadow: 'rgba(0, 123, 255, 0.3)' },
    { bg: 'linear-gradient(135deg, #ffc107, #fd7e14)', shadow: 'rgba(255, 193, 7, 0.3)' },
    { bg: 'linear-gradient(135deg, #dc3545, #e83e8c)', shadow: 'rgba(220, 53, 69, 0.3)' },
    { bg: 'linear-gradient(135deg, #6c757d, #495057)', shadow: 'rgba(108, 117, 125, 0.3)' }
  ];
  
  const colorSet = colors[index % colors.length];
  
  return {
    background: colorSet.bg,
    boxShadow: `0 4px 15px ${colorSet.shadow}`,
    border: 'none',
    color: 'white'
  };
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
 * Méthode pour voir les détails d'un conteneur
 */
viewDetails(conteneur: ConteneurSorti): void {
  console.log('Détails du conteneur:', conteneur);
  // TODO: Implémenter l'ouverture d'un modal ou la navigation vers la page de détails
}
}