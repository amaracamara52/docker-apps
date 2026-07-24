package schedule_parc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import schedule_parc.service.RendezVousService;
import schedule_parc.dto.RendezVousDto;
import schedule_parc.dto.PageDataDto;
import schedule_parc.dto.ConteneurAffectationDto;
import schedule_parc.dto.ListesApurementDto;
import java.util.Date;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import schedule_parc.dto.ListesApurementResponseDto;
import schedule_parc.dto.ListesApurementDto;
import schedule_parc.dto.UserInfoDto;
import schedule_parc.dto.ListesrendezvousResponseDto;
import java.util.ArrayList;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;


import schedule_parc.dto.ListesApurementResponseDto;
@RestController
@RequestMapping("/api")
@CrossOrigin("*")
public class RendezVousController {
   private static final Logger log = LoggerFactory.getLogger(RendezVousController.class);
    
    @Autowired
    private  RendezVousService rendezVousService;
	
	@GetMapping("/listeRendezVousSortie")
    public ResponseEntity<ListesrendezvousResponseDto> getListeRendezVousAvecFiltres(
            @RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "20") int size) {
				try {
            log.info("📦 GET /AlllistedesrendezvousAvecglobalefiltres - page: {}, size: {}", page, size);
            
            // Validation des paramètres
            if (page < 0) {
                log.warn(" Page négative reçue: {}, correction à 0", page);
                page = 0;
            }
            if (size <= 0 || size > 100) {
                log.warn("Taille invalide reçue: {}, correction à 20", size);
                size = 20;
            }
            
            ListesrendezvousResponseDto result =  rendezVousService.getListeRendezVousPaginee(page, size);
            
            log.info(" Listes  récupérées - {} groupes", 
                     result.getGroupes() != null ? result.getGroupes().size() : 0);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("Erreur récupération listes paginées", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorsResponse("Erreur lors de la récupération des listes "));
        }
        
       
    }
    
    /**
     * Liste avec filtres de date (pour DG/DOUANE)
     */
	
	@GetMapping("/listedesrendezvousAvecfiltresstatusSorti")
    public ResponseEntity<ListesrendezvousResponseDto> getListeRendezVousAvecFiltres(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
           @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin ) {
				try {
            log.info("📦 GET /AlllistedesrendezvousAvecglobalefiltres - page: {}, size: {}", page, size);
            
            // Validation des paramètres
            if (page < 0) {
                log.warn(" Page négative reçue: {}, correction à 0", page);
                page = 0;
            }
            if (size <= 0 || size > 100) {
                log.warn("Taille invalide reçue: {}, correction à 20", size);
                size = 20;
            }
            
            ListesrendezvousResponseDto result = rendezVousService.getListeRendezVousPaginee(page, size, dateDebut, dateFin);
            
            log.info(" Listes  récupérées - {} groupes", 
                     result.getGroupes() != null ? result.getGroupes().size() : 0);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("Erreur récupération listes paginées", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorsResponse("Erreur lors de la récupération des listes "));
        }
        
       
    }
	
    @GetMapping("/AlllistedesrendezvousAvecglobalefiltres")
    public ResponseEntity<ListesrendezvousResponseDto> getListeRendezVousglobaleAvecFiltres(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String codeDeclarant ) {
				try {
            log.info("📦 GET /AlllistedesrendezvousAvecglobalefiltres - page: {}, size: {}", page, size);
            
            // Validation des paramètres
            if (page < 0) {
                log.warn(" Page négative reçue: {}, correction à 0", page);
                page = 0;
            }
            if (size <= 0 || size > 100) {
                log.warn("Taille invalide reçue: {}, correction à 20", size);
                size = 20;
            }
            
            ListesrendezvousResponseDto result = rendezVousService.getListeglobalaRendezVousPaginee(page, size,codeDeclarant);
            
            log.info(" Listes  récupérées - {} groupes", 
                     result.getGroupes() != null ? result.getGroupes().size() : 0);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("Erreur récupération listes paginées", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorsResponse("Erreur lors de la récupération des listes "));
        }
        
       
    }
	
	 
	@GetMapping("/listesapurement")
    public ResponseEntity<ListesApurementResponseDto> getListesApurement(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            log.info("📦 GET /listesapurement - page: {}, size: {}", page, size);
            
            // Validation des paramètres
            if (page < 0) {
                log.warn(" Page négative reçue: {}, correction à 0", page);
                page = 0;
            }
            if (size <= 0 || size > 100) {
                log.warn("Taille invalide reçue: {}, correction à 20", size);
                size = 20;
            }
            
            ListesApurementResponseDto result = rendezVousService.listeApurement(page, size);
            
            log.info(" Listes apurement récupérées - {} groupes", 
                     result.getGroupes() != null ? result.getGroupes().size() : 0);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("Erreur récupération listes apurement paginées", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Erreur lors de la récupération des listes d'apurement"));
        }
    }
	/**
     * Crée une réponse d'erreur standardisée
     */
    private ListesApurementResponseDto createErrorResponse(String message) {
        ListesApurementResponseDto errorResponse = new ListesApurementResponseDto();
        // Vous pouvez ajouter des champs d'erreur si nécessaire
        // errorResponse.setError(message);
        return errorResponse;
    }
	 private ListesrendezvousResponseDto createErrorsResponse(String message) {
        ListesrendezvousResponseDto errorsResponse = new ListesrendezvousResponseDto();
        // Vous pouvez ajouter des champs d'erreur si nécessaire
        // errorResponse.setError(message);
        return errorsResponse;
    }
    
}
