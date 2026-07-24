package schedule_parc.serviceImpl;

import org.slf4j.Logger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import schedule_parc.domain.*;
import schedule_parc.dto.ConteneurAffectationDto;
import schedule_parc.dto.DetailAffectationConteneurDto;
import schedule_parc.enume.EnumRole;
import schedule_parc.mapper.Mapper;
import java.text.SimpleDateFormat;
import schedule_parc.repository.*;
import schedule_parc.service.ConteneurAffectationService;
import schedule_parc.dto.PageDataDto;
import schedule_parc.dto.PageDto;


import schedule_parc.dto.TableauDeBordUniverselDto;
import schedule_parc.dto.StatistiquesJournalieresDto;
import schedule_parc.dto.StatistiquesHebdomadairesDto;
import schedule_parc.dto.StatistiquesMensuellesDto;
import java.util.Calendar;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;        
import java.util.HashMap; 
import java.util.LinkedHashMap;
import schedule_parc.dto.EvolutionJournaliereDto;
import schedule_parc.dto.StatistiquesDestinationDto;
import java.util.Calendar;

@Service
public class ConteneurAffectationServiceImpl implements ConteneurAffectationService {
    private static final Logger log = LoggerFactory.getLogger(ConteneurAffectationServiceImpl.class);
    @Autowired
    private ConteneurAffectationRepository conteneurAffectationRepository;
    @Autowired
    private BonSortieSydoniaRepository bonSortieSydoniaRepository;
    @Autowired
    private DeclarationRepository  declarationRepository;
    @Autowired
    private DetailsBonSortiSydoniaRepository detailsBonSortiSydoniaRepository;
    @Autowired
    private DetailAffectationConteneurRepository detailAffectationConteneurRepository;
    @Autowired
    private UtilisateurServiceImpl utilisateurService;

    @Override
    public ConteneurAffectationDto addConteneurAffectation(ConteneurAffectationDto conteneurAffectationDto) {
        Declaration declaration = declarationRepository.findById(conteneurAffectationDto.getDeclarationUuid()).orElseThrow();
        ConteneurAffectation tc = new ConteneurAffectation();
               tc.setCommune(conteneurAffectationDto.getCommune());
               tc.setDeclaration(declaration);
               tc.setDestination(conteneurAffectationDto.getDestination());
               tc.setImmarticulation(conteneurAffectationDto.getImmarticulation());
               tc.setNumero(conteneurAffectationDto.getNumero());
               tc.setNomcompletDriver(conteneurAffectationDto.getNomcompletDriver());
               tc.setPermitDriver(conteneurAffectationDto.getPermitDriver());
               tc.setPhoneDriver(conteneurAffectationDto.getPhoneDriver());
               tc.setReference(declaration.getBonSortieSydonia().getRefbonsortie());
               tc.setUtilisateur(utilisateurService.getCurentUtilisateur());
               ConteneurAffectation tc_save = conteneurAffectationRepository.save(tc);
               List<DetailAffectationConteneurDto> detailAffectationConteneurDtos = conteneurAffectationDto.getDetailAffectationConteneurDtos();
               detailAffectationConteneurDtos.forEach(d -> {
                   DetailAffectationConteneur tc_d = new DetailAffectationConteneur();
                   DetailSBonSortiSydonia detailSBonSortiSydonia = detailsBonSortiSydoniaRepository.findByNumConteneur(d.getNumeroConteneur()).orElseThrow();
                    tc_d.setDetailSBonSortiSydonia(detailSBonSortiSydonia);
                    tc_d.setNumeroConteneur(d.getNumeroConteneur());
                    tc_d.setTypeConteneur(d.getTypeConteneur());
                    tc_d.setStatus(false);
                    tc_d.setSeleted(d.isSelected());
                    tc_d.setConteneuraffictation(tc_save);

                   if(d.isSelected()){
                       detailAffectationConteneurRepository.save(tc_d);
                   }
               });
        return Mapper.toConteneurAffectationDto(tc_save);
    }

    @Override
    public ConteneurAffectationDto updateConteneurAffectation(ConteneurAffectationDto conteneurAffectationDto, String uuid) {
        ConteneurAffectation tc =  conteneurAffectationRepository.findById(uuid).orElseThrow();
        tc.setPhoneDriver(conteneurAffectationDto.getPhoneDriver());
        tc.setPermitDriver(conteneurAffectationDto.getPermitDriver());
        tc.setDestination(conteneurAffectationDto.getDestination());
        tc.setNomcompletDriver(conteneurAffectationDto.getNomcompletDriver());
        tc.setImmarticulation(conteneurAffectationDto.getImmarticulation());

        return Mapper.toConteneurAffectationDto(conteneurAffectationRepository.save(tc));
    }
 
    @Override
    public ConteneurAffectationDto modifierChauffeur(ConteneurAffectationDto conteneurDto) {
        try {
            log.info("=== MODIFICATION DES INFORMATIONS CHAUFFEUR ===");
            log.info("UUID du conteneur: {}", conteneurDto.getUuid());

            // Récupérer l'entité existante
            ConteneurAffectation conteneurExistant = conteneurAffectationRepository
                .findById(conteneurDto.getUuid())
                .orElseThrow(() -> new RuntimeException("Conteneur non trouvé avec l'UUID: " + conteneurDto.getUuid()));

            // ✅ VÉRIFICATION CRITIQUE DU STATUS
            if (Boolean.TRUE.equals(conteneurExistant.isStatus())) {
                    log.error("TENTATIVE DE MODIFICATION SUR CONTENEUR SORTI");
                   throw new RuntimeException("Modification impossible : ce conteneur est déjà sorti");
               }
            
            log.info("Conteneur modifiable (status: {})", conteneurExistant.isStatus());

            // Vérification des autorisations
            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);

            // Sécurité : vérifier que l'utilisateur peut modifier ce conteneur
            if (roleUtilisateur == EnumRole.LIVREUR) {
                String codeDeclarantUtilisateur = utilisateurCourant.getCodeDeclarant() != null
                    ? utilisateurCourant.getCodeDeclarant()
                    : utilisateurCourant.getDeclarant().getCodeDeclarant();

                String codeDeclarantConteneur = conteneurExistant.getDeclaration().getDeclarant().getCodeDeclarant();

                if (!codeDeclarantUtilisateur.equals(codeDeclarantConteneur)) {
                    throw new RuntimeException("Vous n'êtes pas autorisé à modifier ce conteneur");
                }
            }

            // ✅ MISE À JOUR AVEC VÉRIFICATIONS NULL ET AJOUT DE L'IMMATRICULATION
            if (conteneurDto.getNomcompletDriver() != null) {
                conteneurExistant.setNomcompletDriver(conteneurDto.getNomcompletDriver());
                log.info("Nom mis à jour: {}", conteneurDto.getNomcompletDriver());
            }
            
            if (conteneurDto.getPhoneDriver() != null) {
                conteneurExistant.setPhoneDriver(conteneurDto.getPhoneDriver());
                log.info("Téléphone mis à jour: {}", conteneurDto.getPhoneDriver());
            }
            
            if (conteneurDto.getPermitDriver() != null) {
                conteneurExistant.setPermitDriver(conteneurDto.getPermitDriver());
                log.info("Permis mis à jour: {}", conteneurDto.getPermitDriver());
            }
            
            // ✅ AJOUT IMPORTANT - Modification de l'immatriculation
            if (conteneurDto.getImmarticulation() != null) {
                String ancienneImmatriculation = conteneurExistant.getImmarticulation();
                conteneurExistant.setImmarticulation(conteneurDto.getImmarticulation());
                log.info("Immatriculation mise à jour: {} -> {}", 
                        ancienneImmatriculation, 
                        conteneurDto.getImmarticulation());
            }
            
            if (conteneurDto.getCommune() != null) {
                conteneurExistant.setCommune(conteneurDto.getCommune());
                log.info("Commune mise à jour: {}", conteneurDto.getCommune());
            }
            
            if (conteneurDto.getDestination() != null) {
                conteneurExistant.setDestination(conteneurDto.getDestination());
                log.info("Destination mise à jour: {}", conteneurDto.getDestination());
            }

            // Ajouter une trace de modification
            conteneurExistant.setLastUpdated(new Date());

            // Sauvegarder
            ConteneurAffectation conteneurModifie = conteneurAffectationRepository.save(conteneurExistant);

            return Mapper.toConteneurAffectationDto(conteneurModifie);

        } catch (Exception e) {
            log.error("Erreur lors de la modification des informations chauffeur", e);
            throw new RuntimeException("Erreur lors de la modification: " + e.getMessage(), e);
        }
    }
    @Override
    public ConteneurAffectationDto getConteneurByNumero(String numero) {
        try {
            log.info("=== RÉCUPÉRATION CONTENEUR PAR NUMÉRO ===");
            log.info("Numéro recherché: {}", numero);
            
            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);
            
            ConteneurAffectation conteneur;
            
            if (roleUtilisateur == EnumRole.LIVREUR) {
                // Pour un déclarant, vérifier qu'il peut accéder à ce conteneur
                String codeDeclarant = utilisateurCourant.getCodeDeclarant() != null 
                    ? utilisateurCourant.getCodeDeclarant() 
                    : utilisateurCourant.getDeclarant().getCodeDeclarant();
                    
                conteneur = conteneurAffectationRepository.findByNumeroAndDeclarantCode(numero, codeDeclarant)
                    .orElseThrow(() -> new RuntimeException("Conteneur non trouvé ou accès non autorisé"));
                    
            } else {
                // Pour DG et DOUANE, accès libre
                conteneur = conteneurAffectationRepository.findByNumeroRdv(numero)
                    .orElseThrow(() -> new RuntimeException("Conteneur non trouvé avec le numéro: " + numero));
            }
            
            log.info(" Conteneur trouvé: {}", conteneur.getReference());
            return Mapper.toConteneurAffectationDto(conteneur);
            
        } catch (Exception e) {
            log.error("Erreur lors de la récupération du conteneur", e);
            throw new RuntimeException("Erreur lors de la récupération: " + e.getMessage(), e);
        }
    }
    @Override
    public List<ConteneurAffectationDto> listeAppurement() {
        log.info("hello {}",utilisateurService.getCurentUtilisateur().getCodeDeclarant());
        List<ConteneurAffectation> conteneurAffectations = conteneurAffectationRepository.findByDeclarant(utilisateurService.getCurentUtilisateur().getCodeDeclarant());
        List<ConteneurAffectation> conteneurAffectationByStatus = conteneurAffectationRepository.findByStatus(true);
        List<ConteneurAffectation> conteneurAffectationAll = conteneurAffectationRepository.findAllSortiesAlls();
        List<ConteneurAffectationDto> conteneurAffectationDtos = new ArrayList<>();
       switch (utilisateurService.getCurentUtilisateur().getRoles().get(0)){
           case LIVREUR:
               conteneurAffectations.forEach(c -> {
//            if(c.getDeclaration().getDeclarant().getCodeDeclarant() == utilisateurService.getCurentUtilisateur().getCodeDeclarant()){
//                conteneurAffectationDtos.add(Mapper.toConteneurAffectationDto(c));
//            }
                   conteneurAffectationDtos.add(Mapper.toConteneurAffectationDto(c));
               });
               break;


           case DOUANE:
               conteneurAffectationByStatus.forEach(c -> {
//            if(c.getDeclaration().getDeclarant().getCodeDeclarant() == utilisateurService.getCurentUtilisateur().getCodeDeclarant()){
//                conteneurAffectationDtos.add(Mapper.toConteneurAffectationDto(c));
//            }
                   conteneurAffectationDtos.add(Mapper.toConteneurAffectationDto(c));
               });
               break;
           case DG:
               conteneurAffectationAll.forEach(c -> {
//            if(c.getDeclaration().getDeclarant().getCodeDeclarant() == utilisateurService.getCurentUtilisateur().getCodeDeclarant()){
//                conteneurAffectationDtos.add(Mapper.toConteneurAffectationDto(c));
//            }
                   conteneurAffectationDtos.add(Mapper.toConteneurAffectationDto(c));
               });
               break;
       }

        return conteneurAffectationDtos;
    }

    @Override
    public ConteneurAffectationDto validationSortieConteneurAffecte(String reference) {
        ConteneurAffectation conteneurAffectation = conteneurAffectationRepository.findByNumero(reference);
        conteneurAffectation.setDateSortie(new Date());
        conteneurAffectation.setStatus(true);
       ConteneurAffectation conteneurAffectationSave = conteneurAffectationRepository.save(conteneurAffectation);
       List<DetailAffectationConteneur> detailAffectationConteneurs = detailAffectationConteneurRepository.listeByNumero(conteneurAffectationSave.getNumero());

        detailAffectationConteneurs.forEach(d -> {
            log.info("---------------------------------------");
            log.info("dtail {}",d.getNumeroConteneur());

                d.setStatus(true);
                detailAffectationConteneurRepository.save(d);


        });

        return Mapper.toConteneurAffectationDto(conteneurAffectationSave);
    }

    @Override
    public ConteneurAffectationDto getConteneur(String reference) {
        List<BonSortieSydonia> bonSorties = bonSortieSydoniaRepository.getBonSortieByReferenceDec(reference);
        
        if (bonSorties.isEmpty()) {
            throw new RuntimeException("Aucun BonSortie trouvé pour la référence: " + reference);
        }
        
        // Prendre le premier résultat
        BonSortieSydonia bonSortieSydonia = bonSorties.get(0);
        return Mapper.toConteneurAffectationForByBon(bonSortieSydonia);
    }

    @Override
    public ConteneurAffectationDto getConteneurByDeclaration(String uuid) {
        List<BonSortieSydonia> bonSorties = bonSortieSydoniaRepository.findByDeclarationUuid(uuid);

        if (bonSorties.isEmpty()) {
            throw new RuntimeException("Aucun BonSortie trouvé pour la dec uuid: " + uuid);
        }

        // Prendre le premier résultat
        BonSortieSydonia bonSortieSydonia = bonSorties.get(0);
        return Mapper.toConteneurAffectationForByBon(bonSortieSydonia);
    }

    @Override
    public ConteneurAffectationDto getConteneurScan(String reference) {
        ConteneurAffectation conteneurAffectation = conteneurAffectationRepository.findByNumero(reference);
        return Mapper.toConteneurAffectationDto(conteneurAffectation);
    }

    @Override
    public void delete(String uuid) {
       conteneurAffectationRepository.deleteById(uuid);
    }
    
    //recheche
    @Override
    public PageDataDto<ConteneurAffectationDto> rechercheConteneurs(String key,Date dateDebutSortie,Date dateFinSortie, 
            int page, 
            int size) {
    	
    	PageDataDto<ConteneurAffectationDto> pageData = new PageDataDto<>();
    	Pageable pageable = PageRequest.of(page, size, Sort.by("dateSortie").descending());
    	Page<ConteneurAffectation> pageConteneurs;
    	// Obtenir le rôle actuel de l'utilisateur
        EnumRole roleUtilisateur = utilisateurService.getCurentUtilisateur().getRoles().get(0);
        if (roleUtilisateur == EnumRole.LIVREUR) {
        	// Obtenir le code déclarant de l'utilisateur courant
            String codeDeclarant = utilisateurService.getCurentUtilisateur().getCodeDeclarant();
            if (key == null && dateDebutSortie == null && dateFinSortie == null) {
                // Aucun critère de recherche
                pageConteneurs = conteneurAffectationRepository.findstatusByDeclarant(codeDeclarant,pageable);
            } else if (key != null && dateDebutSortie == null && dateFinSortie == null) {
                // Recherche par mot-clé uniquement
                pageConteneurs = conteneurAffectationRepository.findByKeyAndDeclarant(
                        key.toLowerCase(), codeDeclarant, pageable);
            }
            else if (key == null && (dateDebutSortie != null || dateFinSortie != null)) {
                // Recherche par plage de dates uniquement
                pageConteneurs = conteneurAffectationRepository.findByDateSortieRangeAndDeclarant(
                        dateDebutSortie, dateFinSortie, codeDeclarant, pageable);
            }else {
                // Recherche combinée (mot-clé + dates)
                pageConteneurs = conteneurAffectationRepository.findByKeyAndDateSortieRangeAndDeclarant(
                        key.toLowerCase(), dateDebutSortie, dateFinSortie, codeDeclarant, pageable);
            }
        } 
        else if (roleUtilisateur == EnumRole.DOUANE) {
            // Pour le rôle DOUANE, on filtre par status = true (validés)
            if (key == null && dateDebutSortie == null && dateFinSortie == null) {
                // Aucun critère de recherche
                pageConteneurs = conteneurAffectationRepository.findByStatus(true, pageable);
            } 
            else if (key != null && dateDebutSortie == null && dateFinSortie == null) {
                // Recherche par mot-clé uniquement
                pageConteneurs = conteneurAffectationRepository.findByKeyAndStatusTrue(
                        key.toLowerCase(), pageable);
            }
            else if (key == null && (dateDebutSortie != null || dateFinSortie != null)) {
                // Recherche par plage de dates uniquement
                pageConteneurs = conteneurAffectationRepository.findByDateSortieRangeAndStatusTrue(
                        dateDebutSortie, dateFinSortie, pageable);
            }
            else {
                // Recherche combinée (mot-clé + dates)
                pageConteneurs = conteneurAffectationRepository.findByKeyAndDateSortieRangeAndStatusTrue(
                        key.toLowerCase(), dateDebutSortie, dateFinSortie, pageable);
            }
        } else {
            // Pour les autres rôles, on retourne une liste vide
            log.warn("Utilisateur avec rôle non géré: {}", roleUtilisateur);
            pageConteneurs = Page.empty(pageable);
        }
        List<ConteneurAffectationDto> conteneurDtos = new ArrayList<>();
        pageConteneurs.getContent().forEach(conteneur -> {
            conteneurDtos.add(Mapper.toConteneurAffectationDto(conteneur));
        });
        pageData.setData(conteneurDtos);
        pageData.getPage().setPageNumber(page);
        pageData.getPage().setSize(size);
        pageData.getPage().setTotalElements(pageConteneurs.getTotalElements());
        pageData.getPage().setTotalPages(pageConteneurs.getTotalPages());
        
       
        
        return pageData;    
        
    }
    @Override
	public PageDataDto<ConteneurAffectationDto> getListeAppurementSortiePagines(int page, int size) {
	    PageDataDto<ConteneurAffectationDto> pageData = new PageDataDto<>();
	    
	    // Créer l'objet Pageable pour la pagination
	    Pageable pageable = PageRequest.of(page, size, Sort.by("dateSortie").descending());
	    Page<ConteneurAffectation> pageConteneurs;
	    EnumRole roleUtilisateur = utilisateurService.getCurentUtilisateur().getRoles().get(0);
	    
	    if (roleUtilisateur == EnumRole.LIVREUR) {
	        // Pour un déclarant, récupérer uniquement ses propres appurements sortis
	        String codeDeclarant = utilisateurService.getCurentUtilisateur().getCodeDeclarant();
	        pageConteneurs = conteneurAffectationRepository.findByStatusTrueAndDeclarant(
	                codeDeclarant, pageable);
	    } 
	    else if (roleUtilisateur == EnumRole.DOUANE || roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DGA || roleUtilisateur == EnumRole.DIS || roleUtilisateur == EnumRole.CHEF_BUREAU_PARC ) {
	        pageConteneurs = conteneurAffectationRepository.findByStatus(true, pageable);
	    } 
	    else {
	        //  retourner une liste vide
	        log.warn("Utilisateur avec rôle non géré pour appurements sortis: {}", roleUtilisateur);
	        pageConteneurs = Page.empty(pageable);
	    }
	    
	    List<ConteneurAffectationDto> conteneurDtos = new ArrayList<>();
	    pageConteneurs.getContent().forEach(conteneur -> {
	        conteneurDtos.add(Mapper.toConteneurAffectationDto(conteneur));
	    });
	    
	   
	    pageData.setData(conteneurDtos);
	    pageData.getPage().setPageNumber(page);
	    pageData.getPage().setSize(size);
	    pageData.getPage().setTotalElements(pageConteneurs.getTotalElements());
	    pageData.getPage().setTotalPages(pageConteneurs.getTotalPages());
	    return pageData;
	}
    @Override
    public PageDataDto<ConteneurAffectationDto> getListeAppurementEnAttentePagines(int page, int size) {
        PageDataDto<ConteneurAffectationDto> pageData = new PageDataDto<>();

        
        Pageable pageable = PageRequest.of(page, size, Sort.by("dateCreation").descending());
        
        Page<ConteneurAffectation> pageConteneurs;
        EnumRole roleUtilisateur = utilisateurService.getCurentUtilisateur().getRoles().get(0);

        if (roleUtilisateur == EnumRole.LIVREUR) {
            // Pour un déclarant, récupérer uniquement ses propres conteneurs en attente
            String codeDeclarant = utilisateurService.getCurentUtilisateur().getCodeDeclarant();
            pageConteneurs = conteneurAffectationRepository.findByStatusFalseAndDeclarant(
                    codeDeclarant, pageable);
        }
        else if (roleUtilisateur == EnumRole.DOUANE || roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DGA || roleUtilisateur == EnumRole.DIS || roleUtilisateur == EnumRole.CHEF_BUREAU_PARC ) {
            
            pageConteneurs = conteneurAffectationRepository.findByStatus(false, pageable);
        }
        else {
            // Pour les autres rôles, liste vide
            log.warn("Utilisateur avec rôle non géré pour appurements en attente: {}", roleUtilisateur);
            pageConteneurs = Page.empty(pageable);
        }

        List<ConteneurAffectationDto> conteneurDtos = new ArrayList<>();
        pageConteneurs.getContent().forEach(conteneur -> {
            conteneurDtos.add(Mapper.toConteneurAffectationDto(conteneur));
        });

        pageData.setData(conteneurDtos);
        pageData.getPage().setPageNumber(page);
        pageData.getPage().setSize(size);
        pageData.getPage().setTotalElements(pageConteneurs.getTotalElements());
        pageData.getPage().setTotalPages(pageConteneurs.getTotalPages());
        
        return pageData;
    }
    
    @Override
    @Cacheable(value = "dashboard", keyGenerator = "userAwareCacheKeyGenerator")
    public TableauDeBordUniverselDto getTableauDeBordUniversel(String codeDeclarantFiltre, Date dateDebut, Date dateFin, int page, int size) {
    	TableauDeBordUniverselDto tableauDeBord = new TableauDeBordUniverselDto(); 
    	Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
        EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);
     // Configurer le contexte
        tableauDeBord.setRoleUtilisateur(roleUtilisateur.toString());
     // Définir les dates par défaut si non spécifiées
        Date aujourdhui = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(aujourdhui);
        
        if (dateDebut == null) {
            calendar.add(Calendar.DAY_OF_MONTH, -30);
            dateDebut = calendar.getTime();
            calendar.setTime(aujourdhui);
        }
        
        if (dateFin == null) {
            dateFin = aujourdhui;
        }
        tableauDeBord.setDateDebut(dateDebut);
        tableauDeBord.setDateFin(dateFin);
     // Variables pour les calculs
        String codeDeclarantPourRequetes = null;
        boolean isFiltered = false;
        switch (roleUtilisateur) {
        case DG,DGA,DIS,CHEF_BUREAU_PARC,CHEF_LIVREUR:
        	// Le DG peut voir globalement ou filtrer par déclarant
            if (codeDeclarantFiltre != null && !codeDeclarantFiltre.isEmpty()) {
                codeDeclarantPourRequetes = codeDeclarantFiltre;
                isFiltered = true;
                tableauDeBord.setTitreTableauDeBord("Tableau de Bord DG - Déclarant " + codeDeclarantFiltre);
                tableauDeBord.setMessageContextuel("Vue filtrée pour le déclarant " + codeDeclarantFiltre);
            } else {
                tableauDeBord.setTitreTableauDeBord("Tableau de Bord DG - Vue Globale");
                tableauDeBord.setMessageContextuel("Vue d'ensemble de tous les déclarants");
            }
         
            break;
        case LIVREUR:
            // Le déclarant ne voit que ses propres données
        	 if (utilisateurCourant.getCodeDeclarant() != null) {
        	        codeDeclarantPourRequetes = utilisateurCourant.getCodeDeclarant();
        	    } else if (utilisateurCourant.getDeclarant() != null) {
        	        codeDeclarantPourRequetes = utilisateurCourant.getDeclarant().getCodeDeclarant();
        	    } else {
        	        throw new RuntimeException("Utilisateur déclarant sans code déclarant associé");
        	    }
            //codeDeclarantPourRequetes = utilisateurCourant.getCodeDeclarant();
            tableauDeBord.setCodeDeclarantUtilisateur(codeDeclarantPourRequetes);
            tableauDeBord.setTitreTableauDeBord("Tableau de Bord Déclarant");
            tableauDeBord.setMessageContextuel("Vos conteneurs et statistiques");
            break;
            
        case DOUANE:
            // Le douanier voit tous les conteneurs validés (sortis)
            tableauDeBord.setTitreTableauDeBord("Tableau de Bord Douane");
            tableauDeBord.setMessageContextuel("Conteneurs validés pour sortie");
            break;
            
        default:
            throw new RuntimeException("Rôle non supporté pour le tableau de bord: " + roleUtilisateur);
    }
        tableauDeBord.setCodeDeclarantFiltre(codeDeclarantFiltre);
        tableauDeBord.setFiltered(isFiltered);
        
        //CALCUL DES STATISTIQUES
        
        // Calculs des dates pour les périodes
        calendar.setTime(aujourdhui);
     // Cette semaine
        calendar.set(Calendar.DAY_OF_WEEK, calendar.getFirstDayOfWeek());
        Date debutSemaine = calendar.getTime();
        calendar.add(Calendar.DAY_OF_WEEK, 6);
        Date finSemaine = calendar.getTime();
        // Ce mois
        calendar.setTime(aujourdhui);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        Date debutMois = calendar.getTime();
        calendar.add(Calendar.MONTH, 1);
        calendar.add(Calendar.DAY_OF_MONTH, -1);
        Date finMois = calendar.getTime();
        List<Object[]> resultatsJournaliers, resultatsHebdomadaires, resultatsMensuels;
     // Statistiques selon le contexte (global ou filtré)
        Long sortiesAujourdhui, sortiesSemaine, sortiesMois, sortiesTotal, enAttente;
        if (roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DGA || roleUtilisateur == EnumRole.CHEF_BUREAU_PARC || roleUtilisateur == EnumRole.DIS || roleUtilisateur == EnumRole.CHEF_LIVREUR && !isFiltered) {
            // Vue globale pour le DG - COMPTE LES CONTENEURS
            sortiesAujourdhui = conteneurAffectationRepository.countConteneursSortiesByDateGlobal(aujourdhui);
            sortiesSemaine = conteneurAffectationRepository.countConteneursSortiesByDateRangeGlobal(debutSemaine, finSemaine);
            sortiesMois = conteneurAffectationRepository.countConteneursSortiesByDateRangeGlobal(debutMois, finMois);
            sortiesTotal = conteneurAffectationRepository.countConteneursEnSortieGlobal();
            enAttente = conteneurAffectationRepository.countConteneursEnAttenteGlobal();
            
            // Statistiques détaillées des conteneurs
            resultatsJournaliers = conteneurAffectationRepository.getStatistiquesConteneurJournalieresGlobal(dateDebut, dateFin);
            resultatsHebdomadaires = conteneurAffectationRepository.getStatistiquesConteneurHebdomadairesGlobal(dateDebut, dateFin);
            resultatsMensuels = conteneurAffectationRepository.getStatistiquesConteneurMensuellesGlobal(dateDebut, dateFin);
            
            resultatsJournaliers = conteneurAffectationRepository.getStatistiquesJournalieresGlobal(dateDebut, dateFin);
            resultatsHebdomadaires = conteneurAffectationRepository.getStatistiquesHebdomadairesGlobal(dateDebut, dateFin);
            resultatsMensuels = conteneurAffectationRepository.getStatistiquesMensuellesGlobal(dateDebut, dateFin);
        } else {
        	// Vue filtrée ou spécifique à un rôle - COMPTE LES CONTENEURS
            sortiesAujourdhui = conteneurAffectationRepository.countConteneursSortiesByDate(aujourdhui, codeDeclarantPourRequetes);
            sortiesSemaine = conteneurAffectationRepository.countConteneursSortiesByDateRange(debutSemaine, finSemaine, codeDeclarantPourRequetes);
            sortiesMois = conteneurAffectationRepository.countConteneursSortiesByDateRange(debutMois, finMois, codeDeclarantPourRequetes);
            sortiesTotal = conteneurAffectationRepository.countConteneursEnSotieByDeclarant(codeDeclarantPourRequetes);
            enAttente = conteneurAffectationRepository.countConteneursEnAttenteByDeclarant(codeDeclarantPourRequetes);
            
            // Statistiques détaillées des conteneurs
            resultatsJournaliers = conteneurAffectationRepository.getStatistiquesConteneurJournalieres(dateDebut, dateFin, codeDeclarantPourRequetes);
            resultatsHebdomadaires = conteneurAffectationRepository.getStatistiquesConteneurHebdomadaires(dateDebut, dateFin, codeDeclarantPourRequetes);
            resultatsMensuels = conteneurAffectationRepository.getStatistiquesConteneurMensuelles(dateDebut, dateFin, codeDeclarantPourRequetes);
            resultatsJournaliers = conteneurAffectationRepository.getStatistiquesJournalieres(dateDebut, dateFin, codeDeclarantPourRequetes);
            resultatsHebdomadaires = conteneurAffectationRepository.getStatistiquesHebdomadaires(dateDebut, dateFin, codeDeclarantPourRequetes);
            resultatsMensuels = conteneurAffectationRepository.getStatistiquesMensuelles(dateDebut, dateFin, codeDeclarantPourRequetes);
        }
        tableauDeBord.setTotalConteneursSortisAujourdhui(sortiesAujourdhui);
        tableauDeBord.setTotalConteneursSortisSemaine(sortiesSemaine);
        tableauDeBord.setTotalConteneursSortisMois(sortiesMois);
        tableauDeBord.setTotalConteneursSortisTotal(sortiesTotal);
        tableauDeBord.setTotalConteneursEnAttente(enAttente);
        
        // STATISTIQUES DÉTAILLÉES par codedeclarant
        
        if (roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DGA || roleUtilisateur == EnumRole.CHEF_BUREAU_PARC || roleUtilisateur == EnumRole.DIS || roleUtilisateur == EnumRole.CHEF_LIVREUR && !isFiltered) {
            // Statistiques globales
            resultatsJournaliers = conteneurAffectationRepository.getStatistiquesJournalieresGlobal(dateDebut, dateFin);
            resultatsHebdomadaires = conteneurAffectationRepository.getStatistiquesHebdomadairesGlobal(dateDebut, dateFin);
            resultatsMensuels = conteneurAffectationRepository.getStatistiquesMensuellesGlobal(dateDebut, dateFin);
        } else {
            // Statistiques filtrées
            resultatsJournaliers = conteneurAffectationRepository.getStatistiquesJournalieres(dateDebut, dateFin, codeDeclarantPourRequetes);
            resultatsHebdomadaires = conteneurAffectationRepository.getStatistiquesHebdomadaires(dateDebut, dateFin, codeDeclarantPourRequetes);
            resultatsMensuels = conteneurAffectationRepository.getStatistiquesMensuelles(dateDebut, dateFin, codeDeclarantPourRequetes);
        }
     // Conversion des statistiques journalières
        List<StatistiquesJournalieresDto> statistiquesJournalieres = new ArrayList<>();
        for (Object[] resultat : resultatsJournaliers) {
            Date jour = (Date) resultat[0];
            Long count = ((Number) resultat[1]).longValue();
            statistiquesJournalieres.add(new StatistiquesJournalieresDto(jour, count));
        }
        tableauDeBord.setStatistiquesJournalieres(statistiquesJournalieres);
        // Conversion des statistiques hebdomadaires
        List<StatistiquesHebdomadairesDto> statistiquesHebdomadaires = new ArrayList<>();
        for (Object[] resultat : resultatsHebdomadaires) {
            int annee = ((Number) resultat[0]).intValue();
            int semaine = ((Number) resultat[1]).intValue();
            Long count = ((Number) resultat[2]).longValue();
            statistiquesHebdomadaires.add(new StatistiquesHebdomadairesDto(annee, semaine, count));
        }
        tableauDeBord.setStatistiquesHebdomadaires(statistiquesHebdomadaires);
     // Conversion des statistiques mensuelles
        List<StatistiquesMensuellesDto> statistiquesMensuelles = new ArrayList<>();
        for (Object[] resultat : resultatsMensuels) {
            int annee = ((Number) resultat[0]).intValue();
            int mois = ((Number) resultat[1]).intValue();
            Long count = ((Number) resultat[2]).longValue();
            statistiquesMensuelles.add(new StatistiquesMensuellesDto(annee, mois, count));
        }
        tableauDeBord.setStatistiquesMensuelles(statistiquesMensuelles);

        // Liste paginée des conteneurs sortis (activités)
        PageDataDto<ConteneurAffectationDto> listeSortis = rechercherConteneursSortis(
                null, codeDeclarantPourRequetes, dateDebut, dateFin, page, size);
        tableauDeBord.setListeConteneursSortis(listeSortis);

        // Déclarations du déclarant (LIVREUR — visibilité même sans conteneur sorti)
        if (roleUtilisateur == EnumRole.LIVREUR) {
            Declarant declarant = utilisateurCourant.getDeclarant();
            if (declarant != null) {
                long nbDeclarations = declarationRepository
                        .findByDeclarant(declarant).size();
                tableauDeBord.setTotalDeclarationsActives(nbDeclarations);
                if (nbDeclarations > 0 && (sortiesTotal == null || sortiesTotal == 0)) {
                    tableauDeBord.setMessageContextuel(
                            nbDeclarations + " déclaration(s) en cours — conteneurs sortis : "
                                    + (sortiesTotal != null ? sortiesTotal : 0));
                }
            }
        }

        return tableauDeBord;
    }
    /**
     * Récupère les statistiques de destination - RÉSERVÉ AU DG
     */
    @Override
    public PageDataDto<StatistiquesDestinationDto> getStatistiquesDestinations(String codeDeclarantFiltre, Date dateDebut, Date dateFin, int page, int size) {
        
        log.info("=== CALCUL STATISTIQUES DESTINATIONS AVEC PAGINATION ===");
        
        PageDataDto<StatistiquesDestinationDto> pageData = new PageDataDto<>();
        
        Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
        EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);
        
        // SÉCURITÉ : seul le DG peut accéder
        if (roleUtilisateur != EnumRole.DG && 
                roleUtilisateur != EnumRole.DGA && 
                roleUtilisateur != EnumRole.DIS && 
                roleUtilisateur != EnumRole.CHEF_BUREAU_PARC) {
            throw new RuntimeException("Accès non autorisé. Les statistiques destinations sont réservées au DG.");
        }
        
        // Définir les dates par défaut si nécessaires (VOTRE LOGIQUE EXACTE)
        Date aujourdhui = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(aujourdhui);
        
        if (dateDebut == null) {
            calendar.add(Calendar.DAY_OF_MONTH, -30);
            dateDebut = calendar.getTime();
            calendar.setTime(aujourdhui);
        }
        
        if (dateFin == null) {
            dateFin = aujourdhui;
        }
        
        // UTILISER VOS MÉTHODES EXISTANTES pour récupérer toutes les destinations
        List<Map<String, Object>> toutesLesDestinations;
        
        if (codeDeclarantFiltre != null && !codeDeclarantFiltre.isEmpty()) {
            // Statistiques pour un déclarant spécifique
            toutesLesDestinations = getStatistiquesParDestinationDeclarant(codeDeclarantFiltre);
        } else if (dateDebut != null && dateFin != null) {
            // Statistiques pour une période
            toutesLesDestinations = getStatistiquesParDestinationPeriode(dateDebut, dateFin);
        } else {
            // Statistiques globales
            toutesLesDestinations = getStatistiquesParDestination();
        }
        
        // Si pas de résultats, retourner une page vide
        if (toutesLesDestinations == null || toutesLesDestinations.isEmpty()) {
            pageData.setData(new ArrayList<>());
            pageData.getPage().setPageNumber(page);
            pageData.getPage().setSize(size);
            pageData.getPage().setTotalElements(0L);
            pageData.getPage().setTotalPages(0);
            return pageData;
        }
        
        // Créer les données complètes et évolution une seule fois (pour éviter de répéter)
        List<Map<String, Object>> statistiquesCompletes = getStatistiquesCompletesParDestination();
        List<Map<String, Object>> evolution;
        
        if (dateDebut == null || dateFin == null) {
            Calendar cal = Calendar.getInstance();
            Date finEvolution = cal.getTime();
            cal.add(Calendar.DAY_OF_MONTH, -7);
            Date debutEvolution = cal.getTime();
            evolution = getEvolutionParDestination(debutEvolution, finEvolution);
        } else {
            evolution = getEvolutionParDestination(dateDebut, dateFin);
        }
        
        // Transformer chaque destination en StatistiquesDestinationDto
        List<StatistiquesDestinationDto> listeDestinationDtos = new ArrayList<>();
        
        for (Map<String, Object> destMap : toutesLesDestinations) {
            StatistiquesDestinationDto dto = new StatistiquesDestinationDto();
            // Remplir les informations contextuelles
            dto.setRoleUtilisateur(roleUtilisateur.toString());
            dto.setDateDebut(dateDebut);
            dto.setDateFin(dateFin);
            dto.setCodeDeclarantFiltre(codeDeclarantFiltre);
            
            boolean isFiltered = (codeDeclarantFiltre != null && !codeDeclarantFiltre.isEmpty());
            dto.setFiltered(isFiltered);
            
            if (isFiltered) {
                dto.setTitre("Statistiques Destinations - Déclarant " + codeDeclarantFiltre);
                dto.setMessageContextuel("Destinations pour le déclarant " + codeDeclarantFiltre);
            } else {
                dto.setTitre("Statistiques Destinations - Vue Globale");
                dto.setMessageContextuel("Toutes les destinations de tous les déclarants");
            }
            
            // Pour cette destination, créer une liste avec seulement cette destination
            List<Map<String, Object>> destinationUnique = new ArrayList<>();
            destinationUnique.add(destMap);
            dto.setStatistiquesParDestination(destinationUnique);
            
            // Ajouter les statistiques complètes et évolution (partagées)
            dto.setStatistiquesCompletesParDestination(statistiquesCompletes);
            dto.setEvolutionParDestination(evolution);
            
            listeDestinationDtos.add(dto);
        }
        
        // Appliquer la pagination sur la liste de DTOs (MÊME LOGIQUE QUE VOS AUTRES MÉTHODES)
        int totalElements = listeDestinationDtos.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int startIndex = page * size;
        int endIndex = Math.min(startIndex + size, totalElements);
        
        List<StatistiquesDestinationDto> destinationsPage;
        if (startIndex >= totalElements) {
            destinationsPage = new ArrayList<>();
        } else {
            destinationsPage = new ArrayList<>(listeDestinationDtos.subList(startIndex, endIndex));
        }
        
        // Configurer les métadonnées de pagination (EXACTEMENT COMME VOTRE rechercheGlobale)
        pageData.setData(destinationsPage);
        pageData.getPage().setPageNumber(page);
        pageData.getPage().setSize(size);
        pageData.getPage().setTotalElements((long) totalElements);
        pageData.getPage().setTotalPages(totalPages);
        
        log.info("Statistiques destinations calculées: {} sur {} total (page {})", 
                 destinationsPage.size(), totalElements, page);
        
        return pageData;
    }
    /**
     * Méthode de calculerStatistiquesDestinationsAvecLogiqueExistante
     */
    private void calculerStatistiquesDestinationsAvecLogiqueExistante(StatistiquesDestinationDto statistiques, 
                                                                    String codeDeclarantFiltre, 
                                                                    Date dateDebut, 
                                                                    Date dateFin) {
        try {
            // COPIE EXACTE de votre logique dans ajouterStatistiquesDestination
            List<Map<String, Object>> statistiquesDestination;

            if (codeDeclarantFiltre != null && !codeDeclarantFiltre.isEmpty()) {
                // Statistiques pour un déclarant spécifique
                statistiquesDestination = getStatistiquesParDestinationDeclarant(codeDeclarantFiltre);
            } else if (dateDebut != null && dateFin != null) {
                // Statistiques pour une période
                statistiquesDestination = getStatistiquesParDestinationPeriode(dateDebut, dateFin);
            } else {
                // Statistiques globales
                statistiquesDestination = getStatistiquesParDestination();
            }

            statistiques.setStatistiquesParDestination(statistiquesDestination);

            // Ajouter aussi les statistiques complètes pour les graphiques
            List<Map<String, Object>> statistiquesCompletes = getStatistiquesCompletesParDestination();
            statistiques.setStatistiquesCompletesParDestination(statistiquesCompletes);

            // Évolution par destination (derniers 7 jours par défaut)
            if (dateDebut == null || dateFin == null) {
                Calendar cal = Calendar.getInstance();
                Date finEvolution = cal.getTime();
                cal.add(Calendar.DAY_OF_MONTH, -7);
                Date debutEvolution = cal.getTime();

                List<Map<String, Object>> evolution = getEvolutionParDestination(debutEvolution, finEvolution);
                statistiques.setEvolutionParDestination(evolution);
            } else {
                List<Map<String, Object>> evolution = getEvolutionParDestination(dateDebut, dateFin);
                statistiques.setEvolutionParDestination(evolution);
            }

            log.info("Statistiques destinations calculées: {} destinations", 
                     statistiquesDestination != null ? statistiquesDestination.size() : 0);

        } catch (Exception e) {
            // En cas d'erreur, on met des listes vides pour éviter les erreurs frontend
            statistiques.setStatistiquesParDestination(new ArrayList<>());
            statistiques.setStatistiquesCompletesParDestination(new ArrayList<>());
            statistiques.setEvolutionParDestination(new ArrayList<>());

            log.error("Erreur lors du calcul des statistiques par destination: {}", e.getMessage(), e);
            throw new RuntimeException("Erreur lors du calcul des statistiques destinations", e);
        }
    }


    @Override
    public PageDataDto<ConteneurAffectationDto> rechercherConteneursSortis(
        String searchKey,
        String codeDeclarant, 
        Date dateDebut,
        Date dateFin,
        int page,
        int size) {

        try {
            log.info("=== RECHERCHE CONTENEURS SORTIS ===");
            log.info("Filtres - Recherche: '{}', Code: '{}', Dates: {} à {}", 
                    searchKey, codeDeclarant, dateDebut, dateFin);

            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);
            
            log.info("Utilisateur: {} - Rôle: {}", utilisateurCourant.getUsername(), roleUtilisateur);

            // GESTION DU CODE DÉCLARANT SELON LE RÔLE
            String codeDeclarantPourRequetes = null;
            boolean isFiltered = false;
            
            switch (roleUtilisateur) {
                case DG:
                case DGA:
                case CHEF_BUREAU_PARC:
                case DIS:
                    // Le DG peut voir globalement ou filtrer par déclarant
                    if (codeDeclarant != null && !codeDeclarant.isEmpty()) {
                        codeDeclarantPourRequetes = codeDeclarant;
                        isFiltered = true;
                        log.info("DG - Vue filtrée pour le déclarant: {}", codeDeclarant);
                    } else {
                        log.info("DG - Vue globale");
                    }
                    break;
                    
                case LIVREUR:
                   
                    if (utilisateurCourant.getCodeDeclarant() != null) {
                        codeDeclarantPourRequetes = utilisateurCourant.getCodeDeclarant();
                    } else if (utilisateurCourant.getDeclarant() != null) {
                        codeDeclarantPourRequetes = utilisateurCourant.getDeclarant().getCodeDeclarant();
                    } else {
                        throw new RuntimeException("Utilisateur déclarant sans code déclarant associé");
                    }
                    isFiltered = true;
                    log.info("LIVREUR - Accès restreint au code: {}", codeDeclarantPourRequetes);
                    
                    break;
                    
                case DOUANE:
                    // Le douanier voit tous les conteneurs validés (sortis)
                    if (codeDeclarant != null && !codeDeclarant.isEmpty()) {
                        codeDeclarantPourRequetes = codeDeclarant;
                        isFiltered = true;
                        log.info("DOUANE - Vue filtrée pour le déclarant: {}", codeDeclarant);
                    } else {
                        log.info("DOUANE - Vue de tous les conteneurs sortis");
                    }
                    break;
                case CHEF_LIVREUR:
                    // Le Livreur voit tous les conteneurs  (sortis)
                    if (codeDeclarant != null && !codeDeclarant.isEmpty()) {
                        codeDeclarantPourRequetes = codeDeclarant;
                        isFiltered = true;
                        log.info("CHEF_LIVREUR - Vue filtrée pour le déclarant: {}", codeDeclarant);
                    } else {
                        log.info("CHEF_LIVREUR - Vue de tous les conteneurs sortis");
                    }
                    break;
                    
                default:
                    throw new RuntimeException("Rôle non supporté pour la recherche: " + roleUtilisateur);
            }

            // Validation des paramètres
            if (page < 0) page = 0;
            if (size <= 0 || size > 100) size = 20;

            // Conversion des dates en String avec gestion des erreurs
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            String dateDebutStr = null;
            String dateFinStr = null;
            
            try {
                dateDebutStr = dateDebut != null ? dateFormat.format(dateDebut) : null;
                dateFinStr = dateFin != null ? dateFormat.format(dateFin) : null;
            } catch (Exception e) {
                log.warn("Erreur lors de la conversion des dates: {}", e.getMessage());
            }
            
            // Nettoyer et valider le terme de recherche
            String cleanSearchTerm = null;
            if (searchKey != null) {
                cleanSearchTerm = searchKey.trim();
                if (cleanSearchTerm.isEmpty() || cleanSearchTerm.length() < 2) {
                    cleanSearchTerm = null;
                }
            }

            

            Pageable pageable = PageRequest.of(page, size);
            Pageable pageableWithSort = PageRequest.of(page, size, 
                Sort.by(Sort.Direction.DESC, "dateSortie"));
            
            Page<ConteneurAffectation> pageConteneurs;
            
            try {
                
                if (cleanSearchTerm != null) {
                    log.info("📍 BRANCHE: Recherche avec terme de recherche");
                    
                    if (roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DOUANE || roleUtilisateur == EnumRole.CHEF_LIVREUR  && !isFiltered) {
                        log.info("MÉTHODE: findConteneursBySearchTermSimple (DG global)");
                        log.info("PARAMÈTRES: searchTerm='{}'", cleanSearchTerm);
                        pageConteneurs = conteneurAffectationRepository.findConteneursBySearchTermSimple(
                            cleanSearchTerm, pageable);
                    } else {
                        log.info("MÉTHODE: findConteneursBySearchTermAndDeclarant (filtré)");
                        log.info("PARAMÈTRES: searchTerm='{}', codeDeclarant='{}'", 
                                cleanSearchTerm, codeDeclarantPourRequetes);
                        
                        pageConteneurs = conteneurAffectationRepository.findConteneursBySearchTermAndDeclarant(
                            cleanSearchTerm, codeDeclarantPourRequetes, pageable);
                    }
                            
                } else if (dateDebutStr != null && dateFinStr != null) {
                    log.info("BRANCHE: Recherche par dates");
                    
                    if (roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DOUANE  || roleUtilisateur == EnumRole.CHEF_LIVREUR && !isFiltered) {
                        log.info("MÉTHODE: findConteneursSortiesParDatesGlobal (DG global)");
                        log.info("PARAMÈTRES: dateDebut='{}', dateFin='{}'", dateDebutStr, dateFinStr);
                        pageConteneurs = conteneurAffectationRepository.findConteneursSortiesParDatesGlobal(
                            dateDebutStr, dateFinStr, pageable);
                    } else {
                        log.info("MÉTHODE: findConteneursSortiesAvecDates (filtré)");
                        log.info("PARAMÈTRES: codeDeclarant='{}', dateDebut='{}', dateFin='{}'", 
                                codeDeclarantPourRequetes, dateDebutStr, dateFinStr);
                        
                        pageConteneurs = conteneurAffectationRepository.findConteneursSortiesAvecDates(
                            codeDeclarantPourRequetes, dateDebutStr, dateFinStr, pageable);
                    }
                            
                } else if (isFiltered || roleUtilisateur == EnumRole.LIVREUR) {
                    log.info("BRANCHE: Recherche par code déclarant");
                    log.info("MÉTHODE: findSortiesByDeclarant");
                    log.info("PARAMÈTRES: codeDeclarant='{}'", codeDeclarantPourRequetes);
                    // ✅ CORRECTION : Utiliser codeDeclarantPourRequetes
                    pageConteneurs = conteneurAffectationRepository.findSortiesByDeclarant(
                        codeDeclarantPourRequetes, pageable);
                            
                } else {
                    log.info("BRANCHE: Recherche tous les conteneurs");
                    
                    if (roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DOUANE || roleUtilisateur == EnumRole.CHEF_LIVREUR  || roleUtilisateur == EnumRole.DGA || roleUtilisateur == EnumRole.DIS || roleUtilisateur == EnumRole.CHEF_BUREAU_PARC && !isFiltered) {
                        log.info("MÉTHODE: findAllSorties (DG global)");
                        pageConteneurs = conteneurAffectationRepository.findAllSorties(pageableWithSort);
                    } else {
                        log.info("MÉTHODE: findSortiesByDeclarant (filtré par défaut)");
                        log.info("PARAMÈTRES: codeDeclarant='{}'", codeDeclarantPourRequetes);
                        
                        pageConteneurs = conteneurAffectationRepository.findSortiesByDeclarant(
                            codeDeclarantPourRequetes, pageableWithSort);
                    }
                }

                
                log.info("RÉSULTAT REPOSITORY: {} conteneurs trouvés sur {} total", 
                        pageConteneurs != null ? pageConteneurs.getNumberOfElements() : 0,
                        pageConteneurs != null ? pageConteneurs.getTotalElements() : 0);
                
            } catch (org.springframework.dao.DataAccessException e) {
                log.error("Erreur d'accès aux données lors de la recherche: {}", e.getMessage());
                log.error("Stack trace complet:", e);
                
                
                try {
                    log.info("Tentative de fallback vers findAllSorties ou findSortiesByDeclarant");
                    if (roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DOUANE || roleUtilisateur == EnumRole.CHEF_LIVREUR && !isFiltered) {
                        pageConteneurs = conteneurAffectationRepository.findAllSorties(pageableWithSort);
                    } else {
                       
                        pageConteneurs = conteneurAffectationRepository.findSortiesByDeclarant(
                            codeDeclarantPourRequetes, pageableWithSort);
                    }
                    log.info("Fallback réussi");
                } catch (Exception e2) {
                    log.error("Échec du fallback: {}", e2.getMessage());
                    pageConteneurs = Page.empty(pageable);
                }
                
            } catch (Exception e) {
                log.warn("Erreur avec la requête principale, tentative de fallback: {}", e.getMessage());
                log.error("Stack trace complet:", e);
                
                try {
                    if (roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DOUANE || roleUtilisateur == EnumRole.CHEF_LIVREUR && !isFiltered) {
                        pageConteneurs = conteneurAffectationRepository.findAllSorties(pageableWithSort);
                    } else {
                   
                        pageConteneurs = conteneurAffectationRepository.findSortiesByDeclarant(
                            codeDeclarantPourRequetes, pageableWithSort);
                    }
                    log.info("Fallback réussi");
                } catch (Exception e2) {
                    log.error("Échec du fallback: {}", e2.getMessage());
                    pageConteneurs = Page.empty(pageable);
                }
            }

            // SÉCURITÉ SUPPLÉMENTAIRE POUR LES DÉCLARANTS
            if (roleUtilisateur == EnumRole.LIVREUR && codeDeclarantPourRequetes == null) {
                log.error("SÉCURITÉ : Déclarant sans code déclarant, retour vide");
                pageConteneurs = Page.empty(pageable);
            }

            // Conversion en DTO
            List<ConteneurAffectationDto> conteneurDtos = new ArrayList<>();
            int conversionErrors = 0;
            
            for (ConteneurAffectation conteneur : pageConteneurs.getContent()) {
                try {
                    ConteneurAffectationDto dto = Mapper.toConteneurAffectationDto(conteneur);
                    if (dto != null) {
                        conteneurDtos.add(dto);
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

            // Création du résultat paginé
            PageDataDto<ConteneurAffectationDto> pageData = new PageDataDto<>();
            pageData.setData(conteneurDtos);
            pageData.getPage().setPageNumber(page);
            pageData.getPage().setSize(size);
            pageData.getPage().setTotalElements(pageConteneurs.getTotalElements());
            pageData.getPage().setTotalPages(pageConteneurs.getTotalPages());

            // Métadonnées de contexte
            log.info("Contexte de recherche: Rôle={}, Filtré={}, Code utilisé={}", 
                    roleUtilisateur, isFiltered, codeDeclarantPourRequetes);

            log.info("✅ FINAL : Trouvé {} conteneurs sortis sur {} au total (page {}/{})",
                conteneurDtos.size(), 
                pageConteneurs.getTotalElements(),
                page + 1,
                pageConteneurs.getTotalPages());

            return pageData;

        } catch (Exception e) {
            log.error("Erreur critique lors de la recherche de conteneurs sortis", e);
            throw new RuntimeException("Erreur lors de la recherche de conteneurs sortis: " + e.getMessage(), e);
        }
    }
    
    @Override
    public PageDataDto<ConteneurAffectationDto> rechercherConteneursstatussurlisteappurement(
        String searchKey,
        String codeDeclarant,
        int page,
        int size) {

        try {
            log.info("=== RECHERCHE CONTENEURS ===");
            log.info("Filtres - Recherche: '{}', Code: '{}'", 
                    searchKey, codeDeclarant);

            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);
            
            log.info("Utilisateur: {} - Rôle: {}", utilisateurCourant.getUsername(), roleUtilisateur);

            // GESTION DU CODE DÉCLARANT SELON LE RÔLE
            String codeDeclarantPourRequetes = null;
            boolean isFiltered = false;
            
            switch (roleUtilisateur) {
                case DG:
                case DGA:
                case CHEF_BUREAU_PARC:
                case DIS:
                    // Le DG peut voir globalement ou filtrer par déclarant
                    if (codeDeclarant != null && !codeDeclarant.isEmpty()) {
                        codeDeclarantPourRequetes = codeDeclarant;
                        isFiltered = true;
                        log.info("DG - Vue filtrée pour le déclarant: {}", codeDeclarant);
                    } else {
                        log.info("DG - Vue globale");
                    }
                    break;
                    
                case LIVREUR:
                   
                    if (utilisateurCourant.getCodeDeclarant() != null) {
                        codeDeclarantPourRequetes = utilisateurCourant.getCodeDeclarant();
                    } else if (utilisateurCourant.getDeclarant() != null) {
                        codeDeclarantPourRequetes = utilisateurCourant.getDeclarant().getCodeDeclarant();
                    } else {
                        throw new RuntimeException("Utilisateur déclarant sans code déclarant associé");
                    }
                    isFiltered = true;
                    log.info("LIVREUR - Accès restreint au code: {}", codeDeclarantPourRequetes);
                    
                    break;
                    
                case DOUANE:
                    // Le douanier voit tous les conteneurs validés (sortis)
                    if (codeDeclarant != null && !codeDeclarant.isEmpty()) {
                        codeDeclarantPourRequetes = codeDeclarant;
                        isFiltered = true;
                        log.info("DOUANE - Vue filtrée pour le déclarant: {}", codeDeclarant);
                    } else {
                        log.info("DOUANE - Vue de tous les conteneurs ");
                    }
                    break;
                    
                default:
                    throw new RuntimeException("Rôle non supporté pour la recherche: " + roleUtilisateur);
            }

            // Validation des paramètres
            if (page < 0) page = 0;
            if (size <= 0 || size > 100) size = 20;

            // Conversion des dates en String avec gestion des erreurs
           
            
            // Nettoyer et valider le terme de recherche
            String cleanSearchTerm = null;
            if (searchKey != null) {
                cleanSearchTerm = searchKey.trim();
                if (cleanSearchTerm.isEmpty() || cleanSearchTerm.length() < 2) {
                    cleanSearchTerm = null;
                }
            }

            

            Pageable pageable = PageRequest.of(page, size);
            Pageable pageableWithSort = PageRequest.of(page, size, 
            		Sort.by(Sort.Direction.DESC, "uuid"));
            
            Page<ConteneurAffectation> pageConteneurs;
            
            try {
                
                if (cleanSearchTerm != null) {
                    log.info("📍 BRANCHE: Recherche avec terme de recherche");
                    
                    if (roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DOUANE && !isFiltered) {
                        log.info("MÉTHODE: findConteneursBySearchTermSimplestatus (DG global)");
                        log.info("PARAMÈTRES: searchTerm='{}'", cleanSearchTerm);
                        pageConteneurs = conteneurAffectationRepository.findConteneursBySearchTermSimplestatus(
                            cleanSearchTerm, pageable);
                    } else {
                        log.info("MÉTHODE: findConteneursBySearchTermAndDeclarantstatus (filtré)");
                        log.info("PARAMÈTRES: searchTerm='{}', codeDeclarant='{}'", 
                                cleanSearchTerm, codeDeclarantPourRequetes);
                        
                        pageConteneurs = conteneurAffectationRepository.findConteneursBySearchTermAndDeclarantstatus(
                            cleanSearchTerm, codeDeclarantPourRequetes, pageable);
                    }
                            
                }  else if (isFiltered || roleUtilisateur == EnumRole.LIVREUR) {
                    log.info("BRANCHE: Recherche par code déclarant");
                    log.info("MÉTHODE: findstatusByDeclarant");
                    log.info("PARAMÈTRES: codeDeclarant='{}'", codeDeclarantPourRequetes);
                    // ✅ CORRECTION : Utiliser codeDeclarantPourRequetes
                    pageConteneurs = conteneurAffectationRepository.findstatusByDeclarant(
                        codeDeclarantPourRequetes, pageable);
                            
                } else {
                    log.info("BRANCHE: Recherche tous les conteneurs");
                    
                    if (roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DOUANE && !isFiltered) {
                        log.info("MÉTHODE: findAll (DG global)");
                        pageConteneurs = conteneurAffectationRepository.findAll(pageableWithSort);
                    } else {
                        log.info("MÉTHODE: findSortiesByDeclarant (filtré par défaut)");
                        log.info("PARAMÈTRES: codeDeclarant='{}'", codeDeclarantPourRequetes);

                        pageConteneurs = conteneurAffectationRepository.findstatusByDeclarant(
                            codeDeclarantPourRequetes, pageableWithSort);
                    }
                }

                
                log.info("RÉSULTAT REPOSITORY: {} conteneurs trouvés sur {} total", 
                        pageConteneurs != null ? pageConteneurs.getNumberOfElements() : 0,
                        pageConteneurs != null ? pageConteneurs.getTotalElements() : 0);
                
            } catch (org.springframework.dao.DataAccessException e) {
                log.error("Erreur d'accès aux données lors de la recherche: {}", e.getMessage());
                log.error("Stack trace complet:", e);
                
                
                try {
                    log.info("Tentative de fallback vers findAll ou findstatusByDeclarant");
                    if (roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DOUANE && !isFiltered) {
                        pageConteneurs = conteneurAffectationRepository.findAll(pageableWithSort);
                    } else {
                       
                        pageConteneurs = conteneurAffectationRepository.findstatusByDeclarant(
                            codeDeclarantPourRequetes, pageableWithSort);
                    }
                    log.info("Fallback réussi");
                } catch (Exception e2) {
                    log.error("Échec du fallback: {}", e2.getMessage());
                    pageConteneurs = Page.empty(pageable);
                }
                
            } catch (Exception e) {
                log.warn("Erreur avec la requête principale, tentative de fallback: {}", e.getMessage());
                log.error("Stack trace complet:", e);
                
                try {
                    if (roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DOUANE && !isFiltered) {
                        pageConteneurs = conteneurAffectationRepository.findAll(pageableWithSort);
                    } else {
                   
                        pageConteneurs = conteneurAffectationRepository.findstatusByDeclarant(
                            codeDeclarantPourRequetes, pageableWithSort);
                    }
                    log.info("Fallback réussi");
                } catch (Exception e2) {
                    log.error("Échec du fallback: {}", e2.getMessage());
                    pageConteneurs = Page.empty(pageable);
                }
            }

            // SÉCURITÉ SUPPLÉMENTAIRE POUR LES DÉCLARANTS
            if (roleUtilisateur == EnumRole.LIVREUR && codeDeclarantPourRequetes == null) {
                log.error("SÉCURITÉ : Déclarant sans code déclarant, retour vide");
                pageConteneurs = Page.empty(pageable);
            }

            // Conversion en DTO
            List<ConteneurAffectationDto> conteneurDtos = new ArrayList<>();
            int conversionErrors = 0;
            
            for (ConteneurAffectation conteneur : pageConteneurs.getContent()) {
                try {
                    ConteneurAffectationDto dto = Mapper.toConteneurAffectationDto(conteneur);
                    if (dto != null) {
                        conteneurDtos.add(dto);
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

            // Création du résultat paginé
            PageDataDto<ConteneurAffectationDto> pageData = new PageDataDto<>();
            pageData.setData(conteneurDtos);
            pageData.getPage().setPageNumber(page);
            pageData.getPage().setSize(size);
            pageData.getPage().setTotalElements(pageConteneurs.getTotalElements());
            pageData.getPage().setTotalPages(pageConteneurs.getTotalPages());

            // Métadonnées de contexte
            log.info("Contexte de recherche: Rôle={}, Filtré={}, Code utilisé={}", 
                    roleUtilisateur, isFiltered, codeDeclarantPourRequetes);

            log.info("✅ FINAL : Trouvé {} conteneurs  sur {} au total (page {}/{})",
                conteneurDtos.size(), 
                pageConteneurs.getTotalElements(),
                page + 1,
                pageConteneurs.getTotalPages());

            return pageData;

        } catch (Exception e) {
            log.error("Erreur critique lors de la recherche de conteneurs ", e);
            throw new RuntimeException("Erreur lors de la recherche de conteneurs  " + e.getMessage(), e);
        }
    }
    @Override
    public PageDataDto<ConteneurAffectationDto> rechercherConteneursSortisAvecDetails(
            String codeDeclarant,
            Date dateDebut,
            Date dateFin,
            String searchTerm,
            int page,
            int size) {

        try {
            log.info("=== RECHERCHE CONTENEURS SORTIS AVEC DÉTAILS ===");
            log.info("Filtres - Code: {}, Dates: {} à {}, Recherche: {}",
                codeDeclarant, dateDebut, dateFin, searchTerm);

            // Conversion des dates en String
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            String dateDebutStr = dateDebut != null ? dateFormat.format(dateDebut) : null;
            String dateFinStr = dateFin != null ? dateFormat.format(dateFin) : null;
            
            // Nettoyer le terme de recherche
            String cleanSearchTerm = (searchTerm != null && !searchTerm.trim().isEmpty()) 
                ? searchTerm.trim() : null;

            // CRÉER PAGEABLE
            Pageable pageable = PageRequest.of(page, size);
            
            Page<ConteneurAffectation> pageConteneurs = Page.empty(pageable);
            
            try {
                
                if (cleanSearchTerm != null) {
                    pageConteneurs = conteneurAffectationRepository.findConteneursSortiesAvecRechercheGlobale(
                        cleanSearchTerm.toLowerCase(), 
                        codeDeclarant, 
                        dateDebutStr, 
                        dateFinStr, 
                        pageable);
                } else if (dateDebutStr != null && dateFinStr != null) {
                    pageConteneurs = conteneurAffectationRepository.findConteneursSortiesAvecDates(
                        codeDeclarant, 
                        dateDebutStr, 
                        dateFinStr, 
                        pageable);
                } else if (codeDeclarant != null) {
                    pageConteneurs = conteneurAffectationRepository.findConteneursSortiesParCode(
                        codeDeclarant, 
                        pageable);
                } else {
                    pageConteneurs = conteneurAffectationRepository.findAllSorties(
                        PageRequest.of(page, size, Sort.by("dateSortie").descending()));
                }
            } catch (Exception e) {
                log.warn("Erreur avec les requêtes principales: {}", e.getMessage());
                pageConteneurs = conteneurAffectationRepository.findAllSorties(
                    PageRequest.of(page, size, Sort.by("dateSortie").descending()));
            }

            // CONVERSION EN DTO 
            List<ConteneurAffectationDto> conteneurDtos = new ArrayList<>();
            pageConteneurs.getContent().forEach(conteneur -> {
                try {
                    // Conversion manuelle sans Mapper
                    ConteneurAffectationDto dto = new ConteneurAffectationDto();
                    dto.setUuid(conteneur.getUuid());
                    dto.setNumero(conteneur.getNumero());
                    dto.setReference(conteneur.getReference());
                    dto.setNomcompletDriver(conteneur.getNomcompletDriver());
                    dto.setPhoneDriver(conteneur.getPhoneDriver());
                    dto.setPermitDriver(conteneur.getPermitDriver());
                    dto.setDestination(conteneur.getDestination());
                    dto.setImmarticulation(conteneur.getImmarticulation());
                    dto.setCommune(conteneur.getCommune());
                    dto.setStatus(conteneur.isStatus());
                    
                    
                    conteneurDtos.add(dto);
                } catch (Exception e) {
                    log.warn("Erreur lors de la conversion du conteneur ID: {}", conteneur.getUuid());
                }
            });

            // Création du résultat paginé
            PageDataDto<ConteneurAffectationDto> pageData = new PageDataDto<>();
            pageData.setData(conteneurDtos);
            pageData.getPage().setPageNumber(page);
            pageData.getPage().setSize(size);
            pageData.getPage().setTotalElements(pageConteneurs.getTotalElements());
            pageData.getPage().setTotalPages(pageConteneurs.getTotalPages());

            log.info("Trouvé {} conteneurs sortis sur {} au total",
                conteneurDtos.size(), pageConteneurs.getTotalElements());

            return pageData;

        } catch (Exception e) {
            log.error("Erreur lors de la recherche de conteneurs sortis avec détails", e);
            throw new RuntimeException("Erreur lors de la recherche de conteneurs sortis avec détails", e);
        }
    }
    @Override
    public Map<String, Object> getStatistiquesConteneursExactes() {
        try {
            //AJOUT DE LA GESTION DES RÔLES 
            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);
            
            log.info("Utilisateur: {} - Rôle: {}", utilisateurCourant.getUsername(), roleUtilisateur);

            //GESTION DU CODE DÉCLARANT SELON LE RÔLE 
            String codeDeclarantPourRequetes = null;
            boolean isFiltered = false;
            
            switch (roleUtilisateur) {
                case DG, DGA , CHEF_BUREAU_PARC , DIS :
                    // Le DG peut voir globalement (pas de filtre par défaut)
                    log.info("DG - Vue globale de tous les conteneurs");
                    isFiltered = false;
                    break;
                    
                case LIVREUR:
                    // Le déclarant ne voit que ses propres données
                    if (utilisateurCourant.getCodeDeclarant() != null) {
                        codeDeclarantPourRequetes = utilisateurCourant.getCodeDeclarant();
                    } else if (utilisateurCourant.getDeclarant() != null) {
                        codeDeclarantPourRequetes = utilisateurCourant.getDeclarant().getCodeDeclarant();
                    } else {
                        throw new RuntimeException("Utilisateur déclarant sans code déclarant associé");
                    }
                    log.info("LIVREUR - Accès restreint au code: {}", codeDeclarantPourRequetes);
                    isFiltered = true;
                    break;
                    
                case DOUANE:
                    // Le douanier voit tous les conteneurs validés (sortis)
                    log.info("DOUANE - Vue de tous les conteneurs sortis");
                    isFiltered = false;
                    break;
                    
                case CHEF_LIVREUR:
                    // Le chef livreur a les mêmes fonctions que le douanier
                    log.info("CHEF_LIVREUR - Vue de tous les conteneurs sortis (même fonction que DOUANE)");
                    isFiltered = false;
                    break;
                    
                default:
                    throw new RuntimeException("Rôle non supporté pour les statistiques: " + roleUtilisateur);
            }

            
            Long totalConteneurs;
            Long conteneursSortis;  
            Long conteneursEnAttente;
            
            // Variables pour les types de conteneurs
            Long conteneurs20Pieds = 0L;
            Long conteneurs40Pieds = 0L;
            Long conteneursAutresTypes = 0L;

            if (roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DGA || roleUtilisateur == EnumRole.CHEF_BUREAU_PARC || roleUtilisateur == EnumRole.DIS || roleUtilisateur == EnumRole.CHEF_LIVREUR && !isFiltered) {
                //DG - VUE GLOBALE 
                log.info("Calcul global pour DG");
                totalConteneurs = conteneurAffectationRepository.counttous();
                conteneursSortis = conteneurAffectationRepository.countConteneursEnSortieGlobal();
                conteneursEnAttente = conteneurAffectationRepository.countConteneursEnAttenteGlobal();
                
                // Calcul des types pour DG (vue globale)
                Map<String, Long> typesGlobal = calculerTypesConteneursSortis(null);
                conteneurs20Pieds = typesGlobal.get("type20");
                conteneurs40Pieds = typesGlobal.get("type40");
                conteneursAutresTypes = typesGlobal.get("autres");
                
            } else if (roleUtilisateur == EnumRole.LIVREUR && codeDeclarantPourRequetes != null) {
                //LIVREUR - VUE FILTRÉE PAR SON CODE
                log.info("Calcul filtré pour LIVREUR: {}", codeDeclarantPourRequetes);
                
                totalConteneurs = conteneurAffectationRepository.countConteneursParCode(codeDeclarantPourRequetes);
                conteneursSortis = conteneurAffectationRepository.countConteneursSortisParCode(codeDeclarantPourRequetes);
                conteneursEnAttente = conteneurAffectationRepository.countConteneursEnAttenteByDeclarant(codeDeclarantPourRequetes);
                
                // Calcul des types pour LIVREUR (filtré)
                Map<String, Long> typesDeclarant = calculerTypesConteneursSortis(codeDeclarantPourRequetes);
                conteneurs20Pieds = typesDeclarant.get("type20");
                conteneurs40Pieds = typesDeclarant.get("type40");
                conteneursAutresTypes = typesDeclarant.get("autres");
                
            } else {
                //DOUANE, CHEF_LIVREUR OU AUTRES - VUE GLOBALE DES CONTENEURS SORTIS
                log.info("Calcul global pour {} (même logique que DOUANE)", roleUtilisateur);
                totalConteneurs = conteneurAffectationRepository.counttous();
                conteneursSortis = conteneurAffectationRepository.countConteneursEnSortieGlobal();
                conteneursEnAttente = conteneurAffectationRepository.countConteneursEnAttenteGlobal();
                
                // Calcul des types pour DOUANE/CHEF_LIVREUR (vue globale)
                Map<String, Long> typesDouane = calculerTypesConteneursSortis(null);
                conteneurs20Pieds = typesDouane.get("type20");
                conteneurs40Pieds = typesDouane.get("type40");
                conteneursAutresTypes = typesDouane.get("autres");
            }

            
            Map<String, Object> statistiques = new HashMap<>();
            statistiques.put("totalConteneurs", totalConteneurs);
            statistiques.put("conteneursSortis", conteneursSortis);
            statistiques.put("conteneursEnAttente", conteneursEnAttente);
            
            // Ajout des types de conteneurs
            statistiques.put("conteneurs20Pieds", conteneurs20Pieds);
            statistiques.put("conteneurs40Pieds", conteneurs40Pieds);
            statistiques.put("conteneursAutresTypes", conteneursAutresTypes);

            double pourcentage = totalConteneurs > 0
                    ? Math.round((conteneursSortis.doubleValue() / totalConteneurs.doubleValue()) * 100.0 * 100.0) / 100.0
                    : 0.0;
            statistiques.put("pourcentageSortie", pourcentage);

            // AJOUT DES MÉTADONNÉES DE CONTEXTE 
            statistiques.put("roleUtilisateur", roleUtilisateur.toString());
            statistiques.put("codeDeclarantEffectif", codeDeclarantPourRequetes);
            statistiques.put("isFiltered", isFiltered);
            
            // Titre contextuel selon le rôle
            String titreContexte = "";
            String messageContextuel = "";
            
            switch (roleUtilisateur) {
                case DG:
                case DGA:
                case CHEF_BUREAU_PARC:
                case DIS:
                    titreContexte = "Statistiques DG - Vue Globale";
                    messageContextuel = "Vue d'ensemble de tous les déclarants";
                    break;
                case LIVREUR:
                    titreContexte = "Statistiques Déclarant";
                    messageContextuel = "Vos conteneurs et statistiques";
                    break;
                case DOUANE:
                    titreContexte = "Statistiques Douane";
                    messageContextuel = "Conteneurs validés pour sortie";
                    break;
                case CHEF_LIVREUR:
                    titreContexte = "Statistiques Chef Livreur";
                    messageContextuel = "Conteneurs validés pour livraison";
                    break;
            }
            
            statistiques.put("titreContexte", titreContexte);
            statistiques.put("messageContextuel", messageContextuel);

            log.info("Statistiques exactes calculées avec rôle {} et types de conteneurs: {}", 
                     roleUtilisateur, statistiques);
            return statistiques;

        } catch (Exception e) {
            log.error("Erreur lors du calcul des statistiques exactes", e);

           
            try {
                // Récupérer le rôle même en cas d'erreur pour le fallback
                Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
                EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);
                String codeDeclarantPourRequetes = null;
                
                if (roleUtilisateur == EnumRole.LIVREUR) {
                    if (utilisateurCourant.getCodeDeclarant() != null) {
                        codeDeclarantPourRequetes = utilisateurCourant.getCodeDeclarant();
                    } else if (utilisateurCourant.getDeclarant() != null) {
                        codeDeclarantPourRequetes = utilisateurCourant.getDeclarant().getCodeDeclarant();
                    }
                }
                
                List<ConteneurAffectation> tousLesRdv;
                
                if (roleUtilisateur == EnumRole.LIVREUR && codeDeclarantPourRequetes != null) {
                    //FALLBACK FILTRÉ POUR LIVREUR
                    log.info("Fallback filtré pour LIVREUR: {}", codeDeclarantPourRequetes);
                    tousLesRdv = conteneurAffectationRepository.findByDeclarant(codeDeclarantPourRequetes);
                } else {
                    // FALLBACK GLOBAL POUR DG, DOUANE ET CHEF_LIVREUR
                    log.info("Fallback global pour {}", roleUtilisateur);
                    tousLesRdv = conteneurAffectationRepository.findAll();
                }

                
                long totalConteneurs = 0;
                long conteneursSortis = 0;
                long conteneursEnAttente = 0;
                
                // Compteurs pour les types dans le fallback
                long conteneurs20Pieds = 0;
                long conteneurs40Pieds = 0;
                long conteneursAutresTypes = 0;

                for (ConteneurAffectation rdv : tousLesRdv) {
                    if (rdv.getDetailAffectationConteneurs() != null) {
                        for (DetailAffectationConteneur detail : rdv.getDetailAffectationConteneurs()) {
                            totalConteneurs++;

                            if (rdv.isStatus()) { // RDV sorti
                                conteneursSortis++;
                                
                                // COMPTER LES TYPES SEULEMENT POUR LES SORTIS
                                String typeConteneur = detail.getTypeConteneur();
                                if (typeConteneur != null) {
                                    String typeUpper = typeConteneur.toUpperCase().trim();
                                    if (typeUpper.startsWith("20") || typeUpper.contains("20")) {
                                        conteneurs20Pieds++;
                                    } else if (typeUpper.startsWith("40") || typeUpper.contains("40")) {
                                        conteneurs40Pieds++;
                                    } else {
                                        conteneursAutresTypes++;
                                    }
                                } else {
                                    conteneursAutresTypes++;
                                }
                            } else { // RDV en attente
                                conteneursEnAttente++;
                                // NE PAS compter les types pour les conteneurs en attente
                            }
                        }
                    }
                }

                Map<String, Object> statistiques = new HashMap<>();
                statistiques.put("totalConteneurs", totalConteneurs);
                statistiques.put("conteneursSortis", conteneursSortis);
                statistiques.put("conteneursEnAttente", conteneursEnAttente);
                
                // Types dans le fallback
                statistiques.put("conteneurs20Pieds", conteneurs20Pieds);
                statistiques.put("conteneurs40Pieds", conteneurs40Pieds);
                statistiques.put("conteneursAutresTypes", conteneursAutresTypes);

                double pourcentage = totalConteneurs > 0
                        ? Math.round((conteneursSortis / (double) totalConteneurs) * 100.0 * 100.0) / 100.0
                        : 0.0;
                statistiques.put("pourcentageSortie", pourcentage);

                // AJOUT DU CONTEXTE MÊME DANS LE FALLBACK
                statistiques.put("roleUtilisateur", roleUtilisateur.toString());
                statistiques.put("codeDeclarantEffectif", codeDeclarantPourRequetes);
                statistiques.put("isFiltered", roleUtilisateur == EnumRole.LIVREUR);
                statistiques.put("fallbackMode", true);

                log.info("Fallback avec types de conteneurs calculés pour {}: 20={}, 40={}, autres={}", 
                         roleUtilisateur, conteneurs20Pieds, conteneurs40Pieds, conteneursAutresTypes);
                
                return statistiques;

            } catch (Exception fallbackError) {
                log.error("Erreur dans le fallback", fallbackError);

                // FALLBACK FINAL
                Map<String, Object> statistiques = new HashMap<>();
                statistiques.put("totalConteneurs", 0);
                statistiques.put("conteneursSortis", 0);
                statistiques.put("conteneursEnAttente", 0);
                statistiques.put("conteneurs20Pieds", 0);
                statistiques.put("conteneurs40Pieds", 0);
                statistiques.put("conteneursAutresTypes", 0);
                statistiques.put("pourcentageSortie", 0.0);
                statistiques.put("errorMode", true);

                return statistiques;
            }
        }
    }

    // ✅ NOUVELLE MÉTHODE UTILITAIRE pour calculer les types
    private Map<String, Long> calculerTypesConteneursSortis(String codeDeclarant) {
        Map<String, Long> resultat = new HashMap<>();
        Long type20 = 0L;
        Long type40 = 0L;
        Long autres = 0L;

        try {
            if (codeDeclarant != null) {
                // Filtré par déclarant - SEULEMENT LES SORTIS
                type20 = conteneurAffectationRepository.countConteneurs20PiedsSortisParDeclarant(codeDeclarant);
                type40 = conteneurAffectationRepository.countConteneurs40PiedsSortisParDeclarant(codeDeclarant);
                autres = conteneurAffectationRepository.countConteneursAutresTypesSortisParDeclarant(codeDeclarant);
                
                log.info("Types SORTIS pour déclarant {}: 20 pieds={}, 40 pieds={}, autres={}", 
                         codeDeclarant, type20, type40, autres);
            } else {
                // Vue globale - SEULEMENT LES SORTIS
                type20 = conteneurAffectationRepository.countConteneurs20PiedsSortis();
                type40 = conteneurAffectationRepository.countConteneurs40PiedsSortis();
                autres = conteneurAffectationRepository.countConteneursAutresTypesSortis();
                
                log.info("Types SORTIS global: 20 pieds={}, 40 pieds={}, autres={}", type20, type40, autres);
            }

        } catch (Exception e) {
            log.error("Erreur lors du calcul des types de conteneurs sortis", e);
            
            // Fallback en comptant manuellement
            List<ConteneurAffectation> rdvs;
            
            if (codeDeclarant != null) {
                rdvs = conteneurAffectationRepository.findByDeclarant(codeDeclarant);
            } else {
                rdvs = conteneurAffectationRepository.findAll();
            }

            for (ConteneurAffectation rdv : rdvs) {
                // SEULEMENT LES RDV SORTIS (status = true)
                if (rdv.isStatus() && rdv.getDetailAffectationConteneurs() != null) {
                    for (DetailAffectationConteneur detail : rdv.getDetailAffectationConteneurs()) {
                        String typeConteneur = detail.getTypeConteneur();

                        if (typeConteneur != null) {
                            String typeUpper = typeConteneur.toUpperCase().trim();

                            if (typeUpper.startsWith("20") || typeUpper.contains("20")) {
                                type20++;
                            } else if (typeUpper.startsWith("40") || typeUpper.contains("40")) {
                                type40++;
                            } else {
                                autres++;
                            }
                        } else {
                            autres++;
                        }
                    }
                }
            }
            
            log.info("Fallback - Types SORTIS calculés: 20 pieds={}, 40 pieds={}, autres={}", type20, type40, autres);
        }

        resultat.put("type20", type20);
        resultat.put("type40", type40);
        resultat.put("autres", autres);

        return resultat;
    }
    @Override
    @Cacheable(value = "evolution", keyGenerator = "userAwareCacheKeyGenerator")
    public List<EvolutionJournaliereDto> getEvolutionJournaliereData(String codeDeclarantFiltre, int nombreJours) {
        List<EvolutionJournaliereDto> evolution = new ArrayList<>();
        
        // Récupérer l'utilisateur courant et déterminer le contexte
        Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
        EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);
        
        // Déterminer le code déclarant pour les requêtes 
        String codeDeclarantPourRequetes = null;
        boolean isFiltered = false;
        
        switch (roleUtilisateur) {
            case DG,DGA,CHEF_BUREAU_PARC,DIS,CHEF_LIVREUR:
                // Le DG peut voir globalement ou filtrer par déclarant
                if (codeDeclarantFiltre != null && !codeDeclarantFiltre.isEmpty()) {
                    codeDeclarantPourRequetes = codeDeclarantFiltre;
                    isFiltered = true;
                }
                break;
                
            case LIVREUR:
                // Le déclarant ne voit que ses propres données
                if (utilisateurCourant.getCodeDeclarant() != null) {
                    codeDeclarantPourRequetes = utilisateurCourant.getCodeDeclarant();
                } else if (utilisateurCourant.getDeclarant() != null) {
                    codeDeclarantPourRequetes = utilisateurCourant.getDeclarant().getCodeDeclarant();
                } else {
                    throw new RuntimeException("Utilisateur déclarant sans code déclarant associé");
                }
                break;
                
            case DOUANE:
                // Le douanier voit tous les conteneurs validés
                break;
                
            default:
                throw new RuntimeException("Rôle non supporté: " + roleUtilisateur);
        }
        
        // Calculer les X derniers jours
        Date aujourdhui = new Date();
        Calendar calendar = Calendar.getInstance();
        
        for (int i = nombreJours - 1; i >= 0; i--) {
            calendar.setTime(aujourdhui);
            calendar.add(Calendar.DAY_OF_MONTH, -i);
            Date jour = calendar.getTime();
            
            // Début et fin du jour
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            Date debutJour = calendar.getTime();
            
            calendar.add(Calendar.DAY_OF_MONTH, 1);
            calendar.add(Calendar.MILLISECOND, -1);
            Date finJour = calendar.getTime();
            
            // Calculer les statistiques 
            Long conteneursSortis;
            
            if (roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DGA || roleUtilisateur == EnumRole.DIS || roleUtilisateur == EnumRole.CHEF_BUREAU_PARC || roleUtilisateur == EnumRole.CHEF_LIVREUR && !isFiltered) {
                // Vue globale pour le DG 
                conteneursSortis = conteneurAffectationRepository.countConteneursSortiesByDateGlobal(jour);
            } else {
                // Vue filtrée ou spécifique 
                conteneursSortis = conteneurAffectationRepository.countConteneursSortiesByDate(jour, codeDeclarantPourRequetes);
            }
            
            // Calculer aussi le nombre de colis (détails des conteneurs)
            Long colisTotal = calculerColisParJour(jour, codeDeclarantPourRequetes, roleUtilisateur, isFiltered);
            
            // Créer l'objet d'évolution
            EvolutionJournaliereDto evoJour = new EvolutionJournaliereDto();
            evoJour.setDate(jour);
            evoJour.setDateFormatee(jour.toInstant().toString().substring(0, 10)); // YYYY-MM-DD
            evoJour.setConteneursSortis(conteneursSortis.intValue());
            evoJour.setColisTotal(colisTotal.intValue());
            
            // Calculer le nom du jour en français
            String[] joursF = {"Dimanche", "Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi"};
            calendar.setTime(jour);
            String nomJour = joursF[calendar.get(Calendar.DAY_OF_WEEK) - 1];
            evoJour.setNomJour(nomJour);
            
            evolution.add(evoJour);
            
            log.info("Jour {}: {} conteneurs, {} colis", 
                    evoJour.getDateFormatee(), 
                    evoJour.getConteneursSortis(), 
                    evoJour.getColisTotal());
        }
        
        return evolution;
    }
    private Long calculerColisParJour(Date jour, String codeDeclarantPourRequetes, EnumRole roleUtilisateur, boolean isFiltered) {
        try {
            
            if (roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DGA || roleUtilisateur == EnumRole.DIS || roleUtilisateur == EnumRole.CHEF_BUREAU_PARC || roleUtilisateur == EnumRole.CHEF_LIVREUR  && !isFiltered) {
                // Pour la vue globale DG, compter tous les détails de conteneurs sortis ce jour
                return conteneurAffectationRepository.countDetailConteneursParJourGlobal(jour);
            } else {
                // Pour les vues filtrées, compter les détails pour ce déclarant
                return conteneurAffectationRepository.countDetailConteneursParJour(jour, codeDeclarantPourRequetes);
            }
        } catch (Exception e) {
            log.warn("Erreur calcul colis pour le jour {}: {}", jour, e.getMessage());
            // En cas d'erreur, estimer basé sur une moyenne
            Long conteneurs;
            if (roleUtilisateur == EnumRole.DG && !isFiltered) {
                conteneurs = conteneurAffectationRepository.countConteneursSortiesByDateGlobal(jour);
            } else {
                conteneurs = conteneurAffectationRepository.countConteneursSortiesByDate(jour, codeDeclarantPourRequetes);
            }
            return conteneurs * 3; // Estimation : 3 colis par conteneur en moyenne
        }
    }
    @Override
    @Cacheable(value = "evolution", keyGenerator = "userAwareCacheKeyGenerator")
    public List<EvolutionJournaliereDto> getEvolutionPeriodeData(Date dateDebut, Date dateFin, String codeDeclarantFiltre) {
        List<EvolutionJournaliereDto> evolution = new ArrayList<>();
        
        //Récupérer l'utilisateur courant 
        Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
        EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);
        
        //Déterminer le code déclarant pour les requêtes 
        String codeDeclarantPourRequetes = null;
        boolean isFiltered = false;
        
        switch (roleUtilisateur) {
            case DG:
                case DGA:
                case CHEF_BUREAU_PARC:
                case DIS:
                case CHEF_LIVREUR :
                if (codeDeclarantFiltre != null && !codeDeclarantFiltre.isEmpty()) {
                    codeDeclarantPourRequetes = codeDeclarantFiltre;
                    isFiltered = true;
                }
                break;
                
            case LIVREUR:
                if (utilisateurCourant.getCodeDeclarant() != null) {
                    codeDeclarantPourRequetes = utilisateurCourant.getCodeDeclarant();
                } else if (utilisateurCourant.getDeclarant() != null) {
                    codeDeclarantPourRequetes = utilisateurCourant.getDeclarant().getCodeDeclarant();
                } else {
                    throw new RuntimeException("Utilisateur déclarant sans code déclarant associé");
                }
                break;
                
            case DOUANE:
                break;
                
            default:
                throw new RuntimeException("Rôle non supporté: " + roleUtilisateur);
        }
        
        log.info("Génération évolution période - Rôle: {}, Code déclarant: {}, Filtré: {}", 
                 roleUtilisateur, codeDeclarantPourRequetes, isFiltered);
        
        //Générer l'évolution jour par jour sur la période
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(dateDebut);
        
        while (!calendar.getTime().after(dateFin)) {
            Date jour = calendar.getTime();
            
            try {
                Long conteneursSortis;
                
                if (roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.DGA || roleUtilisateur == EnumRole.DIS || roleUtilisateur == EnumRole.CHEF_BUREAU_PARC || roleUtilisateur == EnumRole.CHEF_LIVREUR  && !isFiltered) {
                    // Vue globale pour le DG 
                    conteneursSortis = conteneurAffectationRepository.countConteneursSortiesByDateGlobal(jour);
                } else {
                    
                    conteneursSortis = calculerConteneursParDeclarant(jour, codeDeclarantPourRequetes);
                }
                
                
                Long colisTotal = calculerColisParJour(jour, codeDeclarantPourRequetes, roleUtilisateur, isFiltered);
                
                //  l'objet d'évolution avec votre DTO existant
                EvolutionJournaliereDto evoJour = new EvolutionJournaliereDto();
                evoJour.setDate(jour);
                evoJour.setDateFormatee(formatDateForAPI(jour));
                evoJour.setConteneursSortis(conteneursSortis != null ? conteneursSortis.intValue() : 0);
                evoJour.setColisTotal(colisTotal != null ? colisTotal.intValue() : 0);
                
                // Calcule le nom du jour en français 
                String[] joursF = {"Dimanche", "Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi"};
                Calendar calTemp = Calendar.getInstance();
                calTemp.setTime(jour);
                String nomJour = joursF[calTemp.get(Calendar.DAY_OF_WEEK) - 1];
                evoJour.setNomJour(nomJour);
                
                evolution.add(evoJour);
                
                //Log seulement si activité détectée
                if (conteneursSortis > 0 || colisTotal > 0) {
                    log.info("Jour {}: {} conteneurs, {} colis", 
                            evoJour.getDateFormatee(), 
                            evoJour.getConteneursSortis(), 
                            evoJour.getColisTotal());
                }
                
            } catch (Exception e) {
                log.warn(" Erreur pour le jour {}: {}", formatDateForAPI(jour), e.getMessage());
                
                // Ajouter un jour avec des zéros en cas d'erreur
                EvolutionJournaliereDto evoJour = createEmptyEvolutionDay(jour);
                evolution.add(evoJour);
            }
            
            //Passer au jour suivant
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }
        
        log.info("Évolution période générée: {} jours traités", evolution.size());
        return evolution;
    }
    private Long calculerConteneursParDeclarant(Date jour, String codeDeclarant) {
        try {
            
           
           
            return conteneurAffectationRepository.countDetailConteneursParJour(jour, codeDeclarant);
            
            
            
        } catch (Exception e) {
            log.warn("⚠️ Erreur calcul conteneurs pour déclarant {}: {}", codeDeclarant, e.getMessage());
            return 0L;
        }
    }
    private EvolutionJournaliereDto createEmptyEvolutionDay(Date jour) {
        EvolutionJournaliereDto evoJour = new EvolutionJournaliereDto();
        evoJour.setDate(jour);
        evoJour.setDateFormatee(formatDateForAPI(jour));
        evoJour.setConteneursSortis(0);
        evoJour.setColisTotal(0);
        
        String[] joursF = {"Dimanche", "Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi"};
        Calendar calTemp = Calendar.getInstance();
        calTemp.setTime(jour);
        String nomJour = joursF[calTemp.get(Calendar.DAY_OF_WEEK) - 1];
        evoJour.setNomJour(nomJour);
        
        return evoJour;
    }
    private String formatDateForAPI(Date date) {
        return date.toInstant().toString().substring(0, 10); // YYYY-MM-DD
    }
    
    //par destination affichage
    @Override
    public List<Map<String, Object>> getStatistiquesParDestination() {
        try {
            List<Object[]> resultats = conteneurAffectationRepository.countConteneursParDestination();
            List<Map<String, Object>> statistiques = new ArrayList<>();
            
            for (Object[] resultat : resultats) {
                Map<String, Object> stat = new HashMap<>();
                stat.put("destination", resultat[0] != null ? resultat[0].toString() : "Destination Non Spécifiée");
                stat.put("nombreConteneurs", resultat[1] != null ? ((Number) resultat[1]).longValue() : 0L);
                statistiques.add(stat);
            }
            
            return statistiques;
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération des statistiques par destination: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    @Override
    public List<Map<String, Object>> getStatistiquesParDestinationPeriode(Date dateDebut, Date dateFin) {
        try {
            List<Object[]> resultats = conteneurAffectationRepository
                .countConteneursParDestinationPeriode(dateDebut, dateFin);
            List<Map<String, Object>> statistiques = new ArrayList<>();
            
            for (Object[] resultat : resultats) {
                Map<String, Object> stat = new HashMap<>();
                stat.put("destination", resultat[0] != null ? resultat[0].toString() : "Destination Non Spécifiée");
                stat.put("nombreConteneurs", resultat[1] != null ? ((Number) resultat[1]).longValue() : 0L);
                statistiques.add(stat);
            }
            
            return statistiques;
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération des statistiques par destination pour la période: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    @Override
    public List<Map<String, Object>> getStatistiquesParDestinationDeclarant(String codeDeclarant) {
        try {
            List<Object[]> resultats = conteneurAffectationRepository
                .countConteneursParDestinationDeclarant(codeDeclarant);
            List<Map<String, Object>> statistiques = new ArrayList<>();
            
            for (Object[] resultat : resultats) {
                Map<String, Object> stat = new HashMap<>();
                stat.put("destination", resultat[0] != null ? resultat[0].toString() : "Destination Non Spécifiée");
                stat.put("nombreConteneurs", resultat[1] != null ? ((Number) resultat[1]).longValue() : 0L);
                statistiques.add(stat);
            }
            
            return statistiques;
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération des statistiques par destination pour le déclarant: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    @Override
    public List<Map<String, Object>> getStatistiquesCompletesParDestination() {
        try {
            List<Object[]> resultats = conteneurAffectationRepository.getStatistiquesCompletesPardestination();
            List<Map<String, Object>> statistiques = new ArrayList<>();
            
            for (Object[] resultat : resultats) {
                Map<String, Object> stat = new HashMap<>();
                stat.put("destination", resultat[0] != null ? resultat[0].toString() : "Destination Non Spécifiée");
                stat.put("total", resultat[1] != null ? ((Number) resultat[1]).longValue() : 0L);
                stat.put("sortis", resultat[2] != null ? ((Number) resultat[2]).longValue() : 0L);
                stat.put("enAttente", resultat[3] != null ? ((Number) resultat[3]).longValue() : 0L);
                
                // Calcul du taux de sortie
                Long total = (Long) stat.get("total");
                Long sortis = (Long) stat.get("sortis");
                Double tauxSortie = total > 0 ? (sortis.doubleValue() / total.doubleValue()) * 100 : 0.0;
                stat.put("tauxSortie", Math.round(tauxSortie * 100.0) / 100.0);
                
                statistiques.add(stat);
            }
            
            return statistiques;
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération des statistiques complètes par destination: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Évolution simplifiée qui évite les erreurs de fonction DATE
    @Override
    public List<Map<String, Object>> getEvolutionParDestination(Date dateDebut, Date dateFin) {
        try {
            List<Object[]> resultats = conteneurAffectationRepository
                .getEvolutionParDestination(dateDebut, dateFin);
            
            // Regrouper par destination et par jour (manuellement)
            Map<String, Map<String, Long>> evolutionParDestination = new LinkedHashMap<>();
            
            for (Object[] resultat : resultats) {
                String destination = resultat[0] != null ? resultat[0].toString() : "Destination Non Spécifiée";
                Date dateSortie = (Date) resultat[1];
                Long nombre = resultat[2] != null ? ((Number) resultat[2]).longValue() : 0L;
                
                // Convertir la date en chaîne (YYYY-MM-DD)
                String jourKey = formatDateForGrouping(dateSortie);
                
                evolutionParDestination.computeIfAbsent(destination, k -> new LinkedHashMap<>());
                
                // Additionner les conteneurs du même jour
                evolutionParDestination.get(destination).merge(jourKey, nombre, Long::sum);
            }
            
            // Convertir en format pour graphique
            List<Map<String, Object>> evolution = new ArrayList<>();
            for (Map.Entry<String, Map<String, Long>> destEntry : evolutionParDestination.entrySet()) {
                Map<String, Object> serie = new HashMap<>();
                serie.put("destination", destEntry.getKey());
                
                List<Map<String, Object>> donnees = new ArrayList<>();
                for (Map.Entry<String, Long> jourEntry : destEntry.getValue().entrySet()) {
                    Map<String, Object> point = new HashMap<>();
                    point.put("jour", jourEntry.getKey());
                    point.put("nombre", jourEntry.getValue());
                    donnees.add(point);
                }
                
                serie.put("donnees", donnees);
                evolution.add(serie);
            }
            
            return evolution;
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération de l'évolution par destination: " + e.getMessage());
            return new ArrayList<>();
        }
    }
 // Méthode utilitaire pour formater la date sans erreur
    private String formatDateForGrouping(Date date) {
        try {
            if (date == null) return "Date Inconnue";
            
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            
            int annee = cal.get(Calendar.YEAR);
            int mois = cal.get(Calendar.MONTH) + 1; // Calendar.MONTH commence à 0
            int jour = cal.get(Calendar.DAY_OF_MONTH);
            
            return String.format("%04d-%02d-%02d", annee, mois, jour);
        } catch (Exception e) {
            return "Date Invalide";
        }
    }
    
}

