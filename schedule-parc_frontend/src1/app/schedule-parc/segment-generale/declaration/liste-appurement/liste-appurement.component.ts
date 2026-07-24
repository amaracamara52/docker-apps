import { Component ,OnInit, OnDestroy} from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { AffectationConteneur } from 'src/models/AffectationConteneur';
import { ConteneurService } from 'src/services/conteneur.service';
import { ModificationChauffeurComponent } from '../modification-chauffeur/modification-chauffeur.component';
import Swal from 'sweetalert2'; // ✅ IMPORT SWEETALERT2
import { Subject, debounceTime, distinctUntilChanged, takeUntil } from 'rxjs';

@Component({
  selector: 'app-liste-appurement',
  templateUrl: './liste-appurement.component.html',
  styleUrl: './liste-appurement.component.scss'
})
export class ListeAppurementComponent {
   declarations: any[] = [];
  loading = false;
  isSearching = false;
  page = 1;
  pageSize = 10;
  collectionSize = 0;
  totalPages = 0;
  searchForm: FormGroup;
  parentProperty = new AffectationConteneur();

  currentSearchKey = '';
  currentCodeDeclarant = '';
  isSearchMode = false;
   
  
  // Pour la destruction des observables
  private destroy$ = new Subject<void>();
  
  // Propriétés pour gérer les rôles
  currentUserRole: string = '';
  isDeclarant: boolean = false;
  
  // Propriété pour accéder à Math dans le template
  Math = Math;

  constructor(
    private conteneurService: ConteneurService,
    private modalService: NgbModal,
    private fb: FormBuilder
  ) {
     this.currentUserRole = this.conteneurService.getCurrentUserRole();
    this.isDeclarant = this.currentUserRole === 'DECLARANT';
    this.searchForm = this.fb.group({
      searchKey: [''],
      codeDeclarant: [{ 
        value: '', 
        disabled: this.isDeclarant  // Désactiver pour les déclarants
      }],
      dateDebut: [null],
      dateFin: [null]
    })
  }

  ngOnInit(): void {
    this.setDefaultDateRange();

    this.performAutoSearch();

     // RECHERCHE AUTOMATIQUE sur le champ searchKey
    this.searchForm.get('searchKey')?.valueChanges
      .pipe(
        debounceTime(300), // Réduit de 500ms à 300ms pour une meilleure réactivité
        distinctUntilChanged(), // Ne déclencher que si la valeur change
        takeUntil(this.destroy$) // Se désabonner à la destruction du composant
      )
      .subscribe((searchValue: string) => {
        console.log('Recherche automatique déclenchée:', searchValue);
        this.performAutoSearch();
      });
    
    // RECHERCHE AUTOMATIQUE sur le champ codeDeclarant (seulement si pas déclarant)
    if (!this.isDeclarant) {
      this.searchForm.get('codeDeclarant')?.valueChanges
        .pipe(
          debounceTime(300), // Réduit de 500ms à 300ms pour une meilleure réactivité
          distinctUntilChanged(),
          takeUntil(this.destroy$)
        )
        .subscribe((codeValue: string) => {
          console.log('Recherche automatique par code déclarant:', codeValue);
          this.performAutoSearch();
        });
    }
  }
ngOnDestroy(): void {
    // Nettoyer les observables
    this.destroy$.next();
    this.destroy$.complete();
  }

  private setDefaultDateRange(): void {
    const today = new Date();
    const firstDayOfMonth = new Date(today.getFullYear(), today.getMonth(), 1);
    
    // Convertir en format NgbDate
    const dateDebut = {
      year: firstDayOfMonth.getFullYear(),
      month: firstDayOfMonth.getMonth() + 1,
      day: firstDayOfMonth.getDate()
    };
    
    const dateFin = {
      year: today.getFullYear(),
      month: today.getMonth() + 1,
      day: today.getDate()
    };
    
    this.searchForm.patchValue({
      dateDebut: dateDebut,
      dateFin: dateFin
    });

    this.loadDeclarations1();
  }
  performAutoSearch(): void {
    // Éviter de déclencher la recherche si elle est déjà en cours
    if (this.loading || this.isSearching) {
      return;
    }

    const formValues = this.searchForm.getRawValue(); // getRawValue() pour inclure les champs désactivés
    
    // Vérifier si on a au moins un critère valide
    const hasValidCriteria = 
      formValues.searchKey?.trim() || 
      formValues.codeDeclarant?.trim() ||
      (formValues.dateDebut && formValues.dateDebut.year && formValues.dateDebut.month && formValues.dateDebut.day) ||
      (formValues.dateFin && formValues.dateFin.year && formValues.dateFin.month && formValues.dateFin.day);

    if (!hasValidCriteria) {
      // Si aucun critère valide, revenir au mode normal
      this.isSearchMode = false;
      this.loadDeclarations1();
      return;
    }

    this.isSearching = true;
    this.loading = true;
    this.page = 1; // Remettre à la première page
    this.isSearchMode = true;

    const criteria = this.buildSearchCriteria(0);

    this.conteneurService.rechercherConteneursListeApurement(
      criteria.searchKey,
      criteria.codeDeclarant,
      criteria.page,
      criteria.pageSize,
      criteria.dateDebut,
      criteria.dateFin
    ).subscribe({
      next: (response) => {
        this.handleSearchResponse(response);
        this.currentSearchKey = formValues.searchKey || '';
        this.currentCodeDeclarant = formValues.codeDeclarant || '';
        this.isSearching = false;
        console.log('Recherche automatique réussie:', response);
      },
      error: (error) => {
        console.error('Erreur lors de la recherche automatique:', error);
        this.declarations = [];
        this.collectionSize = 0;
        this.totalPages = 0;
        this.loading = false;
        this.isSearching = false;
        this.afficherMessageErreur('Erreur lors de la recherche. Veuillez réessayer.');
      }
    });
  }
  // loadDeclarations(): void {
  //   this.loading = true;
  //   this.conteneurService.getConteneurAffectation().subscribe({
  //     next: (data: any) => {
  //       this.declarations = data;
  //       console.log(this.declarations);
  //       this.collectionSize = data.length;
  //       this.loading = false;
  //     },
  //     error: (error) => {
  //       console.error('Erreur lors du chargement des déclarations', error);
  //       this.loading = false;
  //     }
  //   });
  // }

  get paginatedDeclarations(): AffectationConteneur[] {
    // Les données sont déjà paginées par le serveur, pas besoin de pagination côté client
    return this.declarations;
  }

  // Gestion de la pagination
  onPageChange(newPage: number): void {
    this.page = newPage;
    
    if (this.isSearchMode) {
      this.performSearchWithPagination();
    } else {
      this.loadDeclarations1();
    }
  }

  onPageSizeChange(): void {
    this.page = 1;
    if (this.isSearchMode) {
      this.performSearchWithPagination();
    } else {
      this.loadDeclarations1();
    }
  }

  private performSearchWithPagination(): void {
    if (this.loading || this.isSearching) {
      return;
    }

    const criteria = this.buildSearchCriteria(this.page - 1);

    this.loading = true;
    this.conteneurService.rechercherConteneursListeApurement(
      criteria.searchKey,
      criteria.codeDeclarant,
      criteria.page,
      criteria.pageSize,
      criteria.dateDebut,
      criteria.dateFin
    ).subscribe({
      next: (response) => {
        this.handleSearchResponse(response);
        this.loading = false;
      },
      error: (error) => {
        console.error('Erreur lors de la pagination:', error);
        this.declarations = [];
        this.collectionSize = 0;
        this.totalPages = 0;
        this.loading = false;
        this.afficherMessageErreur('Erreur lors de la pagination. Veuillez réessayer.');
      }
    });
  }

// MÉTHODE MODIFIÉE : Recherche manuelle (bouton)
  onSearch(): void {
    if (this.isSearching) {
      return; // Éviter les recherches multiples
    }
    this.performAutoSearch();
  }
  

   resetSearch(): void {
    console.log('🔄 Réinitialisation de la recherche');
    
    // Réinitialiser les états
    this.isSearching = false;
    this.loading = false;
    this.isSearchMode = false;
    
    this.searchForm.patchValue({
      searchKey: '',
      codeDeclarant: this.isDeclarant ? this.searchForm.get('codeDeclarant')?.value : '',
      dateDebut: null,
      dateFin: null
    });
    
    this.currentSearchKey = '';
    if (!this.isDeclarant) {
      this.currentCodeDeclarant = '';
    }
    this.page = 1;
    this.declarations = [];
    this.collectionSize = 0;
    this.totalPages = 0;
    
    // Recharger les données par défaut
    this.loadDeclarations1();
  }

  private loadDeclarations1(): void {
    this.loading = true;
    this.isSearchMode = false;
    
    this.conteneurService.rechercherConteneursListeApurement(
      '',
      '',
      this.page - 1, // Convertir en base 0
      this.pageSize,
      '',
      ''
    ).subscribe({
      next: (response) => {
        this.handleSearchResponse(response);
        console.log('Chargement initial réussi:', response);
      },
      error: (error) => {
        console.error('Erreur lors du chargement des déclarations:', error);
        this.declarations = [];
        this.collectionSize = 0;
        this.totalPages = 0;
        this.loading = false;
        this.afficherMessageErreur('Erreur lors du chargement des données. Veuillez réessayer.');
      }
    });
  }

  // Méthode utilitaire pour construire les critères de recherche
  private buildSearchCriteria(page: number = 0): { searchKey: string, codeDeclarant: string, page: number, pageSize: number, dateDebut: string, dateFin: string } {
    const formValues = this.searchForm.getRawValue();
    
    // Préparer les dates pour l'API
    let dateDebutStr = '';
    let dateFinStr = '';
    
    if (formValues.dateDebut) {
      const dateDebut = formValues.dateDebut;
      if (dateDebut.year && dateDebut.month && dateDebut.day) {
        dateDebutStr = `${dateDebut.year}-${String(dateDebut.month).padStart(2, '0')}-${String(dateDebut.day).padStart(2, '0')}`;
      }
    }
    
    if (formValues.dateFin) {
      const dateFin = formValues.dateFin;
      if (dateFin.year && dateFin.month && dateFin.day) {
        dateFinStr = `${dateFin.year}-${String(dateFin.month).padStart(2, '0')}-${String(dateFin.day).padStart(2, '0')}`;
      }
    }

    return {
      searchKey: formValues.searchKey?.trim() || '',
      codeDeclarant: formValues.codeDeclarant?.trim() || '',
      page: page,
      pageSize: this.pageSize,
      dateDebut: dateDebutStr,
      dateFin: dateFinStr
    };
  }
  openDetailsModal(content: any, declaration: AffectationConteneur): void {
    this.parentProperty = declaration;
    console.log(declaration);
    this.modalService.open(content, { size: 'xl', centered: true });
  }

  private handleSearchResponse(response: any): void {
    console.log('Réponse API reçue:', response);
    
    if (Array.isArray(response)) {
      // Réponse directe sous forme de tableau
      this.declarations = response;
      this.collectionSize = response.length;
      this.totalPages = Math.ceil(response.length / this.pageSize);
    } else if (response && response.data && Array.isArray(response.data)) {
      // Réponse avec structure {data: [...], page: {...}}
      this.declarations = response.data;
      
      if (response.page) {
        this.collectionSize = response.page.totalElements || response.data.length;
        this.totalPages = response.page.totalPages || Math.ceil(this.collectionSize / this.pageSize);
      } else {
        this.collectionSize = response.data.length;
        this.totalPages = Math.ceil(this.collectionSize / this.pageSize);
      }
    } else if (response && typeof response === 'object') {
      // Réponse unique sous forme d'objet
      this.declarations = [response];
      this.collectionSize = 1;
      this.totalPages = 1;
    } else {
      // Aucune donnée
      this.declarations = [];
      this.collectionSize = 0;
      this.totalPages = 0;
    }
    
    console.log('Données traitées:', {
      declarations: this.declarations.length,
      collectionSize: this.collectionSize,
      totalPages: this.totalPages,
      currentPage: this.page
    });
    
    this.loading = false;
  }
  hasActiveFilters(): boolean {
    const formValues = this.searchForm.getRawValue();
    return !!(formValues.searchKey?.trim() || formValues.codeDeclarant?.trim());
  }
   getSearchSummary(): string {
    const formValues = this.searchForm.getRawValue();
    const criteria = [];
    
    if (formValues.searchKey?.trim()) {
      criteria.push(`Recherche: "${formValues.searchKey}"`);
    }
    if (formValues.codeDeclarant?.trim()) {
      criteria.push(`Code déclarant: "${formValues.codeDeclarant}"`);
    }
    
    return criteria.join(' - ');
  }
  openConteneurModal(content: any, declaration: AffectationConteneur): void {
    this.parentProperty = declaration;
    console.log(declaration);
    this.modalService.open(content, { size: 'xl', centered: true });
  }

  closeModal(): void {
    this.modalService.dismissAll();
  }

  // ✅ MÉTHODE POUR LA MODIFICATION DU CHAUFFEUR AVEC SWEETALERT
  ouvrirModificationChauffeur(declaration: AffectationConteneur) {
    console.log('Ouverture modification pour:', declaration);
    
    if (declaration.status === true) {
      this.afficherMessageErreur('Impossible de modifier : ce conteneur est déjà sorti (statut validé)');
      return;
    }
    
    this.conteneurService.getConteneurDetails(declaration.numero).subscribe({
      next: (conteneurDetails) => {
        if (conteneurDetails.status === true) {
          this.afficherMessageErreur('Impossible de modifier : ce conteneur est déjà sorti');
          return;
        }
        
        // Filtrer les doublons avec typage explicite
        let conteneurs: any[] = conteneurDetails.detailAffectationConteneurDtos || [];
        
        // Supprimer les doublons basés sur numeroConteneur
        const conteneursSansDoublons = conteneurs.filter((conteneur: any, index: number, array: any[]) => {
          return array.findIndex((c: any) => c.numeroConteneur === conteneur.numeroConteneur) === index;
        });
        
        console.log('🔍 Conteneurs avant filtrage:', conteneurs.length);
        console.log('🔍 Conteneurs après filtrage:', conteneursSansDoublons.length);
        
        const modalRef = this.modalService.open(ModificationChauffeurComponent, {
          size: 'lg',
          centered: true,
          backdrop: 'static'
        });

        modalRef.componentInstance.conteneurData = {
          uuid: conteneurDetails.uuid,
          numero: conteneurDetails.numero,
          refDeclarant: conteneurDetails.referenceDeclaration,
          quittance: conteneurDetails.quittance,
          immatriculation: conteneurDetails.immarticulation,
          nomChauffeur: conteneurDetails.nomcompletDriver,
          phoneChauffeur: conteneurDetails.phoneDriver,
          permisChauffeur: conteneurDetails.permitDriver,
          commune: conteneurDetails.commune,
          destination: conteneurDetails.destination,
          status: conteneurDetails.status,
          referenceCompagnie: conteneurDetails.referenceCompagnie,
          referenceAGL: conteneurDetails.referenceBolorer,
          conteneurs: conteneursSansDoublons
        };

        modalRef.result.then(
          (result) => {
            if (result) {
              console.log('Modification réussie:', result);
             // this.loadDeclarations();
              this.afficherMessageSucces('Les informations du chauffeur ont été modifiées avec succès');
            }
          },
          () => {
            console.log('Modification annulée');
          }
        );
      },
      error: (error) => {
        console.error('Erreur lors de la récupération des détails:', error);
        this.afficherMessageErreur('Erreur lors de la récupération des informations du conteneur');
      }
    });
  }

  trackByNumero(index: number, declaration: any): any {
    return declaration ? declaration.numero : index;
  }
  // ✅ MÉTHODE POUR AFFICHER UN MESSAGE DE SUCCÈS AVEC SWEETALERT
  afficherMessageSucces(message: string) {
    Swal.fire({
      icon: 'success',
      title: 'Succès!',
      text: message,
      confirmButtonText: 'OK',
      confirmButtonColor: '#28a745',
      timer: 5000,
      timerProgressBar: true,
      showClass: {
        popup: 'animate__animated animate__fadeInDown'
      },
      hideClass: {
        popup: 'animate__animated animate__fadeOutUp'
      }
    });
  }

  // ✅ MÉTHODE POUR AFFICHER UN MESSAGE D'ERREUR AVEC SWEETALERT
  afficherMessageErreur(message: string) {
    Swal.fire({
      icon: 'error',
      title: 'Erreur!',
      text: message,
      confirmButtonText: 'OK',
      confirmButtonColor: '#dc3545',
      timer: 7000,
      timerProgressBar: true,
      showClass: {
        popup: 'animate__animated animate__fadeInDown'
      },
      hideClass: {
        popup: 'animate__animated animate__fadeOutUp'
      }
    });
  }

  // ✅ MÉTHODE OPTIONNELLE POUR AFFICHER UN MESSAGE D'AVERTISSEMENT
  afficherMessageAvertissement(message: string) {
    Swal.fire({
      icon: 'warning',
      title: 'Attention!',
      text: message,
      confirmButtonText: 'Compris',
      confirmButtonColor: '#ffc107',
      timer: 6000,
      timerProgressBar: true
    });
  }

  // ✅ MÉTHODE OPTIONNELLE POUR AFFICHER UN MESSAGE D'INFORMATION
  afficherMessageInfo(message: string) {
    Swal.fire({
      icon: 'info',
      title: 'Information',
      text: message,
      confirmButtonText: 'OK',
      confirmButtonColor: '#17a2b8',
      timer: 5000,
      timerProgressBar: true
    });
  }

  // ✅ MÉTHODE OPTIONNELLE POUR CONFIRMATION AVEC SWEETALERT
  confirmerAction(titre: string, message: string): Promise<boolean> {
    return Swal.fire({
      title: titre,
      text: message,
      icon: 'question',
      showCancelButton: true,
      confirmButtonColor: '#3085d6',
      cancelButtonColor: '#d33',
      confirmButtonText: 'Oui, confirmer',
      cancelButtonText: 'Annuler'
    }).then((result) => {
      return result.isConfirmed;
    });
  }
}