package schedule_parc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import schedule_parc.dto.PageDataDto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import schedule_parc.domain.ConteneurAffectation;
import schedule_parc.dto.ConteneurAffectationDto;
import schedule_parc.service.ConteneurAffectationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.Date;
import java.util.List;
import schedule_parc.dto.TableauDeBordUniverselDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;
import schedule_parc.dto.DetailAffectationConteneurDto;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import javax.validation.constraints.Size;
import schedule_parc.dto.EvolutionJournaliereDto;
import java.util.concurrent.TimeUnit;
//Ajoutez ces imports en haut du fichier, après les autres imports existants
import schedule_parc.domain.Utilisateur;
import schedule_parc.enume.EnumRole;
import schedule_parc.service.UtilisateurService;
import schedule_parc.dto.StatistiquesDestinationDto;
import schedule_parc.serviceImpl.UtilisateurServiceImpl;
@RestController
@CrossOrigin(origins = "*")
public class ConteneurAffectationController {
	private static final Logger log = LoggerFactory.getLogger(ConteneurAffectationController.class);

    @Autowired
    private ConteneurAffectationService conteneurAffectationService;
    @Autowired
    private UtilisateurServiceImpl utilisateurService;

    @GetMapping("/conteneur/{reference}")
    public ConteneurAffectationDto getConteneur(@PathVariable String reference){
        return conteneurAffectationService.getConteneur(reference);
    }
    @GetMapping("/conteneurbydec/{uuid}")
    public ConteneurAffectationDto getConteneurByDec(@PathVariable String uuid){
        return conteneurAffectationService.getConteneurByDeclaration(uuid);
    }

    @GetMapping("/conteneur/scan/{reference}")
    public ConteneurAffectationDto getConteneurByNumero(@PathVariable String reference){
        return conteneurAffectationService.getConteneurScan(reference);
    }

    @PostMapping("/conteneur")
    public ConteneurAffectationDto addConteneur(@RequestBody ConteneurAffectationDto conteneurAffectationDto){
        return conteneurAffectationService.addConteneurAffectation(conteneurAffectationDto);
    }
    @GetMapping("/conteneur")
    public List<ConteneurAffectationDto> listeAppurement(){
        return conteneurAffectationService.listeAppurement();
    }

    @PutMapping("/conteneur/{uuid}")
    public ConteneurAffectationDto updateConteneur(@RequestBody ConteneurAffectationDto conteneurAffectationDto,@PathVariable String uuid){
        return conteneurAffectationService.updateConteneurAffectation(conteneurAffectationDto,uuid);
    }

    @DeleteMapping("/conteneur/{uuid}")
    public void deleteConteneurAffectation(@PathVariable String uuid){
        conteneurAffectationService.delete(uuid);
    }


    @GetMapping("/conteneur/constationDeSortie/{reference}")
    public ConteneurAffectationDto constationDeSortie(@PathVariable String reference){
        return conteneurAffectationService.validationSortieConteneurAffecte(reference);
    }
    @GetMapping("/conteneur/search")
    public ResponseEntity<PageDataDto<ConteneurAffectationDto>> rechercheConteneurs(
            @RequestParam(required = false) String key,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebutSortie,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFinSortie,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        PageDataDto<ConteneurAffectationDto> result = conteneurAffectationService.rechercheConteneurs(
                key, dateDebutSortie, dateFinSortie, page, size);
        
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
    @GetMapping("/appurements-sortis")
    public ResponseEntity<PageDataDto<ConteneurAffectationDto>> getAppurementsSortis(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        PageDataDto<ConteneurAffectationDto> result = 
       conteneurAffectationService.getListeAppurementSortiePagines(page, size);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
    @GetMapping("/appurements-en-attente")
    public ResponseEntity<PageDataDto<ConteneurAffectationDto>> getAppurementsEnAttente(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        PageDataDto<ConteneurAffectationDto> result = 
                conteneurAffectationService.getListeAppurementEnAttentePagines(page, size);
        
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
    
    @GetMapping("/tableau-de-bord")
    public ResponseEntity<TableauDeBordUniverselDto> getTableauDeBord(
            @RequestParam(required = false) String codeDeclarant,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        // Si la taille est trop petite, la corriger
        if (size < 1) {
            size = 10;
        }
        
        // Si la taille est trop grande, la limiter
        if (size > 100) {
            size = 100;
        }
        
        // Si la page est négative, la remettre à 0
        if (page < 0) {
            page = 0;
        }
        
        // DEBUG
        System.out.println(" Paramètres reçus - page: " + page + ", size: " + size);
        
        try {
            TableauDeBordUniverselDto tableauDeBord = conteneurAffectationService.getTableauDeBordUniversel(
                    codeDeclarant, dateDebut, dateFin, page, size);
            
            //  Si la page demandée est trop grande, renvoyer la dernière page
            if (tableauDeBord.getListeConteneursSortis() != null) {
                int totalPages = tableauDeBord.getListeConteneursSortis().getPage().getTotalPages();
                
                // Si la page demandée dépasse le nombre total de pages
                if (page >= totalPages && totalPages > 0) {
                    System.out.println("Page " + page + " trop grande, redirection vers page " + (totalPages - 1));
                    // Rappeler avec la dernière page valide
                    return getTableauDeBord(codeDeclarant, dateDebut, dateFin, totalPages - 1, size);
                }
            }
            
            return new ResponseEntity<>(tableauDeBord, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
    }
   @GetMapping("/search")
    public ResponseEntity<PageDataDto<ConteneurAffectationDto>> rechercherConteneursSortis(
        @RequestParam(required = false) String searchKey,
        @RequestParam(required = false) String codeDeclarant,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {

        try {
            log.info("=== ENDPOINT RECHERCHE CONTENEURS SORTIS ===");
            log.info("Paramètres - Recherche: '{}', Code: '{}', Dates: {} à {}, Page: {}, Size: {}", 
                    searchKey, codeDeclarant, dateDebut, dateFin, page, size);

            // Validation manuelle des paramètres
            if (searchKey != null && searchKey.length() > 100) {
                log.warn("Terme de recherche trop long: {}", searchKey.length());
                return ResponseEntity.badRequest().body(null);
            }

            if (codeDeclarant != null && codeDeclarant.length() > 50) {
                log.warn("Code déclarant trop long: {}", codeDeclarant.length());
                return ResponseEntity.badRequest().body(null);
            }

            if (page < 0) {
                log.warn("Numéro de page invalide: {}", page);
                return ResponseEntity.badRequest().body(null);
            }

            if (size < 1 || size > 100) {
                log.warn("Taille invalide: {}", size);
                return ResponseEntity.badRequest().body(null);
            }

            // Validation des dates
            if (dateDebut != null && dateFin != null && dateDebut.after(dateFin)) {
                log.warn("Date de début postérieure à la date de fin");
                return ResponseEntity.badRequest().body(null);
            }

            // Validation de la période (pas plus de 2 ans)
            if (dateDebut != null && dateFin != null) {
                long diffInMillies = Math.abs(dateFin.getTime() - dateDebut.getTime());
                long diffInDays = TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS);
                if (diffInDays > 730) { // 2 ans
                    log.warn("Période de recherche trop large: {} jours", diffInDays);
                    return ResponseEntity.badRequest().body(null);
                }
            }

            PageDataDto<ConteneurAffectationDto> response = conteneurAffectationService
                .rechercherConteneursSortis(searchKey, codeDeclarant, dateDebut, dateFin, page, size);

            if (response == null || response.getData() == null) {
                log.warn("Réponse vide du service");
                return ResponseEntity.noContent().build();
            }

            log.info("=== RECHERCHE CONTENEURS SORTIS - SUCCÈS ({} résultats sur {} total) ===",
                    response.getData().size(), response.getPage().getTotalElements());
                    
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            log.warn("Paramètres invalides: {}", e.getMessage());
            return ResponseEntity.badRequest().body(null);
                
        } catch (RuntimeException e) {
            log.error("Erreur métier dans l'endpoint de recherche", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
                
        } catch (Exception e) {
            log.error("Erreur inattendue dans l'endpoint de recherche", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
   /**
    * Recherche de conteneurs avec filtres sur liste d'apurement
    * 
    * @param searchKey Terme de recherche (optionnel)
    * @param codeDeclarant Code du déclarant (optionnel)
    * @param page Numéro de page (défaut: 0)
    * @param size Taille de la page (défaut: 20, max: 100)
    * @return PageDataDto contenant les conteneurs trouvés
    */
   @GetMapping("/recherche-pour-liste-apurement")
   public ResponseEntity<PageDataDto<ConteneurAffectationDto>> rechercherConteneursStatusSurListeApurement(
           @RequestParam(value = "searchKey", required = false) String searchKey,
           @RequestParam(value = "codeDeclarant", required = false) String codeDeclarant,
           @RequestParam(value = "page", defaultValue = "0") int page,
           @RequestParam(value = "size", defaultValue = "10") int size) {

       try {
           log.info("=== CONTROLLER: Recherche conteneurs status liste apurement ===");
           log.info("Paramètres reçus - searchKey: '{}', codeDeclarant: '{}', page: {}, size: {}", 
                   searchKey, codeDeclarant, page, size);

           // Validation des paramètres
           if (page < 0) {
               log.warn("Paramètre 'page' invalide: {}. Remis à 0.", page);
               page = 0;
           }
           
           if (size <= 0 || size > 100) {
               log.warn("Paramètre 'size' invalide: {}. Remis à 20.", size);
               size = 20;
           }

           // Appel du service
           PageDataDto<ConteneurAffectationDto> result = 
               conteneurAffectationService.rechercherConteneursstatussurlisteappurement(
                   searchKey, codeDeclarant, page, size);

           log.info("✅ CONTROLLER: Recherche réussie - {} conteneurs trouvés", 
                   result.getData() != null ? result.getData().size() : 0);

           return ResponseEntity.ok(result);

       } catch (SecurityException e) {
           log.error("❌ CONTROLLER: Erreur de sécurité - {}", e.getMessage());
           return ResponseEntity.status(HttpStatus.FORBIDDEN)
                   .body(null);
                   
       } catch (IllegalArgumentException e) {
           log.error("❌ CONTROLLER: Paramètres invalides - {}", e.getMessage());
           return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                   .body(null);
                   
       } catch (RuntimeException e) {
           log.error("❌ CONTROLLER: Erreur métier - {}", e.getMessage(), e);
           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                   .body(null);
                   
       } catch (Exception e) {
           log.error("❌ CONTROLLER: Erreur inattendue - {}", e.getMessage(), e);
           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                   .body(null);
       }
   }
    
    /**
     * Liste tous les conteneurs sortis sans filtres
     */
    @GetMapping("/all/sortie")
    public ResponseEntity<PageDataDto<ConteneurAffectationDto>> getTousLesConteneursSortis(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        try {
            log.info("=== ENDPOINT TOUS LES CONTENEURS SORTIS ===");

            PageDataDto<ConteneurAffectationDto> response = conteneurAffectationService.rechercherConteneursSortis(
                null, null, null, null, page, size);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Erreur dans l'endpoint tous conteneurs sortis", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/search-detailed")
    public ResponseEntity<PageDataDto<ConteneurAffectationDto>> rechercherAffectationsDetaillees(
        @RequestParam(required = false) String codeDeclarant,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin,
        @RequestParam(required = false) String search,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {

        try {
            log.info("=== ENDPOINT RECHERCHE AFFECTATIONS DÉTAILLÉES ===");

            // ✅ Utiliser votre service existant avec la nouvelle méthode
            PageDataDto<ConteneurAffectationDto> response = conteneurAffectationService
                .rechercherConteneursSortisAvecDetails(codeDeclarant, dateDebut, dateFin, search, page, size);

            log.info("=== RECHERCHE DÉTAILLÉE - SUCCÈS ({} résultats) ===", response.getData().size());
            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Erreur dans l'endpoint de recherche détaillée", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    @GetMapping("/details")
    public ResponseEntity<PageDataDto<ConteneurAffectationDto>> getConteneurDetails(
        @RequestParam(required = false) String codeDeclarant,
        @RequestParam(required = false) Date dateDebut,
        @RequestParam(required = false) Date dateFin,
        @RequestParam(required = false) String searchTerm,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {

        // Changez aussi le type de variable
        PageDataDto<ConteneurAffectationDto> result = conteneurAffectationService
            .rechercherConteneursSortisAvecDetails(codeDeclarant, dateDebut, dateFin, searchTerm, page, size);

        return ResponseEntity.ok(result);
    }
    
     @GetMapping("/statistiques")
    public ResponseEntity<Map<String, Object>> getStatistiques() {
        Map<String, Object> stats = conteneurAffectationService.getStatistiquesConteneursExactes();
        return ResponseEntity.ok(stats);
    }
     @PutMapping("/modifier-chauffeur")
     public ResponseEntity<ConteneurAffectationDto> modifierChauffeur(@RequestBody ConteneurAffectationDto conteneurDto) {
         try {
             log.info("=== MODIFICATION CHAUFFEUR ===");
             log.info("UUID: {}", conteneurDto.getUuid());
             log.info("Nouveau nom: {}", conteneurDto.getNomcompletDriver());
             
             ConteneurAffectationDto resultat = conteneurAffectationService.modifierChauffeur(conteneurDto);
             
             log.info("✅ Modification chauffeur réussie");
             return ResponseEntity.ok(resultat);
             
         } catch (Exception e) {
             log.error("❌ Erreur lors de la modification du chauffeur", e);
             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
         }
     }
	
     @GetMapping("/details/{numero}")
     public ResponseEntity<ConteneurAffectationDto> getConteneurDetails(@PathVariable String numero) {
         try {
             log.info("=== RÉCUPÉRATION DÉTAILS CONTENEUR ===");
             log.info("Numéro: {}", numero);
             
             ConteneurAffectationDto conteneur = conteneurAffectationService.getConteneurByNumero(numero);
             
             if (conteneur != null) {
                 log.info("✅ Conteneur trouvé");
                 return ResponseEntity.ok(conteneur);
             } else {
                 log.warn("⚠️ Conteneur non trouvé");
                 return ResponseEntity.notFound().build();
             }
             
         } catch (Exception e) {
             log.error("❌ Erreur lors de la récupération du conteneur", e);
             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
         }
     }
     @GetMapping("/evolution-journaliere")
     public ResponseEntity<List<EvolutionJournaliereDto>> getEvolutionJournaliere(
             @RequestParam(required = false) String codeDeclarant,
             @RequestParam(defaultValue = "7") int nombreJours) {
         
         try {
             log.info("=== RÉCUPÉRATION ÉVOLUTION JOURNALIÈRE ===");
             log.info("Code déclarant: {}, Nombre de jours: {}", codeDeclarant, nombreJours);
             
             List<EvolutionJournaliereDto> evolution = conteneurAffectationService.getEvolutionJournaliereData(codeDeclarant, nombreJours);
             
             log.info("✅ {} jours d'évolution récupérés", evolution.size());
             return ResponseEntity.ok(evolution);
             
         } catch (Exception e) {
             log.error("❌ Erreur récupération évolution", e);
             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
         }
     }
     
     @GetMapping("/evolution-periode")
     public ResponseEntity<List<EvolutionJournaliereDto>> getEvolutionPeriode(
             @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
             @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin,
             @RequestParam(required = false) String codeDeclarant) {
         
         try {
             log.info("=== RÉCUPÉRATION ÉVOLUTION PÉRIODE ===");
             log.info("Période: {} à {}, Code déclarant: {}", dateDebut, dateFin, codeDeclarant);
             
             // ✅ Validation des dates
             if (dateDebut.after(dateFin)) {
                 log.warn("❌ Date de début après date de fin: {} > {}", dateDebut, dateFin);
                 return ResponseEntity.badRequest().build();
             }
             
             // ✅ Utiliser votre service existant avec une logique adaptée
             List<EvolutionJournaliereDto> evolution = conteneurAffectationService.getEvolutionPeriodeData(
                 dateDebut, dateFin, codeDeclarant);
             
             log.info("✅ {} jours d'évolution sur la période récupérés", evolution.size());
             return ResponseEntity.ok(evolution);
             
         } catch (Exception e) {
             log.error("❌ Erreur récupération évolution période", e);
             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
         }
     }
     @GetMapping("/destionation/statistiques")
     public ResponseEntity<?> getStatistiquesDestinations(
             @RequestParam(required = false) String codeDeclarantFiltre,
             @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
             @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin,
             @RequestParam(defaultValue = "0") int page,
             @RequestParam(defaultValue = "10") int size) {
         
         try {
             // Validation des paramètres
             if (page < 0) page = 0;
             if (size <= 0 || size > 100) size = 10;
             
             // Vérification du rôle DG
             Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
             EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);
             
             if (roleUtilisateur != EnumRole.DG && 
            	        roleUtilisateur != EnumRole.DGA && 
            	        roleUtilisateur != EnumRole.DIS && 
            	        roleUtilisateur != EnumRole.CHEF_BUREAU_PARC){
                 return ResponseEntity.status(HttpStatus.FORBIDDEN)
                     .body(Map.of("error", "Accès non autorisé"));
             }
             
             // CORRECTION : Appel avec 5 paramètres et bon type de retour
             PageDataDto<StatistiquesDestinationDto> pageData = conteneurAffectationService.getStatistiquesDestinations(
                 codeDeclarantFiltre, dateDebut, dateFin, page, size);
             
             return ResponseEntity.ok(pageData);
             
         } catch (Exception e) {
             log.error("Erreur statistiques destinations: {}", e.getMessage(), e);
             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                 .body(Map.of("error", "Erreur serveur"));
         }
     }
 
}
