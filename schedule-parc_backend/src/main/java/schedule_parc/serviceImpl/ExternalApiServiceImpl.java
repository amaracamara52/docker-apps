package schedule_parc.serviceImpl;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import schedule_parc.mapper.Mapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import schedule_parc.domain.ConteneurAffectation;
import schedule_parc.domain.Utilisateur;
import schedule_parc.dto.ConteneurDataDto;
import schedule_parc.dto.ApiResponseDto;
import schedule_parc.dto.FiltreDto;
import schedule_parc.dto.ListeConteneursExterneDto;
import schedule_parc.dto.PageDto;
import schedule_parc.dto.StatistiqueDto;
import schedule_parc.dto.UserInfoDto;
import schedule_parc.enume.EnumRole;
import schedule_parc.repository.ConteneurAffectationRepository;
import schedule_parc.service.ExternalApiService;
import schedule_parc.service.UtilisateurService;
import schedule_parc.dto.TableauDeBordSimpleDto;
import schedule_parc.dto.ConteneurAffectationDto;
@Service
public class ExternalApiServiceImpl implements ExternalApiService {
    
    private static final Logger log = LoggerFactory.getLogger(ExternalApiServiceImpl.class);
    
    @Autowired
    private ConteneurAffectationRepository conteneurAffectationRepository;
    
    @Autowired
    private UtilisateurServiceImpl utilisateurService;
    
    @Override
    public ApiResponseDto getDataForExternalConsumption(
            String codeDeclarant,
            String startDate,
            String endDate,
            String destination,
            int page,
            int size) {
        
        log.info("=== API EXTERNE - DÉBUT ===");
        log.info("Paramètres: codeDeclarant={}, startDate={}, endDate={}, destination={}, page={}, size={}", 
                codeDeclarant, startDate, endDate, destination, page, size);
        
        try {
            // RÉCUPÉRATION DE L'UTILISATEUR COURANT
            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            UserInfoDto userInfo = createUserInfo(utilisateurCourant);
            log.info("Utilisateur courant: {} ({})", userInfo.getUsername(), userInfo.getRole());
            
            // DÉTERMINATION DU CODE DÉCLARANT À UTILISER
            String codeDeclarantFinal = determineCodeDeclarant(utilisateurCourant, codeDeclarant);
            log.info("Code déclarant final: {}", codeDeclarantFinal);
            
            // CONVERSION DES DATES
            Date dateDebut = parseDate(startDate);
            Date dateFin = parseDate(endDate);
            log.info("Dates converties - début: {}, fin: {}", dateDebut, dateFin);
            
            //  CALCUL DES STATISTIQUES
            StatistiqueDto statistiques = calculateStatistics(codeDeclarantFinal, dateDebut, dateFin);
            log.info("Statistiques calculées: Total={}, EnAttente={}, Sortis={}", 
                    statistiques.getTotalDesConteneurs(), 
                    statistiques.getTotalDesConteneurEnAttente(), 
                    statistiques.getTotalDesConteneurSortie());
            
            // RÉCUPÉRATION DE LA LISTE PAGINÉE
            ListeConteneursExterneDto listeConteneurs = getPagedContainers(
                codeDeclarantFinal, dateDebut, dateFin, destination, page, size);
            
            // AJOUT DES FILTRES À LA RÉPONSE
            FiltreDto filtre = new FiltreDto(codeDeclarantFinal, startDate, endDate, destination);
            listeConteneurs.setFiltre(filtre);
            List<ConteneurDataDto> conteneurDataDtos = listeConteneurs.getData();
           
            ApiResponseDto response = new ApiResponseDto(userInfo, statistiques, conteneurDataDtos);
            
            log.info("=== API EXTERNE - FIN SUCCÈS ===");
            return response;
            
        } catch (Exception e) {
            log.error("Erreur dans l'API externe: {}", e.getMessage());
            e.printStackTrace();
            
            // Retourner une réponse d'erreur minimale
            return createErrorResponse(e.getMessage());
        }
    }
    
    @Override
    public StatistiqueDto getStatisticsOnly(String codeDeclarant, String startDate, String endDate) {
        log.info("Récupération des statistiques uniquement");
        
        try {
            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            String codeDeclarantFinal = determineCodeDeclarant(utilisateurCourant, codeDeclarant);
            Date dateDebut = parseDate(startDate);
            Date dateFin = parseDate(endDate);
            
            return calculateStatistics(codeDeclarantFinal, dateDebut, dateFin);
            
        } catch (Exception e) {
            log.error("Erreur lors du calcul des statistiques: {}", e.getMessage());
            return new StatistiqueDto(0L, 0L, 0L);
        }
    }
    
    @Override
    public UserInfoDto getCurrentUserInfo() {
        log.info("Récupération des informations utilisateur uniquement");
        
        try {
            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            return createUserInfo(utilisateurCourant);
            
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des infos utilisateur: {}", e.getMessage());
            return new UserInfoDto("", "", "", "", "");
        }
    }
    
    @Override
    public boolean isServiceAvailable() {
        try {
            // Test simple de connectivité à la base de données
            Long count = conteneurAffectationRepository.count();
            log.info("Service disponible - {} conteneurs en base", count);
            return true;
        } catch (Exception e) {
            log.error("Service indisponible: {}", e.getMessage());
            return false;
        }
    }
    
    
    private UserInfoDto createUserInfo(Utilisateur utilisateur) {
        log.debug("Création des infos utilisateur pour: {}", utilisateur.getUsername());
        
        UserInfoDto userInfo = new UserInfoDto();
        userInfo.setNom(utilisateur.getNom() != null ? utilisateur.getNom() : "");
        userInfo.setPrenom(utilisateur.getPrenom() != null ? utilisateur.getPrenom() : "");
        userInfo.setUsername(utilisateur.getUsername() != null ? utilisateur.getUsername() : "");
        userInfo.setEmail(utilisateur.getEmail() != null ? utilisateur.getEmail() : "");
        
        // Récupération du rôle 
        if (utilisateur.getRoles() != null && !utilisateur.getRoles().isEmpty()) {
            userInfo.setRole(utilisateur.getRoles().get(0).toString());
        } else {
            userInfo.setRole("USER"); // Valeur par défaut
        }
        
        log.debug("Infos utilisateur créées: {}/{}", userInfo.getUsername(), userInfo.getRole());
        return userInfo;
    }
    
    private String determineCodeDeclarant(Utilisateur utilisateur, String codeDeclarantParam) {
        EnumRole roleUtilisateur = utilisateur.getRoles().get(0);
        
        log.debug("Détermination du code déclarant - Rôle: {}", roleUtilisateur);
        
        switch (roleUtilisateur) {
            case DG:
                // Le DG peut filtrer par le code déclarant fourni en paramètre
                if (codeDeclarantParam != null && !codeDeclarantParam.trim().isEmpty()) {
                    log.debug("DG avec filtre: {}", codeDeclarantParam);
                    return codeDeclarantParam.trim();
                } else {
                    log.debug("DG sans filtre - vue globale");
                    return null; 
                }
                
            case LIVREUR:
                // Le déclarant ne voit que ses propres données
                String codeDeclarant = null;
                if (utilisateur.getCodeDeclarant() != null) {
                    codeDeclarant = utilisateur.getCodeDeclarant();
                } else if (utilisateur.getDeclarant() != null) {
                    codeDeclarant = utilisateur.getDeclarant().getCodeDeclarant();
                }
                
                if (codeDeclarant == null) {
                    throw new RuntimeException("Utilisateur déclarant sans code déclarant associé");
                }
                
                log.debug("Déclarant - code fixé à: {}", codeDeclarant);
                return codeDeclarant;
                
            case DOUANE:
                // La douane peut voir globalement ou filtrer
                log.debug("Douane - vue globale ou filtrée");
                return codeDeclarantParam != null && !codeDeclarantParam.trim().isEmpty() ? 
                       codeDeclarantParam.trim() : null;
                
            default:
                // Autres rôles 
                log.debug("Autre rôle - vue globale");
                return codeDeclarantParam != null && !codeDeclarantParam.trim().isEmpty() ? 
                       codeDeclarantParam.trim() : null;
        }
    }
    
    private Date parseDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return null;
        }
        
        try {
            // Format attendu: yyyy-MM-dd
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            sdf.setLenient(false); 
            return sdf.parse(dateString.trim());
        } catch (ParseException e) {
            log.warn("Erreur parsing date '{}': {}", dateString, e.getMessage());
            return null;
        }
    }
    
    private StatistiqueDto calculateStatistics(String codeDeclarant, Date dateDebut, Date dateFin) {
        log.debug("Calcul des statistiques pour code: {}", codeDeclarant);
        
        try {
            Long totalConteneurs = 0L;
            Long totalEnAttente = 0L;
            Long totalSortis = 0L;
            Long totalglobale= 0L;
            
            if (codeDeclarant == null) {
                // Statistiques globales
                log.debug("Calcul statistiques globales");
                totalglobale = conteneurAffectationRepository.counttous();
                totalEnAttente = conteneurAffectationRepository.countConteneursEnAttenteGlobal();
                
                if (dateDebut != null && dateFin != null) {
                    totalSortis = conteneurAffectationRepository.countSortiesByDateRangeGlobal(dateDebut, dateFin);
                } else {
                    // Compter tous les conteneurs sortis
                    totalSortis = conteneurAffectationRepository.countConteneursEnSortieGlobal();
                }
                
                totalConteneurs = totalEnAttente + totalSortis;
                
            } else {
                // Statistiques par déclarant
                log.debug("Calcul statistiques pour déclarant: {}", codeDeclarant);
                totalEnAttente = conteneurAffectationRepository.countConteneursEnAttenteByDeclarant(codeDeclarant);
                
                if (dateDebut != null && dateFin != null) {
                    totalSortis = conteneurAffectationRepository.countSortiesByDateRange(dateDebut, dateFin, codeDeclarant);
                } else {
                    // Compter tous les conteneurs sortis pour ce déclarant
                    totalSortis = conteneurAffectationRepository.countConteneursEnSotieByDeclarant(codeDeclarant);
                }
                
                totalConteneurs = totalEnAttente + totalSortis;
            }
            
            log.debug("Statistiques calculées - Total: {}, En attente: {}, Sortis: {}", 
                    totalConteneurs, totalEnAttente, totalSortis);
            
            return new StatistiqueDto(totalConteneurs, totalEnAttente, totalSortis);
            
        } catch (Exception e) {
            log.error("Erreur calcul statistiques: {}", e.getMessage());
            return new StatistiqueDto(0L, 0L, 0L);
        }
    }
    
    
    private ListeConteneursExterneDto getPagedContainers(String codeDeclarant, Date dateDebut, Date dateFin, 
                                                        String destination, int page, int size) {
        log.debug("Récupération des conteneurs paginés");
        
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by("dateSortie").descending());
            
            Page<ConteneurAffectation> pageConteneurs;
            
            if (codeDeclarant == null) {
                // Vue globale
                log.debug("Recherche globale de conteneurs");
                pageConteneurs = conteneurAffectationRepository.findAllSorties(pageable);
            } else {
                // Vue par déclarant
                log.debug("Recherche conteneurs pour déclarant: {}", codeDeclarant);
                pageConteneurs = conteneurAffectationRepository.findSortiesByDeclarant(codeDeclarant, pageable);
            }
            
            // Conversion vers le format externe avec filtres optionnels
            List<ConteneurDataDto> conteneurData = pageConteneurs.getContent().stream()
                .filter(conteneur -> filterByDestination(conteneur, destination))
                .filter(conteneur -> filterByDateRange(conteneur, dateDebut, dateFin))
                .map(this::convertToConteneurDataDto)
                .collect(Collectors.toList());
            
            // Création du PageDto
            PageDto pageDto = new PageDto();
            pageDto.setSize(pageConteneurs.getSize());
            pageDto.setTotalElements(pageConteneurs.getTotalElements());
            pageDto.setTotalPages(pageConteneurs.getTotalPages());
            pageDto.setPageNumber(pageConteneurs.getNumber());
            
            log.debug("Conteneurs récupérés: {} sur {} total", conteneurData.size(), pageConteneurs.getTotalElements());
            
            return new ListeConteneursExterneDto(null, conteneurData, pageDto);
            
        } catch (Exception e) {
            log.error("Erreur récupération conteneurs: {}", e.getMessage());
            return new ListeConteneursExterneDto(null, new ArrayList<>(), new PageDto());
        }
    }
    
    private boolean filterByDestination(ConteneurAffectation conteneur, String destination) {
        if (destination == null || destination.trim().isEmpty()) {
            return true; // Pas de filtre
        }
        return conteneur.getDestination() != null && 
               conteneur.getDestination().toLowerCase().contains(destination.toLowerCase());
    }
    
    private boolean filterByDateRange(ConteneurAffectation conteneur, Date dateDebut, Date dateFin) {
        if (dateDebut == null && dateFin == null) {
            return true; // Pas de filtre de date
        }
        
        Date dateSortie = conteneur.getDateSortie();
        if (dateSortie == null) {
            return false;
        }
        
        if (dateDebut != null && dateSortie.before(dateDebut)) {
            return false;
        }
        
        if (dateFin != null && dateSortie.after(dateFin)) {
            return false;
        }
        
        return true;
    }
    
    private ConteneurDataDto convertToConteneurDataDto(ConteneurAffectation conteneur) {
        ConteneurDataDto dto = new ConteneurDataDto();
        
        // Récupération du numéro de conteneur (depuis les détails ou la référence)
        if (conteneur.getDetailAffectationConteneurs() != null && !conteneur.getDetailAffectationConteneurs().isEmpty()) {
            dto.setNumeroConteneur(conteneur.getDetailAffectationConteneurs().get(0).getNumeroConteneur());
        } else {
            dto.setNumeroConteneur(conteneur.getReference());
        }
        
        dto.setDestination(conteneur.getDestination() != null ? conteneur.getDestination() : "");
        dto.setChauffeur(conteneur.getNomcompletDriver() != null ? conteneur.getNomcompletDriver() : "");
        dto.setStatus(conteneur.isStatus());
        dto.setImatriculation(conteneur.getImmarticulation() != null ? conteneur.getImmarticulation() : "");
        dto.setReferenceRdv(conteneur.getReference() != null ? conteneur.getReference() : "");
        
        return dto;
    }
    
    private ApiResponseDto createErrorResponse(String errorMessage) {
        log.info("Création d'une réponse d'erreur: {}", errorMessage);
        
        UserInfoDto emptyUser = new UserInfoDto("", "", "", "", "");
        StatistiqueDto emptyStats = new StatistiqueDto(0L, 0L, 0L);
        ListeConteneursExterneDto emptyList = new ListeConteneursExterneDto();
        
        return new ApiResponseDto(emptyUser, emptyStats, emptyList.getData());
    }
    @Override
    public TableauDeBordSimpleDto getTableauDeBordSimple() {
        try {
            log.info("=== GÉNÉRATION TABLEAU DE BORD SIMPLE ===");
            
            // Récupération de l'utilisateur courant
            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);
            
            log.info("Utilisateur: {} - Rôle: {}", utilisateurCourant.getUsername(), roleUtilisateur);
            
            // Initialisation du tableau de bord
            TableauDeBordSimpleDto tableauDeBord = new TableauDeBordSimpleDto();
            
            // === CONFIGURATION UTILISATEUR ===
            UserInfoDto userInfo = new UserInfoDto();
            userInfo.setUsername(utilisateurCourant.getUsername());
            userInfo.setEmail(utilisateurCourant.getEmail());
            userInfo.setNom(utilisateurCourant.getNom());
            userInfo.setPrenom(utilisateurCourant.getPrenom());
            userInfo.setRole(roleUtilisateur.toString());
            
            tableauDeBord.setUser(userInfo);
            
            // === DÉTERMINATION DU CONTEXTE SELON LE RÔLE ===
            String codeDeclarantPourRequetes = null;
            boolean isGlobalView = false;
            
            switch (roleUtilisateur) {
                case DG:
                    // Le DG voit globalement tous les conteneurs
                    isGlobalView = true;
                    log.info("DG - Vue globale de tous les déclarants");
                    break;
                    
                case LIVREUR:
                    // Le déclarant ne voit que ses propres conteneurs
                    if (utilisateurCourant.getCodeDeclarant() != null) {
                        codeDeclarantPourRequetes = utilisateurCourant.getCodeDeclarant();
                    } else if (utilisateurCourant.getDeclarant() != null) {
                        codeDeclarantPourRequetes = utilisateurCourant.getDeclarant().getCodeDeclarant();
                    } else {
                        throw new RuntimeException("Utilisateur déclarant sans code déclarant associé");
                    }
                    log.info("LIVREUR - Accès restreint au code: {}", codeDeclarantPourRequetes);
                    break;
                    
                case DOUANE:
                    // Le douanier voit tous les conteneurs validés (sortis)
                    isGlobalView = true;
                    log.info("DOUANE - Vue de tous les conteneurs sortis");
                    break;
                    
                default:
                    throw new RuntimeException("Rôle non supporté pour le tableau de bord: " + roleUtilisateur);
            }
            
            // === CALCUL DES STATISTIQUES ===
            Long nombreConteneur, nombreConteneurEnAttente, nombreConteneurSortie;
            
            if (isGlobalView) {
                // Vue globale - toutes les données
                log.info("Calcul des statistiques globales");
                
                nombreConteneur = conteneurAffectationRepository.counttous();
                nombreConteneurEnAttente = conteneurAffectationRepository.countConteneursEnAttenteGlobal();
                nombreConteneurSortie = conteneurAffectationRepository.countConteneursEnSortieGlobal();
                
            } else {
                // Vue filtrée par déclarant
                log.info("Calcul des statistiques pour le déclarant: {}", codeDeclarantPourRequetes);
                
                nombreConteneur = conteneurAffectationRepository.countConteneursByDeclarant(codeDeclarantPourRequetes);
                nombreConteneurEnAttente = conteneurAffectationRepository.countConteneursEnAttenteByDeclarant(codeDeclarantPourRequetes);
                nombreConteneurSortie = conteneurAffectationRepository.countConteneursEnSotieByDeclarant(codeDeclarantPourRequetes);
            }
            
            // Assignation des valeurs avec gestion des nulls
            tableauDeBord.setNombreConteneur(nombreConteneur != null ? nombreConteneur : 0L);
            tableauDeBord.setNombreConteneurEnAttente(nombreConteneurEnAttente != null ? nombreConteneurEnAttente : 0L);
            tableauDeBord.setNombreConteneurSortie(nombreConteneurSortie != null ? nombreConteneurSortie : 0L);
            
            log.info("Statistiques calculées - Total: {}, En attente: {}, Sortis: {}", 
                    tableauDeBord.getNombreConteneur(),
                    tableauDeBord.getNombreConteneurEnAttente(), 
                    tableauDeBord.getNombreConteneurSortie());
            
            // === RÉCUPÉRATION DE LA LISTE DES CONTENEURS SORTIS ===
            // Limiter à 10 conteneurs les plus récents pour la performance
            Pageable pageable = PageRequest.of(0, 10, Sort.by("dateSortie").descending());
            Page<ConteneurAffectation> pageConteneurs;
            
            try {
                if (isGlobalView) {
                    log.info("Récupération des conteneurs sortis - Vue globale");
                    pageConteneurs = conteneurAffectationRepository.findAllSorties(pageable);
                } else {
                    log.info("Récupération des conteneurs sortis pour le déclarant: {}", codeDeclarantPourRequetes);
                    pageConteneurs = conteneurAffectationRepository.findSortiesByDeclarant(codeDeclarantPourRequetes, pageable);
                }
                
                // Conversion en DTOs
                List<ConteneurAffectationDto> listeConteneurSortie = new ArrayList<>();
                int conversionErrors = 0;
                
                for (ConteneurAffectation conteneur : pageConteneurs.getContent()) {
                    try {
                        ConteneurAffectationDto dto = Mapper.toConteneurAffectationDto(conteneur);
                        if (dto != null) {
                            listeConteneurSortie.add(dto);
                        }
                    } catch (Exception e) {
                        conversionErrors++;
                        log.warn("Erreur lors de la conversion du conteneur UUID: {} - {}", 
                                conteneur.getUuid(), e.getMessage());
                    }
                }
                
                if (conversionErrors > 0) {
                    log.warn("Nombre d'erreurs de conversion: {}", conversionErrors);
                }
                
                tableauDeBord.setListeDeConteneurSortie(listeConteneurSortie);
                
                log.info("Liste des conteneurs sortis récupérée: {} conteneurs", listeConteneurSortie.size());
                
            } catch (Exception e) {
                log.error("Erreur lors de la récupération des conteneurs sortis: {}", e.getMessage());
                // En cas d'erreur, retourner une liste vide plutôt que de faire échouer tout le tableau de bord
                tableauDeBord.setListeDeConteneurSortie(new ArrayList<>());
            }
            
            log.info("=== TABLEAU DE BORD SIMPLE GÉNÉRÉ AVEC SUCCÈS ===");
            log.info("Utilisateur: {} ({})", userInfo.getUsername(), userInfo.getRole());
            log.info("Conteneurs - Total: {}, En attente: {}, Sortis: {}, Liste: {}", 
                    tableauDeBord.getNombreConteneur(),
                    tableauDeBord.getNombreConteneurEnAttente(),
                    tableauDeBord.getNombreConteneurSortie(),
                    tableauDeBord.getListeDeConteneurSortie().size());
            
            return tableauDeBord;
            
        } catch (Exception e) {
            log.error("Erreur critique lors de la génération du tableau de bord simple", e);
            throw new RuntimeException("Erreur lors de la génération du tableau de bord: " + e.getMessage(), e);
        }
    }
}