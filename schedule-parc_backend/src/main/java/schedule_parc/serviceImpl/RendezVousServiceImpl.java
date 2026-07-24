package schedule_parc.serviceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Date;
import java.util.stream.Collectors;
import java.util.Optional;
import schedule_parc.dto.RendezVousDto;
import schedule_parc.dto.PageDataDto;
import schedule_parc.dto.PageDto;
import schedule_parc.domain.*;
import schedule_parc.dto.ConteneurAffectationDto;
import schedule_parc.dto.PageDataDto;
import schedule_parc.dto.ListesrendezvousResponseDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import schedule_parc.domain.ConteneurAffectation;
import schedule_parc.domain.Utilisateur;
import org.springframework.stereotype.Service;
import schedule_parc.dto.UserInfoDto;
import schedule_parc.enume.EnumRole;
import schedule_parc.service.*;
import java.util.Map;
import java.util.stream.Collectors;
import schedule_parc.dto.ListesApurementDto;
import schedule_parc.dto.ConteneurInfoDto;
import schedule_parc.mapper.Mapper;
import schedule_parc.repository.ConteneurAffectationRepository;
import schedule_parc.dto.DetailAffectationConteneurDto;
import schedule_parc.dto.ListesApurementResponseDto;



@Service
public class RendezVousServiceImpl implements RendezVousService{
	private static final Logger log = LoggerFactory.getLogger(RendezVousServiceImpl.class);
	
	@Autowired
    private UtilisateurServiceImpl utilisateurService;
	@Autowired
	private ConteneurAffectationRepository conteneurAffectationRepository;

 @Override
    public ListesrendezvousResponseDto getListeRendezVousPaginee(int page, int size, Date dateDebut, Date dateFin) {
        try {
            log.info("=== GÉNÉRATION LISTE RENDEZ-VOUS ===");
            
            // Validation
            if (page < 0) page = 0;
            if (size <= 0 || size > 50) size = 20;
            
            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);
            
            // ✅ USER INFO UNE SEULE FOIS
            UserInfoDto userInfo = new UserInfoDto();
            userInfo.setUsername(utilisateurCourant.getUsername());
            userInfo.setEmail(utilisateurCourant.getEmail());
            userInfo.setNom(utilisateurCourant.getNom());
            userInfo.setPrenom(utilisateurCourant.getPrenom());
            userInfo.setRole(roleUtilisateur.toString());
            
            // Pagination
            Pageable pageable = PageRequest.of(page, size, Sort.by("dateSortie").descending());
            Page<ConteneurAffectation> pageConteneurs;
            
            // ✅ RÉCUPÉRATION SELON LE RÔLE
            switch (roleUtilisateur) {
                case DG:
                case DOUANE:
                    log.info("DG/DOUANE - Vue globale des rendez-vous");
                    pageConteneurs = conteneurAffectationRepository.findSortiesWithFilters(
                        dateDebut, dateFin, pageable);
                    break;
                    
                case LIVREUR:
                    // 🔧 UTILISER L'UUID DU DÉCLARANT DIRECTEMENT
                    String codeDeclarant = utilisateurCourant.getDeclarant().getCodeDeclarant();
                 //   log.info("LIVREUR - Vue filtrée pour UUID: {}", declarantUuid);
                    
                    // 🔍 DEBUG : Vérifier les valeurs
                    //log.debug("Utilisateur UUID: {}", utilisateurCourant.getUuid());
                    //log.debug("Déclarant UUID: {}", declarantUuid);
                    log.debug("Code déclarant: {}", utilisateurCourant.getDeclarant().getCodeDeclarant());
                    
                    pageConteneurs = conteneurAffectationRepository.findSortiesByDeclarant(
                        codeDeclarant, pageable);
                    break;
                    
                default:
                    throw new RuntimeException("Rôle non supporté: " + roleUtilisateur);
            }
            
            log.info("Rendez-vous récupérés: {} sur {} total", 
                    pageConteneurs.getNumberOfElements(), pageConteneurs.getTotalElements());
            
            // 🔍 DEBUG : Si aucun résultat, afficher plus d'infos
            if (pageConteneurs.getTotalElements() == 0) {
                log.warn("❌ Aucun conteneur trouvé pour l'utilisateur: {}", utilisateurCourant.getEmail());
                log.warn("Code déclarant utilisé: {}", 
                    roleUtilisateur == EnumRole.LIVREUR ? 
                    utilisateurCourant.getDeclarant().getCodeDeclarant() : "N/A");
            }
            
            // 🔍 DEBUG DÉTAILLÉ DES DONNÉES RÉCUPÉRÉES
            log.info("=== DEBUG DONNÉES RÉCUPÉRÉES ===");
            log.info("Nombre total d'éléments: {}", pageConteneurs.getTotalElements());
            log.info("Nombre d'éléments dans cette page: {}", pageConteneurs.getNumberOfElements());

            int index = 0;
            for (ConteneurAffectation conteneur : pageConteneurs.getContent()) {
                log.info("--- Conteneur {} ---", ++index);
                log.info("UUID: {}", conteneur.getUuid());
                log.info("Numero: {}", conteneur.getNumero());
                log.info("Chauffeur: {}", conteneur.getNomcompletDriver());
                log.info("Immatriculation: {}", conteneur.getImmarticulation());
                log.info("Destination: {}", conteneur.getDestination());
                log.info("Date sortie: {}", conteneur.getDateSortie());
                log.info("------------------------");
            }

            // ✅ CONVERSION VERS DTO AVEC VERIFICATION
            List<RendezVousDto> rendezVousList = new ArrayList<>();
            
            for (ConteneurAffectation conteneur : pageConteneurs.getContent()) {
                RendezVousDto rdvDto = new RendezVousDto();
                
                // User info (même pour tous)
                //rdvDto.setUser(userInfo);
                
                // ✅ VÉRIFICATION : Chaque conteneur doit avoir des données uniques
                String numero = conteneur.getNumero();
                String chauffeur = conteneur.getNomcompletDriver();
                String immatriculation = conteneur.getImmarticulation();
                String destination = conteneur.getDestination();
                
                // 🔍 LOG pour vérifier que les données sont différentes
                log.info("Traitement conteneur: Numero={}, Chauffeur={}, Immat={}, Dest={}", 
                         numero, chauffeur, immatriculation, destination);
                
                rdvDto.setNumeroRdz(numero);
                rdvDto.setRefDeclaration(
                    conteneur.getDeclaration() != null ? 
                    conteneur.getDeclaration().getRefDeclarant() : "N/A"
                );
                rdvDto.setChauffeur(chauffeur);
                rdvDto.setImmatriculation(immatriculation);
                rdvDto.setDestination(destination);
                rdvDto.setDateSortie(conteneur.getDateSortie());
                
                rendezVousList.add(rdvDto);
             
                log.debug("✅ RDV ajouté: {} - {} - {}", 
                         rdvDto.getNumeroRdz(), rdvDto.getChauffeur(), rdvDto.getDestination());
            }
            ListesrendezvousResponseDto response = new ListesrendezvousResponseDto();
            response.setUser(userInfo);           // ← User une seule fois
            response.setGroupes(rendezVousList);
            // ✅ CRÉATION RÉPONSE PAGINÉE
             PageDto pageDto = new PageDto();
        pageDto.setPageNumber(page);
        pageDto.setSize(size);
        pageDto.setTotalElements(pageConteneurs.getTotalElements());
        pageDto.setTotalPages(pageConteneurs.getTotalPages());
        response.setPage(pageDto);
            
            log.info("=== LISTE RENDEZ-VOUS GÉNÉRÉE - {} éléments ===", rendezVousList.size());
            
            return response;
            
        } catch (Exception e) {
            log.error("❌ Erreur génération liste rendez-vous", e);
            throw new RuntimeException("Erreur génération liste rendez-vous: " + e.getMessage(), e);
        }
    }
	
	 @Override
    public ListesrendezvousResponseDto getListeglobalaRendezVousPaginee(int page, int size, String codeDeclarant){
        try {
            log.info("=== GÉNÉRATION LISTE RENDEZ-VOUS ===");
            
            // Validation
            if (page < 0) page = 0;
            if (size <= 0 || size > 50) size = 20;
            
            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);
            
            // ✅ USER INFO UNE SEULE FOIS
            UserInfoDto userInfo = new UserInfoDto();
            userInfo.setUsername(utilisateurCourant.getUsername());
            userInfo.setEmail(utilisateurCourant.getEmail());
            userInfo.setNom(utilisateurCourant.getNom());
            userInfo.setPrenom(utilisateurCourant.getPrenom());
            userInfo.setRole(roleUtilisateur.toString());
            
            // Pagination
            Pageable pageable = PageRequest.of(page, size, Sort.by("dateSortie").descending());
            Page<ConteneurAffectation> pageConteneurs;
            
            // ✅ RÉCUPÉRATION SELON LE RÔLE
            switch (roleUtilisateur) {
                case DG:
                case DOUANE:
                    log.info("DG/DOUANE - Vue globale des rendez-vous");
                    pageConteneurs = conteneurAffectationRepository.findrendezWithFilters(codeDeclarant, pageable);
                    break;
                    
                case LIVREUR:
                    // 🔧 UTILISER L'UUID DU DÉCLARANT DIRECTEMENT
                    //String codeDeclarant = utilisateurCourant.getDeclarant().getCodeDeclarant();
                 //   log.info("LIVREUR - Vue filtrée pour UUID: {}", declarantUuid);
                    
                    // 🔍 DEBUG : Vérifier les valeurs
                    //log.debug("Utilisateur UUID: {}", utilisateurCourant.getUuid());
                    //log.debug("Déclarant UUID: {}", declarantUuid);
                    log.debug("Code déclarant: {}", utilisateurCourant.getDeclarant().getCodeDeclarant());
                    
                    pageConteneurs = conteneurAffectationRepository.findrendezvousByDeclarant(
                        codeDeclarant, pageable);
                    break;
                    
                default:
                    throw new RuntimeException("Rôle non supporté: " + roleUtilisateur);
            }
            
            log.info("Rendez-vous récupérés: {} sur {} total", 
                    pageConteneurs.getNumberOfElements(), pageConteneurs.getTotalElements());
            
            // 🔍 DEBUG : Si aucun résultat, afficher plus d'infos
            if (pageConteneurs.getTotalElements() == 0) {
                log.warn("❌ Aucun conteneur trouvé pour l'utilisateur: {}", utilisateurCourant.getEmail());
                log.warn("Code déclarant utilisé: {}", 
                    roleUtilisateur == EnumRole.LIVREUR ? 
                    utilisateurCourant.getDeclarant().getCodeDeclarant() : "N/A");
            }
            
            // 🔍 DEBUG DÉTAILLÉ DES DONNÉES RÉCUPÉRÉES
            log.info("=== DEBUG DONNÉES RÉCUPÉRÉES ===");
            log.info("Nombre total d'éléments: {}", pageConteneurs.getTotalElements());
            log.info("Nombre d'éléments dans cette page: {}", pageConteneurs.getNumberOfElements());

            int index = 0;
            for (ConteneurAffectation conteneur : pageConteneurs.getContent()) {
                log.info("--- Conteneur {} ---", ++index);
                log.info("UUID: {}", conteneur.getUuid());
                log.info("Numero: {}", conteneur.getNumero());
                log.info("Chauffeur: {}", conteneur.getNomcompletDriver());
                log.info("Immatriculation: {}", conteneur.getImmarticulation());
                log.info("Destination: {}", conteneur.getDestination());
                log.info("Date sortie: {}", conteneur.getDateSortie());
                log.info("------------------------");
            }

            // ✅ CONVERSION VERS DTO AVEC VERIFICATION
            List<RendezVousDto> rendezVousList = new ArrayList<>();
            
            for (ConteneurAffectation conteneur : pageConteneurs.getContent()) {
                RendezVousDto rdvDto = new RendezVousDto();
                
                // User info (même pour tous)
                //rdvDto.setUser(userInfo);
                
                // ✅ VÉRIFICATION : Chaque conteneur doit avoir des données uniques
                String numero = conteneur.getNumero();
                String chauffeur = conteneur.getNomcompletDriver();
                String immatriculation = conteneur.getImmarticulation();
                String destination = conteneur.getDestination();
                
                // 🔍 LOG pour vérifier que les données sont différentes
                log.info("Traitement conteneur: Numero={}, Chauffeur={}, Immat={}, Dest={}", 
                         numero, chauffeur, immatriculation, destination);
                
                rdvDto.setNumeroRdz(numero);
                rdvDto.setRefDeclaration(
                    conteneur.getDeclaration() != null ? 
                    conteneur.getDeclaration().getRefDeclarant() : "N/A"
                );
                rdvDto.setChauffeur(chauffeur);
                rdvDto.setImmatriculation(immatriculation);
                rdvDto.setDestination(destination);
                rdvDto.setDateSortie(conteneur.getDateSortie());
                
                rendezVousList.add(rdvDto);
                
                log.debug("✅ RDV ajouté: {} - {} - {}", 
                         rdvDto.getNumeroRdz(), rdvDto.getChauffeur(), rdvDto.getDestination());
            }
            ListesrendezvousResponseDto response = new ListesrendezvousResponseDto();
        response.setUser(userInfo);
        response.setGroupes(rendezVousList);
		
        
        // ✅ AJOUT DES INFORMATIONS DE PAGINATION
        PageDto pageDto = new PageDto();
        pageDto.setPageNumber(page);
        pageDto.setSize(size);
        pageDto.setTotalElements(pageConteneurs.getTotalElements());
        pageDto.setTotalPages(pageConteneurs.getTotalPages());
        response.setPage(pageDto);
        
        log.info("=== LISTE RENDEZ-VOUS GÉNÉRÉE - {} éléments ===", rendezVousList.size());
        
        return response; // ← Retourner response au lieu de pageData
        
    } catch (Exception e) {
        log.error("❌ Erreur génération liste rendez-vous", e);
        throw new RuntimeException("Erreur génération liste rendez-vous: " + e.getMessage(), e);
    }
    }
	
	@Override
	public ListesrendezvousResponseDto getListeRendezVousPaginee(int page, int size) {
        return getListeRendezVousPaginee(page, size, null, null);
    }
	
@Override
public ListesApurementResponseDto listeApurement(int page, int size) {
    try {
        log.info("=== GÉNÉRATION LISTES APUREMENT OPTIMISÉES AVEC PAGINATION ===");
        
        // Validation des paramètres de pagination
        if (page < 0) page = 0;
        if (size <= 0 || size > 50) size = 20;
        
        Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
        EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);
        
        log.info("Utilisateur connecté: {}, Rôle: {}, Page: {}, Size: {}", 
                utilisateurCourant.getEmail(), roleUtilisateur, page, size);
        
        // ✅ USER INFO UNE SEULE FOIS AU NIVEAU RACINE
        UserInfoDto userInfo = new UserInfoDto();
        userInfo.setUsername(utilisateurCourant.getUsername());
        userInfo.setEmail(utilisateurCourant.getEmail());
        userInfo.setNom(utilisateurCourant.getNom());
        userInfo.setPrenom(utilisateurCourant.getPrenom());
        userInfo.setRole(roleUtilisateur.toString());
        
        // ✅ PAGINATION
        Pageable pageable = PageRequest.of(page, size, Sort.by("dateSortie").descending());
        
        // ✅ RÉCUPÉRATION DES CONTENEURS AVEC MAPPER ET PAGINATION
        Page<ConteneurAffectation> pageConteneurs;
        List<ConteneurAffectationDto> conteneurAffectationDtos = new ArrayList<>();
        
        switch (roleUtilisateur) {
            case LIVREUR:
                log.info("LIVREUR - Vue filtrée paginée pour: {}", utilisateurCourant.getCodeDeclarant());
                pageConteneurs = conteneurAffectationRepository.findrendezvousByDeclarant(
                    utilisateurCourant.getCodeDeclarant(), pageable);
                
                pageConteneurs.getContent().forEach(c -> {
                    conteneurAffectationDtos.add(Mapper.toConteneurAffectationDto(c));
                });
                break;
                
            case DOUANE:
            case DG:
                log.info("DOUANE/DG - Vue globale paginée");
                pageConteneurs = conteneurAffectationRepository.findByStatusPaginated(true, pageable);
                
                pageConteneurs.getContent().forEach(c -> {
                    conteneurAffectationDtos.add(Mapper.toConteneurAffectationDto(c));
                });
                break;
                
            default:
                throw new RuntimeException("Rôle non supporté: " + roleUtilisateur);
        }
        
        log.info("Conteneurs récupérés: {} sur {} total", 
                pageConteneurs.getNumberOfElements(), pageConteneurs.getTotalElements());
        
        // ✅ REGROUPEMENT PAR RENDEZ-VOUS + DÉCLARATION
        Map<String, List<ConteneurAffectationDto>> groupedByRendezVous = conteneurAffectationDtos
            .stream()
            .collect(Collectors.groupingBy(conteneur -> {
                String refRendezVous = conteneur.getNumero() != null ? conteneur.getNumero() : "NO_RDV";
                String refDeclaration = conteneur.getReferenceDeclaration() != null ? 
                                       conteneur.getReferenceDeclaration() : "NO_DECL";
                return refRendezVous + "_" + refDeclaration;
            }));
        
        log.info("Groupes créés: {} rendez-vous différents", groupedByRendezVous.size());
        
        // ✅ CRÉATION DES GROUPES D'APUREMENT (SANS USER RÉPÉTÉ)
        List<ListesApurementDto> groupesApurement = new ArrayList<>();
        
        for (Map.Entry<String, List<ConteneurAffectationDto>> entry : groupedByRendezVous.entrySet()) {
            List<ConteneurAffectationDto> conteneurs = entry.getValue();
            
            if (!conteneurs.isEmpty()) {
                ConteneurAffectationDto premierConteneur = conteneurs.get(0);
                
                // ✅ CRÉATION D'UN GROUPE (SANS USER)
                ListesApurementDto groupeDto = new ListesApurementDto();
                groupeDto.setRefRendezVous(premierConteneur.getNumero());
                groupeDto.setRefDeclaration(premierConteneur.getReferenceDeclaration());
                groupeDto.setChauffeur(premierConteneur.getNomcompletDriver());
                groupeDto.setImmatriculation(premierConteneur.getImmarticulation());
                groupeDto.setDestination(premierConteneur.getDestination());
                
                // ✅ RÉCUPÉRATION DES VRAIS NUMÉROS DE CONTENEURS
                List<ConteneurInfoDto> listesConteneurs = new ArrayList<>();
                
                for (ConteneurAffectationDto conteneur : conteneurs) {
                    if (conteneur.getDetailAffectationConteneurDtos() != null && 
                        !conteneur.getDetailAffectationConteneurDtos().isEmpty()) {
                        
                        for (DetailAffectationConteneurDto detail : conteneur.getDetailAffectationConteneurDtos()) {
                            ConteneurInfoDto conteneurInfo = new ConteneurInfoDto();
                            conteneurInfo.setNumeroConteneur(detail.getNumeroConteneur());
                            
                            // ✅ TYPE SIMPLE : Utiliser directement le type du détail ou valeur par défaut
                            String type = (detail.getTypeConteneur() != null && !detail.getTypeConteneur().isEmpty()) 
                                        ? detail.getTypeConteneur() 
                                        : "";
                            conteneurInfo.setType(type);
                            
                            listesConteneurs.add(conteneurInfo);
                            
                            log.debug("Conteneur ajouté: {}, Type: {}", 
                                     detail.getNumeroConteneur(), type);
                        }
                    } else {
                        // Fallback si pas de détails
                        ConteneurInfoDto conteneurInfo = new ConteneurInfoDto();
                        conteneurInfo.setNumeroConteneur(conteneur.getNumero());
                        conteneurInfo.setType(conteneur.getTypeConteneur());
                        listesConteneurs.add(conteneurInfo);
                    }
                }
                
                // ✅ SUPPRIMER LES DOUBLONS
                List<ConteneurInfoDto> listesConteneursSansDoublons = listesConteneurs.stream()
                    .distinct()
                    .collect(Collectors.toList());
                
                groupeDto.setListesConteneurs(listesConteneursSansDoublons);
                groupesApurement.add(groupeDto);
                
                log.debug("✅ Groupe créé: RDV={}, Conteneurs uniques={}", 
                         groupeDto.getRefRendezVous(), listesConteneursSansDoublons.size());
            }
        }
        
        // ✅ CRÉATION DE LA RÉPONSE OPTIMISÉE AVEC INFOS PAGINATION
        ListesApurementResponseDto response = new ListesApurementResponseDto();
        response.setUser(userInfo);           // ← User une seule fois
        response.setGroupes(groupesApurement); // ← Groupes sans user répété
        
        // ✅ AJOUT DES INFORMATIONS DE PAGINATION
        if (pageConteneurs != null) {
            PageDto pageInfo = new PageDto();
            pageInfo.setPageNumber(page);
            pageInfo.setSize(size);
            pageInfo.setTotalElements(pageConteneurs.getTotalElements());
            pageInfo.setTotalPages(pageConteneurs.getTotalPages());
            response.setPage(pageInfo); // Ajoutez cette propriété à ListesApurementResponseDto
        }
        
        log.info("=== LISTES APUREMENT OPTIMISÉES GÉNÉRÉES - {} groupes, Page {}/{} ===", 
                groupesApurement.size(), page + 1, pageConteneurs != null ? pageConteneurs.getTotalPages() : 1);
        
        return response;
        
    } catch (Exception e) {
        log.error("❌ Erreur génération listes apurement", e);
        throw new RuntimeException("Erreur génération listes apurement: " + e.getMessage(), e);
    }
}
}
