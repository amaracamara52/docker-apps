import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, of, throwError, map } from 'rxjs';
import { environment } from 'src/environments/environment';
import { AffectationConteneur } from 'src/models/AffectationConteneur';
import { PageResponse } from 'src/models/PageResponse';
import { tap, catchError } from 'rxjs/operators';

export interface PageDataDto<T> {
  data: T[];
  page: {
    totalElements: number;
    totalPages: number;
    pageNumber: number;
    size: number;
  };
}

@Injectable({
  providedIn: 'root'
})
export class ConteneurService {
  private readonly BASE_URL = `${environment.defaultauth}`;

  // État de recherche centralisé
  private searchParamsSubject = new BehaviorSubject<any>({
    searchKey: "",
    codeDeclarant: "",
    dateDebut: null,   
    dateFin: null,     
    page: 0,
    size: 20
  });

  searchParams$ = this.searchParamsSubject.asObservable();

  constructor(private http: HttpClient) { }

  // ✅ MÉTHODE getHeaders() MANQUANTE AJOUTÉE
  private getHeaders(): HttpHeaders {
    const token = sessionStorage.getItem('token');
    let headers = new HttpHeaders({
      'Content-Type': 'application/json'
    });

    if (token) {
      // Nettoyer le token des guillemets si présents
      const cleanToken = token.replace(/"/g, '');
      headers = headers.set('Authorization', `Bearer ${cleanToken}`);
    }

    return headers;
  }

  // ✅ MÉTHODES EXISTANTES CONSERVÉES
  getConteneurs(reference: string): Observable<AffectationConteneur> {
    return this.http.get<AffectationConteneur>(`${this.BASE_URL}/conteneur/${reference}`, {
      headers: this.getHeaders()
    });
  }

  getConteneeurByDeclaration(uuid: string): Observable<AffectationConteneur> {
    return this.http.get<AffectationConteneur>(`${this.BASE_URL}/conteneurbydec/${uuid}`, {
      headers: this.getHeaders()
    });
  }

  getConteneurAffectation(): Observable<AffectationConteneur> {
    return this.http.get<AffectationConteneur>(`${this.BASE_URL}/conteneur`, {
      headers: this.getHeaders()
    });
  }

  getByScan(numero: string): Observable<AffectationConteneur> {
    return this.http.get<AffectationConteneur>(`${this.BASE_URL}/conteneur/scan/${numero}`, {
      headers: this.getHeaders()
    });
  }

  constationDeSortie(numero: string): Observable<AffectationConteneur> {
    return this.http.get<AffectationConteneur>(`${this.BASE_URL}/conteneur/constationDeSortie/${numero}`, {
      headers: this.getHeaders()
    });
  }

  addConteneur(conteneur: AffectationConteneur): Observable<AffectationConteneur> {
    return this.http.post<AffectationConteneur>(`${this.BASE_URL}/conteneur`, conteneur, {
      headers: this.getHeaders()
    });
  }

  modifierChauffeur(conteneur: any): Observable<any> {
    return this.http.put(`${this.BASE_URL}/modifier-chauffeur`, conteneur, {
      headers: this.getHeaders()
    });
  }

  getConteneurDetails(numero: string): Observable<any> {
    return this.http.get(`${this.BASE_URL}/details/${numero}`, {
      headers: this.getHeaders()
    });
  }

  // ✅ MÉTHODE PRINCIPALE CORRIGÉE
  getConteneursWithPaginationAndSearch(params: any): Observable<PageResponse<AffectationConteneur>> {
    console.log('🔍 Paramètres reçus du frontend:', params);
    
    const userRole = this.getCurrentUserRole();
    const currentUser = this.getCurrentUsername();
    
    console.log('👤 Utilisateur actuel:', { 
      username: currentUser,
      role: userRole
    });

    let httpParams = new HttpParams();
    
    let effectiveCodeDeclarant = '';
    
    switch (userRole) {
      case 'DG':
        effectiveCodeDeclarant = params.codeDeclarant || '';
        console.log('🔑 DG - Code déclarant demandé:', effectiveCodeDeclarant);
        break;
        
      case 'DECLARANT':
        effectiveCodeDeclarant = params.codeDeclarant || '';
        console.log('🔒 DECLARANT - Backend gérera via token/session');
        break;
        
      case 'DOUANE':
        effectiveCodeDeclarant = params.codeDeclarant || '';
        console.log('🛂 DOUANE - Code déclarant demandé:', effectiveCodeDeclarant);
        break;

        case 'CHEF_LIVREUR':
        effectiveCodeDeclarant = params.codeDeclarant || '';
        console.log('⚙️ chief livreur - Code déclarant demandé:', effectiveCodeDeclarant);
        break;
      case 'ADMIN':
        effectiveCodeDeclarant = params.codeDeclarant || '';
        console.log('⚙️ ADMIN - Code déclarant demandé:', effectiveCodeDeclarant);
        break;
        
      default:
        console.warn('⚠️ Rôle non reconnu:', userRole);
        effectiveCodeDeclarant = '';
    }
    
    const backendParams: { [key: string]: any } = {
      searchKey: params.keyword || params.searchKey || params.search || '',
      codeDeclarant: effectiveCodeDeclarant,
      dateDebut: params.startDate || params.dateDebut,
      dateFin: params.endDate || params.dateFin,
      page: params.page || 0,
      size: params.size || 20
    };
    
    console.log('🔄 Paramètres mappés pour le backend (avec rôle):', backendParams);
    
    Object.keys(backendParams).forEach(key => {
      const value = backendParams[key];
      
      if (value !== null && value !== undefined && value !== '') {
        if (key === 'dateDebut' || key === 'dateFin') {
          const date = new Date(value);
          if (!isNaN(date.getTime())) {
            const formattedDate = date.toISOString().split('T')[0];
            httpParams = httpParams.set(key, formattedDate);
            console.log(`📅 Date ${key} formatée:`, formattedDate);
          }
        } else {
          httpParams = httpParams.set(key, value.toString());
        }
      }
    });

    const endpoint = `${this.BASE_URL}/search`;
    const fullUrl = `${endpoint}?${httpParams.toString()}`;
    
    console.log('🌐 URL complète:', fullUrl);
    console.log('👤 Requête envoyée avec le rôle:', userRole);
    
    return this.http.get<any>(endpoint, { 
      params: httpParams,
      headers: this.getHeaders()
    })
      .pipe(
        tap((response: any) => {
          console.log('📦 Réponse brute du backend pour le rôle', userRole, ':', response);
          console.log('📊 Structure de la réponse:', {
            hasData: !!response?.data,
            dataLength: response?.data?.length || 0,
            hasPage: !!response?.page,
            totalElements: response?.page?.totalElements || 0,
            totalPages: response?.page?.totalPages || 0
          });
        }),
        map((response: any) => {
          if (response && response.data && response.page) {
            return {
              data: response.data,
              page: {
                pageNumber: response.page.pageNumber,
                size: response.page.size,
                totalElements: response.page.totalElements,
                totalPages: response.page.totalPages
              }
            } as PageResponse<AffectationConteneur>;
          } else {
            console.warn('⚠️ Structure de réponse inattendue:', response);
            return {
              data: [],
              page: {
                pageNumber: 0,
                size: 20,
                totalElements: 0,
                totalPages: 0
              }
            } as PageResponse<AffectationConteneur>;
          }
        }),
        catchError((error: any) => {
          console.error('❌ Erreur lors de la recherche de conteneurs pour le rôle', userRole, ':', error);
          
          if (error.status) {
            console.error(`❌ Status HTTP: ${error.status}`);
            console.error(`❌ URL: ${error.url}`);
            console.error(`❌ Message: ${error.message}`);
            
            if (error.status === 404) {
              console.error('❌ Endpoint non trouvé - Vérifiez que /search existe');
            } else if (error.status === 400) {
              console.error('❌ Paramètres invalides:', error.error);
            } else if (error.status === 500) {
              console.error('❌ Erreur serveur - Vérifiez les logs du backend');
            } else if (error.status === 403) {
              console.error('❌ Accès refusé - Vérifiez les permissions pour le rôle:', userRole);
            }
          }
          
          return of({
            data: [],
            page: {
              pageNumber: 0,
              size: 20,
              totalElements: 0,
              totalPages: 0
            }
          } as PageResponse<AffectationConteneur>);
        })
      );
  }

  getStatistiquesConteneurs(params: any = {}): Observable<any> {
    const userRole = this.getCurrentUserRole();
    const currentUser = this.getCurrentUsername();
    
    let httpParams = new HttpParams();
    
    let effectiveCodeDeclarant = '';
    
    switch (userRole) {
      case 'DG':
        effectiveCodeDeclarant = params.codeDeclarant || '';
        break;
      case 'DECLARANT':
        effectiveCodeDeclarant = params.codeDeclarant || '';
        break;
      case 'DOUANE':
        effectiveCodeDeclarant = params.codeDeclarant || '';
        break;
        case 'CHEF_LIVREUR':
        effectiveCodeDeclarant = params.codeDeclarant || '';
        break;
      case 'ADMIN':
        effectiveCodeDeclarant = params.codeDeclarant || '';
        break;
    }
    
    if (effectiveCodeDeclarant) {
      httpParams = httpParams.set('codeDeclarant', effectiveCodeDeclarant);
    }
    if (params.startDate || params.dateDebut) {
      const date = new Date(params.startDate || params.dateDebut);
      if (!isNaN(date.getTime())) {
        httpParams = httpParams.set('dateDebut', date.toISOString().split('T')[0]);
      }
    }
    if (params.endDate || params.dateFin) {
      const date = new Date(params.endDate || params.dateFin);
      if (!isNaN(date.getTime())) {
        httpParams = httpParams.set('dateFin', date.toISOString().split('T')[0]);
      }
    }
    
    console.log('📊 Appel statistiques avec rôle:', { userRole, effectiveCodeDeclarant, params: httpParams.toString() });
    
    const endpoint = `${this.BASE_URL}/statistiques`;
    
    return this.http.get<any>(endpoint, { 
      params: httpParams,
      headers: this.getHeaders()
    })
      .pipe(
        tap((response: any) => {
          console.log('📈 Statistiques reçues pour le rôle', userRole, ':', response);
        }),
        catchError((error: any) => {
          console.warn('⚠️ Endpoint statistiques non disponible pour le rôle', userRole, ', utilisation de données par défaut');
          console.warn('⚠️ Erreur:', error.status, error.message);
          
          return of({
            totalConteneurs: 0,
            conteneursSortis: 0,
            conteneursEnAttente: 0,
            pourcentageSortie: 0,
            roleUtilisateur: userRole,
            codeDeclarantEffectif: effectiveCodeDeclarant
          });
        })
      );
  }

  updateSearchParams(newParams: any): void {
    const currentParams = this.searchParamsSubject.getValue();
    const updatedParams = { ...currentParams, ...newParams };
    
    console.log('🔄 Mise à jour des paramètres de recherche:', updatedParams);
    this.searchParamsSubject.next(updatedParams);
  }

  getSearchParamsValue(): any {
    return this.searchParamsSubject.getValue();
  }

  testConnection(): Observable<any> {
    const userRole = this.getCurrentUserRole();
    console.log('🧪 Test de connexion avec le backend pour le rôle:', userRole);
    
    const testParams = {
      page: 0,
      size: 1
    };
    
    return this.getConteneursWithPaginationAndSearch(testParams)
      .pipe(
        tap((response) => {
          console.log('✅ Test de connexion réussi pour le rôle', userRole, ':', response);
        }),
        catchError((error) => {
          console.error('❌ Test de connexion échoué pour le rôle', userRole, ':', error);
          throw error;
        })
      );
  }

  getCurrentUserRole(): string {
    const role = sessionStorage.getItem('role') || '';
    return role.replace(/"/g, '');
  }

  getCurrentUsername(): string {
    const username = JSON.parse(sessionStorage.getItem('currentUser') || '""');
    return typeof username === 'string' ? username.replace(/"/g, '') : username;
  }

  isDG(): boolean {
    return this.getCurrentUserRole() === 'DG';
  }

  isDeclarant(): boolean {
    return this.getCurrentUserRole() === 'DECLARANT';
  }

  isDouane(): boolean {
    return this.getCurrentUserRole() === 'DOUANE';
  }
  isChefLivreur(): boolean {
    return this.getCurrentUserRole() === 'CHEF_LIVREUR';
  }

  isAdmin(): boolean {
    return this.getCurrentUserRole() === 'ADMIN';
  }

  hasFilteredAccess(): boolean {
    return this.isDeclarant();
  }

  getRoleDisplayName(): string {
    switch (this.getCurrentUserRole()) {
      case 'DG': return 'Directeur Général';
      case 'DECLARANT': return 'Déclarant';
      case 'DOUANE': return 'Douane';
      case 'CHEF_LIVREUR': return 'Chef de Livreur';
      case 'ADMIN': return 'Administrateur';
      default: return 'Utilisateur';
    }
  }

  canModifyCodeDeclarant(): boolean {
    return this.getCurrentUserRole() !== 'DECLARANT';
  }

  getInterfaceConfig(): {
    showCodeDeclarantFilter: boolean;
    showGlobalStatistics: boolean;
    contextTitle: string;
    contextMessage: string;
  } {
    const userRole = this.getCurrentUserRole();
    const username = this.getCurrentUsername();

    switch (userRole) {
      case 'DG':
        return {
          showCodeDeclarantFilter: true,
          showGlobalStatistics: true,
          contextTitle: 'Statistiques DG - Vue Globale',
          contextMessage: 'Accès à toutes les données ou filtrage par déclarant'
        };
        
      case 'DECLARANT':
        return {
          showCodeDeclarantFilter: false,
          showGlobalStatistics: false,
          contextTitle: 'Statistiques Déclarant',
          contextMessage: 'Vos conteneurs et données'
        };
        
      case 'DOUANE':
        return {
          showCodeDeclarantFilter: true,
          showGlobalStatistics: true,
          contextTitle: 'Statistiques Douane',
          contextMessage: 'Contrôle des conteneurs sortis'
        };
        case 'CHEF_LIVREUR':
        return {
          showCodeDeclarantFilter: true,
          showGlobalStatistics: true,
          contextTitle: 'Statistiques LIVREUR',
          contextMessage: 'Accès à toutes les données , filtrage par déclarant'
        };

      case 'ADMIN':
        return {
          showCodeDeclarantFilter: true,
          showGlobalStatistics: true,
          contextTitle: 'Statistiques Administrateur',
          contextMessage: 'Administration système'
        };
        
      default:
        return {
          showCodeDeclarantFilter: false,
          showGlobalStatistics: false,
          contextTitle: 'Statistiques',
          contextMessage: 'Accès limité'
        };
    }
  }

  isUserConnectedWithPermissions(): boolean {
    const hasToken = !!sessionStorage.getItem('token');
    const hasRole = !!this.getCurrentUserRole();
    const hasUsername = !!this.getCurrentUsername();
    
    console.log('🔐 Vérification permissions:', {
      hasToken,
      hasRole,
      hasUsername,
      role: this.getCurrentUserRole()
    });
    
    return hasToken && hasRole && hasUsername;
  }

  rechercherConteneursListeApurement(
    searchKey?: string, 
    codeDeclarant?: string, 
    page: number = 0, 
    size: number = 10,
    dateDebut?: string,
    dateFin?: string
  ): Observable<any> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (searchKey && searchKey.trim()) {
      params = params.set('key', searchKey.trim());
    }

    if (codeDeclarant && codeDeclarant.trim()) {
      params = params.set('codeDeclarant', codeDeclarant.trim());
    }

    if (dateDebut) {
      params = params.set('dateDebutSortie', dateDebut);
    }

    if (dateFin) {
      params = params.set('dateFinSortie', dateFin);
    }

    console.log('🔍 Recherche conteneurs avec params:', {
      searchKey,
      codeDeclarant,
      page,
      size,
      dateDebut,
      dateFin
    });

    return this.http.get<any>(`${this.BASE_URL}/conteneur/search`, { 
      params,
      headers: this.getHeaders()
    }).pipe(
      tap(response => {
        console.log('✅ Réponse API recherche conteneurs:', response);
      }),
      catchError(error => {
        console.error('❌ Erreur API recherche conteneurs:', error);
        return throwError(() => error);
      })
    );
  }
}