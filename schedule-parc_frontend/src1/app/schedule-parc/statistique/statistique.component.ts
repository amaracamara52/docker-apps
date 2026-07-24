import { Component, OnInit, OnDestroy, ChangeDetectionStrategy } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { debounceTime, distinctUntilChanged, Subscription } from 'rxjs';
import { AffectationConteneur } from 'src/models/AffectationConteneur';
import { PageResponse } from 'src/models/PageResponse';
import { ConteneurService } from 'src/services/conteneur.service';

@Component({
  selector: 'app-statistique',
  templateUrl: './statistique.component.html',
  styleUrl: './statistique.component.scss',
  changeDetection: ChangeDetectionStrategy.Default // Optimisation Angular
})
export class StatistiqueComponent implements OnInit, OnDestroy {
  // Données essentielles uniquement
  declarations: AffectationConteneur[] = [];
  totalElements = 0;
  totalPages = 0;
  currentPage = 0;
  pageSize = 20;
  searchForm: FormGroup;
  loading = false;
  
  statistics = {
    totalConteneurs: 0,
    conteneursEnAttente: 0,
    conteneursSortis: 0,
    pourcentageSortie: 0
  };
  
  chartData = {
    conteneursByType: [
      { name: '20 pieds', value: 0, color: '#007bff' },
      { name: '40 pieds', value: 0, color: '#28a745' }
    ],
    conteneursByStatus: [
      { name: 'En attente', value: 0, color: '#ffc107' },
      { name: 'Sortis', value: 0, color: '#28a745' }
    ]
  };

  // Contexte utilisateur minimal
  userRole: string = '';
  username: string = '';
  isFilteredAccess: boolean = false;
  interface: any = {};

  // Modal
  parentProperty: any;
  title: string = "";

  // Cache performant avec Map pour O(1)
  private readonly containerCache = new Map<string, any>();
  private cacheTimestamp = 0;
  private readonly CACHE_DURATION = 5000; // 5 secondes

  private subscriptions: Subscription[] = [];

  constructor(
    private fb: FormBuilder,
    public conteneurService: ConteneurService,
    private modalService: NgbModal
  ) {
    this.searchForm = this.fb.group({
      keyword: [''],
      codeDeclarant: [''],
      startDate: [this.getDefaultStartDate()],
      endDate: [new Date()]
    });
  }

  ngOnInit(): void {
    if (!this.conteneurService.isUserConnectedWithPermissions()) return;
    
    this.loadUserContext();
    this.updateInterfaceForRole();
    this.setupFormSubscription();
    this.loadData();
  }

  ngOnDestroy(): void {
    this.subscriptions.forEach(sub => sub.unsubscribe());
    this.containerCache.clear();
  }

  private setupFormSubscription(): void {
    this.subscriptions.push(
      this.searchForm.valueChanges.pipe(
        debounceTime(300),
        distinctUntilChanged((prev, curr) => JSON.stringify(prev) === JSON.stringify(curr))
      ).subscribe(values => {
        const searchParams = {
          searchKey: values.keyword || '',
          codeDeclarant: values.codeDeclarant || '',
          dateDebut: values.startDate,
          dateFin: values.endDate,
          page: 0,
          size: this.pageSize
        };
        
        this.conteneurService.updateSearchParams(searchParams);
        this.loadData();
      })
    );

    this.subscriptions.push(
      this.conteneurService.searchParams$.subscribe(params => {
        this.currentPage = params.page;
        this.pageSize = params.size;
      })
    );
  }

  loadUserContext(): void {
    this.userRole = this.conteneurService.getCurrentUserRole();
    this.username = this.conteneurService.getCurrentUsername();
    this.isFilteredAccess = this.conteneurService.hasFilteredAccess();
    this.interface = this.conteneurService.getInterfaceConfig();
  }

  updateInterfaceForRole(): void {
    const codeDeclarantControl = this.searchForm.get('codeDeclarant');
    
    if (this.userRole === 'DECLARANT') {
      codeDeclarantControl?.disable();
      codeDeclarantControl?.setValue('');
    } else {
      codeDeclarantControl?.enable();
    }
  }

  loadData(): void {
    if (!this.conteneurService.isUserConnectedWithPermissions()) return;
    
    this.invalidateCache();
    this.loadConteneursData();
    
    // Charger immédiatement les statistiques sans délai
    this.loadStatistics();
  }

  loadConteneursData(): void {
    this.loading = true;
    const searchParams = this.conteneurService.getSearchParamsValue();
    
    this.subscriptions.push(
      this.conteneurService.getConteneursWithPaginationAndSearch(searchParams).subscribe({
        next: (response: PageResponse<AffectationConteneur>) => {
          if (response?.data) {
            this.declarations = response.data;
            this.totalElements = response.page.totalElements;
            this.totalPages = response.page.totalPages;
            this.currentPage = response.page.pageNumber;
            
            // Calcul immédiat des types pour éviter le délai
            this.calculateAndUpdateChartTypes();
          } else {
            this.resetDataToEmpty();
          }
          this.loading = false;
        },
        error: () => {
          this.resetDataToEmpty();
          this.loading = false;
        }
      })
    );
  }

  loadStatistics(): void {
    const searchParams = this.conteneurService.getSearchParamsValue();
    
    this.subscriptions.push(
      this.conteneurService.getStatistiquesConteneurs(searchParams).subscribe({
        next: (stats: any) => {
          this.statistics = {
            totalConteneurs: stats.totalConteneurs || 0,
            conteneursEnAttente: stats.conteneursEnAttente || 0,
            conteneursSortis: stats.conteneursSortis || 0,
            pourcentageSortie: stats.pourcentageSortie || 0
          };
          
          this.chartData.conteneursByStatus = [
            { name: 'En attente', value: stats.conteneursEnAttente || 0, color: '#ffc107' },
            { name: 'Sortis', value: stats.conteneursSortis || 0, color: '#28a745' }
          ];
        },
        error: () => {
          this.statistics = {
            totalConteneurs: 0,
            conteneursEnAttente: 0,
            conteneursSortis: 0,
            pourcentageSortie: 0
          };
        }
      })
    );
  }

  // Calcul ultra-optimisé des types de conteneurs
  // Remplacez la méthode calculateAndUpdateChartTypes() par cette version corrigée :
private calculateAndUpdateChartTypes(): void {
  if (!this.declarations?.length) return;

  let type20 = 0;
  let type40 = 0;

  // Logique de détection plus précise
  for (const declaration of this.declarations) {
    if (declaration.detailAffectationConteneurDtos) {
      for (const detail of declaration.detailAffectationConteneurDtos) {
        
        // Méthode 1: Vérifier le champ typeConteneur en priorité
        if (detail.typeConteneur) {
          const typeStr = String(detail.typeConteneur).toLowerCase();
          
          if (typeStr.includes('40') || typeStr === '40' || typeStr === '40ft' || typeStr === '40 pieds') {
            type40++;
            continue;
          }
          
          if (typeStr.includes('20') || typeStr === '20' || typeStr === '20ft' || typeStr === '20 pieds') {
            type20++;
            continue;
          }
        }
        
        // Méthode 2: Vérifier le numéro de conteneur
        if (detail.numeroConteneur) {
          const numeroStr = String(detail.numeroConteneur).toLowerCase();
          
          if (numeroStr.includes('40')) {
            type40++;
            continue;
          }
          
          if (numeroStr.includes('20')) {
            type20++;
            continue;
          }
        }
        
        // Méthode 3: Heuristique basée sur le poids (plus conservatrice)
        const poids = parseFloat(String(detail.poidNet || 0));
        
        // Si aucune indication claire, considérer comme 20 pieds par défaut
        // (puisque vous dites que vous n'avez que des 20 pieds)
        if (poids > 25000) { // Seuil plus élevé pour 40 pieds
          type40++;
        } else {
          type20++;
        }
      }
    }
  }

  // Mise à jour immédiate
  this.chartData.conteneursByType = [
    { name: '20 pieds', value: type20, color: '#007bff' },
    { name: '40 pieds', value: type40, color: '#28a745' }
  ];

  // Log pour debug (temporaire)
  console.log('Types détectés:', { type20, type40, total: type20 + type40 });
}
  // Navigation optimisée
  onPageChange(page: number): void {
    this.conteneurService.updateSearchParams({ page });
    this.loadConteneursData();
  }

  onPageSizeChange(event: Event): void {
    const newSize = parseInt((event.target as HTMLSelectElement).value, 10);
    this.conteneurService.updateSearchParams({ size: newSize, page: 0 });
    this.loadConteneursData();
  }

  resetFilters(): void {
    const baseForm = {
      keyword: '',
      startDate: this.getDefaultStartDate(),
      endDate: new Date()
    };
    
    if (this.userRole === 'DECLARANT') {
      this.searchForm.reset({ ...baseForm, codeDeclarant: '' });
      this.searchForm.get('codeDeclarant')?.disable();
    } else {
      this.searchForm.reset({ ...baseForm, codeDeclarant: '' });
      this.searchForm.get('codeDeclarant')?.enable();
    }
    
    this.loadData();
  }

  // Cache optimisé pour les conteneurs uniques
  getUniqueContainers(): any[] {
    const now = Date.now();
    const cacheKey = `containers_${this.declarations.length}_${this.currentPage}`;
    
    // Vérifier le cache
    if (this.containerCache.has(cacheKey) && (now - this.cacheTimestamp) < this.CACHE_DURATION) {
      return this.containerCache.get(cacheKey);
    }

    if (!this.declarations?.length) return [];

    const containerMap = new Map();
    
    for (const declaration of this.declarations) {
      if (declaration.detailAffectationConteneurDtos) {
        for (const detail of declaration.detailAffectationConteneurDtos) {
          const key = detail.numeroConteneur;
          
          if (containerMap.has(key)) {
            containerMap.get(key).count++;
          } else {
            containerMap.set(key, {
              numeroConteneur: detail.numeroConteneur,
              uuid: detail.uuid,
              poidNet: detail.poidNet || 0,
              count: 1,
              parentData: declaration
            });
          }
        }
      }
    }

    const result = Array.from(containerMap.values());
    
    // Mise en cache
    this.containerCache.set(cacheKey, result);
    this.cacheTimestamp = now;
    
    return result;
  }

  getContainersForRDV(rdvUuid: string): any[] {
    const rdv = this.declarations.find(d => d.uuid === rdvUuid);
    if (!rdv?.detailAffectationConteneurDtos) return [];

    const containerMap = new Map();
    
    for (const detail of rdv.detailAffectationConteneurDtos) {
      const key = detail.numeroConteneur;
      if (containerMap.has(key)) {
        containerMap.get(key).count++;
      } else {
        containerMap.set(key, { ...detail, count: 1 });
      }
    }

    return Array.from(containerMap.values());
  }

  // Méthodes pour le template (calculées à la volée - plus rapide que le cache pour ces petits calculs)
  getTotalContainerTypes(): number {
    return this.chartData.conteneursByType.reduce((total, item) => total + item.value, 0);
  }

  getTotalContainerStatus(): number {
    return this.chartData.conteneursByStatus.reduce((total, item) => total + item.value, 0);
  }

  // Méthodes utilitaires minimales
  formatDate(date: Date | string | null | undefined): string {
    if (!date) return 'Non défini';
    
    try {
      const dateObj = typeof date === 'string' ? new Date(date) : date;
      return isNaN(dateObj.getTime()) ? 'Date invalide' : 
        dateObj.toLocaleDateString('fr-FR', {
          day: '2-digit',
          month: '2-digit', 
          year: 'numeric',
          hour: '2-digit',
          minute: '2-digit'
        });
    } catch {
      return 'Erreur de format';
    }
  }

  getRoleDisplayName(): string {
    return this.conteneurService.getRoleDisplayName();
  }

  canModifyCodeDeclarant(): boolean {
    return this.conteneurService.canModifyCodeDeclarant();
  }

  // Modal
  openModal(content: any, statut: any): void {
    this.title = "Détails de l'affectation conteneur";
    this.modalService.open(content, { size: 'lg', centered: true });
    this.parentProperty = statut;
  }

  // Export optimisé
  exportContainerData(): void {
    const containers = this.getUniqueContainers();
    
    if (!containers.length) return;

    const exportData = containers.map(container => ({
      'Numéro Conteneur': container.numeroConteneur,
      'Référence RDV': container.parentData.reference,
      'Chauffeur': container.parentData.nomcompletDriver,
      'Destination': container.parentData.destination,
      'Commune': container.parentData.commune,
      'Compagnie': container.parentData.compagnie,
      'Poids Net': container.poidNet
    }));

    const blob = new Blob([JSON.stringify(exportData, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `conteneurs_sortis_${new Date().toISOString().split('T')[0]}.json`;
    link.click();
    URL.revokeObjectURL(url);
  }

  refreshData(): void {
    this.loadData();
  }

  // TrackBy pour optimiser ngFor
  trackByName(index: number, item: any): string {
    return item?.name || index.toString();
  }

  trackByContainer(index: number, container: any): string {
    return container?.uuid || container?.numeroConteneur || index.toString();
  }

  // Méthodes privées optimisées
  private getDefaultStartDate(): Date {
    const date = new Date();
    date.setMonth(date.getMonth() - 1);
    return date;
  }

  private resetDataToEmpty(): void {
    this.declarations = [];
    this.totalElements = 0;
    this.totalPages = 0;
    this.currentPage = 0;
  }

  private invalidateCache(): void {
    this.containerCache.clear();
    this.cacheTimestamp = 0;
  }
}