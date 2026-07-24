package schedule_parc.serviceImpl;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.time.Duration;
import java.util.Map;
import java.util.Arrays;
import java.util.HashMap;
import java.util.stream.Collectors;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.Objects;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.LinkedHashMap;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import schedule_parc.domain.Declaration;
import schedule_parc.domain.Utilisateur;
import schedule_parc.domain.ConteneurAffectation;
import schedule_parc.domain.DetailAffectationConteneur;
import schedule_parc.dto.DeclarationApiResponseDto;
import schedule_parc.dto.DeclarationDataDto;
import schedule_parc.dto.BonSortieSydoniaInfoDto;
import schedule_parc.dto.BonSimpleDto;
import schedule_parc.dto.PageDto;
import schedule_parc.dto.UserInfoDto;
import schedule_parc.enume.EnumRole;
import schedule_parc.repository.DeclarationRepository;
import schedule_parc.service.UtilisateurService;
import schedule_parc.service.DeclarationApiService;
import schedule_parc.dto.ListeDeclarationsSimpleDto;
import schedule_parc.dto.DetailBonSortieSidonyaDto;
import schedule_parc.dto.DeclarationSimpleDto;
import schedule_parc.dto.ConteneurSimpleDto;
import schedule_parc.apiConsumer.ApiConsumerSydonia;
import schedule_parc.dto.sydonia.BonDeSortieDto;
import schedule_parc.dto.sydonia.DetailBonDeSortieDto;
import schedule_parc.repository.ConteneurAffectationRepository;
import schedule_parc.dto.PageDataDto;
import java.util.ArrayList;
import java.util.Optional;
@Service
public class DeclarationApiServiceImpl implements DeclarationApiService {
	
	private static final Logger log = LoggerFactory.getLogger(DeclarationApiServiceImpl.class);
	
	@Autowired
    private ApiConsumerSydonia apiConsumerSydonia;
	@Autowired
	 private ConteneurAffectationRepository conteneurAffectationRepository;
    @Autowired
    private DeclarationRepository declarationRepository;
    
    @Autowired
    private UtilisateurServiceImpl utilisateurService;
    private int compteurTimeoutGlobal = 0;
    @Override
    public DeclarationApiResponseDto getDeclarationsForExternalConsumption(
            String codeDeclarant,
            int page,
            int size) {
        
        log.info("=== API DÉCLARATIONS - DÉBUT ===");
        log.info("Paramètres: codeDeclarant={}, page={}, size={}", codeDeclarant, page, size);
        
        try {
            //RÉCUPÉRATION DE L'UTILISATEUR COURANT
            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            UserInfoDto userInfo = createUserInfo(utilisateurCourant);
            log.info("Utilisateur courant: {} ({})", userInfo.getUsername(), userInfo.getRole());
            
            // DÉTERMINATION DU CODE DÉCLARANT À UTILISER
            String codeDeclarantFinal = determineCodeDeclarant(utilisateurCourant, codeDeclarant);
            log.info("Code déclarant final: {}", codeDeclarantFinal);
            
            //RÉCUPÉRATION DE LA LISTE PAGINÉE
            Pageable pageable = PageRequest.of(page, size, Sort.by("annee").descending());
            
            Page<Declaration> pageDeclarations;
            
            if (codeDeclarantFinal == null) {
                // Vue globale - toutes les déclarations
                log.info("Récupération de toutes les déclarations");
                pageDeclarations = declarationRepository.findAll(pageable);
            } else {
                // Vue par déclarant
                log.info("Récupération des déclarations pour le déclarant: {}", codeDeclarantFinal);
                pageDeclarations = declarationRepository.findByDeclarantCodeDeclarant(codeDeclarantFinal, pageable);
            }
            
            //CONVERSION VERS LE FORMAT EXTERNE
            List<DeclarationDataDto> declarationData = pageDeclarations.getContent().stream()
                .map(this::convertToDeclarationDataDto)
                .collect(Collectors.toList());
            
            //CRÉATION DU PageDto
            PageDto pageDto = new PageDto();
            pageDto.setSize(pageDeclarations.getSize());
            pageDto.setTotalElements(pageDeclarations.getTotalElements());
            pageDto.setTotalPages(pageDeclarations.getTotalPages());
            pageDto.setPageNumber(pageDeclarations.getNumber());
            
            // CONSTRUCTION DE LA RÉPONSE FINALE
            DeclarationApiResponseDto response = new DeclarationApiResponseDto(userInfo, declarationData);
            
            log.info("=== API DÉCLARATIONS - FIN SUCCÈS ===");
            log.info("Nombre de déclarations récupérées: {}", declarationData.size());
            
            return response;
            
        } catch (Exception e) {
            log.error("Erreur dans l'API déclarations: {}", e.getMessage());
            e.printStackTrace();
            
            // Retourner une réponse d'erreur minimale
            return createErrorResponse();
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
            userInfo.setRole("USER"); 
        }
        
        log.debug("Infos utilisateur créées: {}/{}", userInfo.getUsername(), userInfo.getRole());
        return userInfo;
    }
    
    private String determineCodeDeclarant(Utilisateur utilisateur, String codeDeclarantParam) {
        EnumRole roleUtilisateur = utilisateur.getRoles().get(0);
        
        log.debug("Détermination du code déclarant - Rôle: {}", roleUtilisateur);
        
        switch (roleUtilisateur) {
            case DG:
            case DGA:
            case CHEF_BUREAU_PARC:
            case DIS:
                // Le DG peut filtrer par le code déclarant fourni en paramètre
                if (codeDeclarantParam != null && !codeDeclarantParam.trim().isEmpty()) {
                    log.debug("DG avec filtre: {}", codeDeclarantParam);
                    return codeDeclarantParam.trim();
                } else {
                    log.debug("DG sans filtre - vue globale");
                    return null; 
                }
                
            case LIVREUR:
                // Le déclarant ne voit que ses propres déclarations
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
                // Autres rôles - vue globale par défaut
                log.debug("Autre rôle - vue globale");
                return codeDeclarantParam != null && !codeDeclarantParam.trim().isEmpty() ? 
                       codeDeclarantParam.trim() : null;
        }
    }
    
    private DeclarationDataDto convertToDeclarationDataDto(Declaration declaration) {
        DeclarationDataDto dto = new DeclarationDataDto();
        
        // Récupération des données de base
        dto.setUuid(declaration.getUuid() != null ? declaration.getUuid() : "");
        dto.setRefDeclarant(declaration.getRefDeclarant() != null ? declaration.getRefDeclarant() : "");
        dto.setQuitance(declaration.getQuitance() != null ? declaration.getQuitance() : "");
        dto.setNumeroBonSortie(declaration.getBonSortieSydonia().getRefbonsortie());
        
        // Conversion de la date de quittance en String
        if (declaration.getAnnee() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            dto.setDateQuitance(sdf.format(declaration.getAnnee()));
        } else {
            dto.setDateQuitance("");
        }
        
        // Code déclarant
        if (declaration.getDeclarant() != null) {
            dto.setCodeDeclarant(declaration.getDeclarant().getCodeDeclarant() != null ? 
                               declaration.getDeclarant().getCodeDeclarant() : "");
        } else {
            dto.setCodeDeclarant("");
        }
        
     // Montant avec valeur par défaut
        dto.setMontant(declaration.getMontant() != 0.0 ? declaration.getMontant() : 0.0);
        
        // Numéro de bon de sortie
        dto.setNumeroBonSortie("");
        
        return dto;
    }
    
    private DeclarationApiResponseDto createErrorResponse() {
        log.info("Création d'une réponse d'erreur pour les déclarations");
        
        UserInfoDto emptyUser = new UserInfoDto("", "", "", "", "");
        PageDto emptyPage = new PageDto();
        emptyPage.setSize(10);
        emptyPage.setTotalElements(0L);
        emptyPage.setTotalPages(0);
        emptyPage.setPageNumber(0);
        List<DeclarationDataDto> emptyData = new ArrayList<>();
        
        return new DeclarationApiResponseDto(emptyUser, emptyData);
    }
    //liste des declarations
    @Override
    public PageDataDto<DeclarationSimpleDto> getListeDeclarationsSimplePaginee(int page, int size) {
        try {
            log.info("=== GÉNÉRATION LISTE - VERSION DEBUG ===");
            
            // Validation
            if (page < 0) page = 0;
            if (size <= 0 || size > 50) size = 20;
            
            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);
            
            // USER INFO UNE SEULE FOIS
            UserInfoDto userInfo = new UserInfoDto();
            userInfo.setUsername(utilisateurCourant.getUsername());
            userInfo.setEmail(utilisateurCourant.getEmail());
            userInfo.setNom(utilisateurCourant.getNom());
            userInfo.setPrenom(utilisateurCourant.getPrenom());
            userInfo.setRole(roleUtilisateur.toString());
            
            // Récupération déclarations SANS DISTINCT pour debug
            Pageable pageable = PageRequest.of(page, size, Sort.by("dateQuittance").descending());
            Page<Declaration> pageDeclarations;
            
            switch (roleUtilisateur) {
                case DG:
                case DGA:
                case CHEF_BUREAU_PARC:
                case DIS:
                case DOUANE:
                    pageDeclarations = declarationRepository.findAll(pageable);
                    break;
                case LIVREUR:
                    String declarantUuid = utilisateurCourant.getDeclarant().getUuid();
                    pageDeclarations = declarationRepository.findByDeclarantUuidPaginated(declarantUuid, pageable);
                    break;
                default:
                    throw new RuntimeException("Rôle non supporté: " + roleUtilisateur);
            }
            
            log.info("Déclarations récupérées: {}", pageDeclarations.getNumberOfElements());
            
            // ===== TRAITEMENT SÉQUENTIEL AVEC DEBUG =====
            Map<String, DeclarationSimpleDto> declarationsMap = new LinkedHashMap<>();
            Map<String, List<BonDeSortieDto>> cacheBonus = new HashMap<>();
            
            int compteurReussite = 0;
            int compteurEchec = 0;
            int compteurTimeout = 0;
            
            for (Declaration declaration : pageDeclarations.getContent()) {
                String refDeclaration = declaration.getRefDeclarant();
                
                // DÉDUPLICATION
                if (declarationsMap.containsKey(refDeclaration)) {
                    log.debug("Déclaration {} déjà traitée, ignorée", refDeclaration);
                    continue;
                }
                
                try {
                    log.info("Traitement déclaration: {}", refDeclaration);
                    
                    // NOUVEAU OBJET À CHAQUE FOIS
                    DeclarationSimpleDto declarationDto = new DeclarationSimpleDto();
                    declarationDto.setUser(userInfo);
                    declarationDto.setRefDeclaration(refDeclaration);
                    declarationDto.setMontantDeclaration(declaration.getMontant());
                    declarationDto.setQuittance(declaration.getQuitance());
                    declarationDto.setDateQuittance(declaration.getDateQuittance());
                    
                    List<BonSimpleDto> bonsDeclaration = new ArrayList<>();
                    
                    try {
                        
                        log.info("Appel API getBonDeSortie pour: {}", refDeclaration);
                        
                        List<BonDeSortieDto> bonsSortieApi = apiConsumerSydonia.getBonDeSortie(refDeclaration)
                            .timeout(Duration.ofSeconds(8))
                            .collectList()
                            .block();
                        
                        log.info("Réponse API pour {}: {} bons", refDeclaration, 
                                (bonsSortieApi != null ? bonsSortieApi.size() : "null"));
                        
                        if (bonsSortieApi != null && !bonsSortieApi.isEmpty()) {
                            for (BonDeSortieDto bonApi : bonsSortieApi) {
                                log.info("Traitement bon: {}", bonApi.getNumeroBonSortie());
                                
                                BonSimpleDto bonDto = new BonSimpleDto();
                                bonDto.setNumeroBon(bonApi.getNumeroBonSortie());
                                
                                // RÉCUPÉRATION CONTENEURS AVEC DEBUG
                                List<ConteneurSimpleDto> conteneurs = recupererConteneursAvecDebug(
                                    refDeclaration, bonApi);
                                
                                bonDto.setConteneurs(conteneurs);
                                bonsDeclaration.add(bonDto);
                                
                                log.info("Bon {}: {} conteneurs ajoutés", 
                                        bonApi.getNumeroBonSortie(), conteneurs.size());
                                
                               // Thread.sleep(100); // Délai entre appels
                            }
                            
                            compteurReussite++;
                            log.info("Déclaration {} traitée avec succès", refDeclaration);
                            
                        } else {
                            BonSimpleDto bonVide = new BonSimpleDto("AUCUN_BON");
                            bonsDeclaration.add(bonVide);
                            log.warn("Aucun bon trouvé pour: {}", refDeclaration);
                        }
                        
                    } catch (Exception e) {
                        compteurEchec++;
                        log.error("Erreur API pour {}: {}", refDeclaration, e.getMessage(), e);
                        
                        BonSimpleDto bonErreur = new BonSimpleDto("ERREUR_API");
                        bonsDeclaration.add(bonErreur);
                    }
                    
                    declarationDto.setBons(bonsDeclaration);
                    declarationsMap.put(refDeclaration, declarationDto);
                    
                    log.info("Déclaration {} ajoutée avec {} bons", refDeclaration, bonsDeclaration.size());
                    
                } catch (Exception e) {
                    log.error("Erreur globale pour {}: {}", refDeclaration, e.getMessage(), e);
                }
            }
            
            List<DeclarationSimpleDto> declarationsSimples = new ArrayList<>(declarationsMap.values());
            
            // ===== CRÉATION RÉPONSE =====
            PageDataDto<DeclarationSimpleDto> pageData = new PageDataDto<>();
            pageData.setData(declarationsSimples);
            
            PageDto pageDto = new PageDto();
            pageDto.setPageNumber(page);
            pageDto.setSize(size);
            pageDto.setTotalElements(pageDeclarations.getTotalElements());
            pageDto.setTotalPages(pageDeclarations.getTotalPages());
            pageData.setPage(pageDto);
            
            log.info("=== TERMINÉ DEBUG ===");
            log.info("DB: {} → Uniques: {}, Réussites: {}, Échecs: {}, Timeouts: {}", 
                    pageDeclarations.getNumberOfElements(), declarationsSimples.size(), 
                    compteurReussite, compteurEchec, compteurTimeout);
            
            return pageData;
            
        } catch (Exception e) {
            log.error("Erreur critique complète", e);
            throw new RuntimeException("Erreur génération liste: " + e.getMessage(), e);
        }
    }

    // ===== MÉTHODE DEBUG POUR CONTENEURS =====
    private List<ConteneurSimpleDto> recupererConteneursAvecDebug(String refDeclaration, BonDeSortieDto bonApi) {
        List<ConteneurSimpleDto> conteneurs = new ArrayList<>();
        String numeroBon = bonApi.getNumeroBonSortie();
        
        try {
            log.info("Appel API getDetailBonDeSortie pour bon: {}", numeroBon);
            
            List<DetailBonDeSortieDto> detailsApi = null;
            try {
                detailsApi = apiConsumerSydonia.getDetailBonDeSortie(refDeclaration, numeroBon)
                    .timeout(Duration.ofSeconds(5))
                    .collectList()
                    .block();
            } catch (Exception e) {
                log.warn("Timeout API pour bon {}", numeroBon);
                detailsApi = Collections.emptyList();
            }
            log.info("Réponse détails pour bon {}: {} conteneurs", numeroBon, 
                    (detailsApi != null ? detailsApi.size() : "null"));
            
            if (detailsApi != null && !detailsApi.isEmpty()) {
                for (DetailBonDeSortieDto detailApi : detailsApi) {
                    ConteneurSimpleDto conteneur = new ConteneurSimpleDto();
                    conteneur.setNumeroConteneur(detailApi.getNumeroConteneur());
                    
                    String typeConteneur = detailApi.getTypeColis();
                    if (typeConteneur == null || typeConteneur.trim().isEmpty()) {
                        typeConteneur = "CONTAINER";
                    }
                    conteneur.setTypeConteneur(typeConteneur);
                    
                    // RÉCUPÉRER LE VRAI STATUS DEPUIS LA DB
                    boolean vraiStatus = recupererStatusConteneurDepuisDB(
                        detailApi.getNumeroConteneur(), numeroBon);
                    
                    conteneur.setStatusConteneur(vraiStatus ? "true" : "false");
                    conteneurs.add(conteneur);
                    
                    log.debug("Conteneur ajouté: {} - Type: {} - Status: {}", 
                             detailApi.getNumeroConteneur(), typeConteneur, vraiStatus);
                }
                
                log.info("Bon {}: {} conteneurs traités avec succès", numeroBon, detailsApi.size());
                return conteneurs;
            }
            
        } catch (Exception e) {
            log.error("Erreur détails conteneurs pour bon {}: {}", numeroBon, e.getMessage(), e);
        }
        
        // En cas d'erreur ou pas de conteneurs
        ConteneurSimpleDto conteneurErreur = new ConteneurSimpleDto();
        conteneurErreur.setNumeroConteneur("TIMEOUT_" + numeroBon);
        conteneurErreur.setTypeConteneur("ERREUR");
        conteneurErreur.setStatusConteneur("ERREUR");
        conteneurs.add(conteneurErreur);
        
        log.warn(" Conteneur d'erreur ajouté pour bon: {}", numeroBon);
        return conteneurs;
    }

    //NOUVELLE MÉTHODE POUR RÉCUPÉRER LE VRAI STATUS
    private boolean recupererStatusConteneurDepuisDB(String numeroConteneur, String numeroBon) {
        try {
            
            Optional<ConteneurAffectation> conteneurOpt = conteneurAffectationRepository
                .findByNumeroConteneurAndReference(numeroConteneur, numeroBon);
            
            if (conteneurOpt.isPresent()) {
                
                boolean status = conteneurOpt.get().isStatus();
                log.debug("Status DB pour conteneur {}: {}", numeroConteneur, status);
                return status;
            }
            
            log.warn("Conteneur {} non trouvé en DB, status par défaut: false", numeroConteneur);
            return false;
            
        } catch (Exception e) {
            log.error(" Erreur récupération status pour conteneur {}: {}", numeroConteneur, e.getMessage());
            return false;
        }
    }
}