import { PortalApplication } from '../models/application.model';
import { environment } from '../../../environments/environment';

const env = environment as {
  portalUrl?: string;
  syrevUrl?: string;
  keycloak?: { url?: string };
};

/** Applications métiers — accès filtré par rôles realm, lancement via le portail */
export const PORTAL_APPLICATIONS: PortalApplication[] = [
  {
    id: 'syrev',
    name: 'SYREV',
    description: 'Schedule Parc — Planification et gestion du parc logistique',
    url: env.syrevUrl ?? 'http://192.168.4.143:8284/syrev',
    clientId: 'syrev-app',
    portalOnly: true,
    icon: 'syrev',
    accent: '#1a5276',
    category: 'metier',
    roles: [
      'SUPER_ADMIN', 'ADMIN', 'DIS', 'DG', 'DGA',
      'DOUANE',
      'SDT', 'OPERATOR', 'CHEF_BUREAU_PARC', 'CHEF_LIVREUR', 'LIVREUR',
      'CKT', 'CHAUFFEUR', 'DRIVER',
    ],
    external: true,
  },
  {
    id: 'syspay',
    name: 'SysPay',
    description: 'Paiements douaniers — GUCEG et suivi des transactions',
    url: 'http://localhost:4201',
    clientId: 'syspay-frontend',
    portalOnly: true,
    icon: 'syspay',
    accent: '#0e6655',
    category: 'metier',
    roles: [
      'SUPER_ADMIN', 'ADMIN', 'DIS', 'DG', 'DGA',
      'DOUANE', 'CHECK_DOUANE', 'SUIVI_DOUANE',
      'GUCEG', 'SUIVI_GUCEG', 'DECLARANT',
    ],
    external: true,
  },
  {
    id: 'keycloak-admin',
    name: 'Administration IAM',
    description: 'Console Keycloak — gestion des utilisateurs et des rôles',
    url: `${(env.keycloak?.url ?? 'http://192.168.4.143:8284').replace(/\/$/, '')}/admin/douanes/console`,
    icon: 'admin',
    accent: '#6c3483',
    category: 'admin',
    roles: ['SUPER_ADMIN', 'ADMIN', 'DIS'],
    external: true,
  },
];
