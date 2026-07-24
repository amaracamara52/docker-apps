package schedule_parc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import schedule_parc.dto.DeclarationBonCompleteDto;
import schedule_parc.dto.PageDataDto;
import schedule_parc.serviceImpl.DeclarationBonCompleteServiceImpl;

import javax.validation.Valid;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/declaration-bon")
@CrossOrigin(origins = "*")
public class DeclarationBonCompleteController {

    private static final Logger log = LoggerFactory.getLogger(DeclarationBonCompleteController.class);

    @Autowired
    private DeclarationBonCompleteServiceImpl declarationBonCompleteService;

   
    @PostMapping("/create")
    public ResponseEntity<DeclarationBonCompleteDto> creerDeclarationBonComplete(
            @Valid @RequestBody DeclarationBonCompleteDto declarationBonDto) {
        
        try {
            log.info("=== ENDPOINT CREATE DECLARATION BON COMPLETE - DÉBUT ===");
            
            // Utilisation de votre service existant
            DeclarationBonCompleteDto response = declarationBonCompleteService.creerDeclarationBonComplete(declarationBonDto);

            log.info("=== ENDPOINT CREATE DECLARATION BON COMPLETE - SUCCÈS ===");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            log.error("Erreur dans l'endpoint de création de la déclaration bon complete", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<DeclarationBonCompleteDto> getDeclarationBonComplete(@PathVariable String uuid) {
        
        try {
            log.info("=== ENDPOINT GET DECLARATION BON COMPLETE - UUID: {} ===", uuid);

            DeclarationBonCompleteDto response = declarationBonCompleteService.getDeclarationBonCompleteById(uuid);

            log.info("=== ENDPOINT GET DECLARATION BON COMPLETE - SUCCÈS ===");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Erreur dans l'endpoint de récupération de la déclaration bon complete", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

   
    @PutMapping("/{uuid}")
    public ResponseEntity<DeclarationBonCompleteDto> modifierDeclarationBonComplete(
            @PathVariable String uuid, 
            @Valid @RequestBody DeclarationBonCompleteDto declarationBonDto) {
        
        try {
            log.info("=== ENDPOINT UPDATE DECLARATION BON COMPLETE - UUID: {} ===", uuid);

            DeclarationBonCompleteDto response = declarationBonCompleteService.modifierDeclarationBonComplete(uuid, declarationBonDto);

            log.info("=== ENDPOINT UPDATE DECLARATION BON COMPLETE - SUCCÈS ===");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Erreur dans l'endpoint de modification de la déclaration bon complete", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

   
    @GetMapping("/all")
    public ResponseEntity<List<DeclarationBonCompleteDto>> getAllDeclarationsBonComplete() {
        
        try {
            log.info("=== ENDPOINT GET ALL DECLARATIONS BON COMPLETE ===");

            List<DeclarationBonCompleteDto> response = declarationBonCompleteService.getAllDeclarationsBonComplete();

            log.info("=== ENDPOINT GET ALL DECLARATIONS BON COMPLETE - SUCCÈS ===");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Erreur dans l'endpoint de récupération de toutes les déclarations bon complete", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
 
    @DeleteMapping("/{uuid}")
    public ResponseEntity<String> supprimerDeclarationBonComplete(@PathVariable String uuid) {
        
        try {
            log.info("=== ENDPOINT DELETE DECLARATION BON COMPLETE - UUID: {} ===", uuid);

            declarationBonCompleteService.supprimerDeclarationBonComplete(uuid);

            log.info("=== ENDPOINT DELETE DECLARATION BON COMPLETE - SUCCÈS ===");
            return ResponseEntity.ok("Déclaration bon supprimée avec succès");

        } catch (Exception e) {
            log.error("Erreur dans l'endpoint de suppression de la déclaration bon complete", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur lors de la suppression");
        }
    }

    @GetMapping("/search")
    public ResponseEntity<PageDataDto<DeclarationBonCompleteDto>> rechercheGlobale(
            @RequestParam(required = false) String key,
            @RequestParam(required = false) Date dateDebut,
            @RequestParam(required = false) Date dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        try {
            log.info("=== ENDPOINT RECHERCHE GLOBALE - Key: {}, Page: {}, Size: {} ===", key, page, size);

            PageDataDto<DeclarationBonCompleteDto> response = declarationBonCompleteService.rechercheGlobale(
                key, dateDebut, dateFin, page, size);

            log.info("=== ENDPOINT RECHERCHE GLOBALE - SUCCÈS ===");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Erreur dans l'endpoint de recherche globale", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/by-ref/{refDeclarant}")
    public ResponseEntity<DeclarationBonCompleteDto> findByRefDeclarant(@PathVariable String refDeclarant) {
        
        try {
            log.info("=== ENDPOINT FIND BY REF DECLARANT - Ref: {} ===", refDeclarant);

            DeclarationBonCompleteDto response = declarationBonCompleteService.findByRefDeclarant(refDeclarant);

            log.info("=== ENDPOINT FIND BY REF DECLARANT - SUCCÈS ===");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Erreur dans l'endpoint de recherche par ref déclarant", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

   
    @GetMapping("/by-annee")
    public ResponseEntity<List<DeclarationBonCompleteDto>> findByAnnee(@RequestParam Date annee) {
        
        try {
            log.info("=== ENDPOINT FIND BY ANNEE - Annee: {} ===", annee);

            List<DeclarationBonCompleteDto> response = declarationBonCompleteService.findByAnnee(annee);

            log.info("=== ENDPOINT FIND BY ANNEE - SUCCÈS ===");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Erreur dans l'endpoint de recherche par année", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}