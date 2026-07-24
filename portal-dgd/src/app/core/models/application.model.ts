export interface PortalApplication {
  id: string;
  name: string;
  description: string;
  url: string;
  icon: string;
  accent: string;
  category: 'metier' | 'admin';
  /** Rôles realm autorisés — au moins un requis */
  roles: string[];
  /** Client Keycloak de l'application cible (SSO) */
  clientId?: string;
  /** Accès uniquement via le portail (pas de login direct sur l'app) */
  portalOnly?: boolean;
  external?: boolean;
}

export const SYSTEM_ROLES = new Set([
  'offline_access',
  'uma_authorization',
  'default-roles-douanes',
]);

export const ROLE_LABELS: Record<string, string> = {
  SUPER_ADMIN: 'Super administrateur',
  ADMIN: 'Administrateur',
  DIS: 'DIS',
  DG: 'Directeur général',
  DGA: 'Directeur général adjoint',
  DOUANE: 'Agent douane',
  CHECK_DOUANE: 'Contrôle douane',
  SUIVI_DOUANE: 'Suivi douane',
  GUCEG: 'Agent GUCEG',
  SUIVI_GUCEG: 'Suivi GUCEG',
  DECLARANT: 'Déclarant',
  OPERATOR: 'Opérateur',
  SDT: 'Service des transports',
  CHEF_BUREAU_PARC: 'Chef bureau parc',
  CHEF_LIVREUR: 'Chef livreur',
  LIVREUR: 'Livreur',
  CKT: 'Compagnie transport',
  CHAUFFEUR: 'Chauffeur',
  DRIVER: 'Conducteur',
};
