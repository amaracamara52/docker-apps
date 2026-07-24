package schedule_parc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import schedule_parc.dto.ConteneurAffectationDto;
import schedule_parc.dto.PageDataDto;
import schedule_parc.service.ApurementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import java.util.Date;

@RestController
@CrossOrigin
@RequestMapping("/api/apurement")
public class ApurementController {
    
    private static final Logger log = LoggerFactory.getLogger(ApurementController.class);

    @Autowired
    private ApurementService apurementService;

    /**
     * Récupère tous les conteneurs avec pagination
     * 
     * @param page Numéro de page (commence à 0)
     * @param size Taille de la page (max 100)
     * @return Page de conteneurs
     */
    @GetMapping("/all")
    public ResponseEntity<PageDataDto<ConteneurAffectationDto>> getAllConteneurs(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        
        try {
            log.info("Récupération de tous les conteneurs - Page: {}, Taille: {}", page, size);
            PageDataDto<ConteneurAffectationDto> result = apurementService.findAll(page, size);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération de tous les conteneurs", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Récupère les conteneurs filtrés par période de création
     * 
     * @param dateDebut Date de début de la période
     * @param dateFin Date de fin de la période
     * @param page Numéro de page (commence à 0)
     * @param size Taille de la page (max 100)
     * @return Page de conteneurs filtrés par période
     */
    @GetMapping("/by-date-range")
    public ResponseEntity<PageDataDto<ConteneurAffectationDto>> getConteneursByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        
        try {
            log.info("Récupération des conteneurs par période - Du: {} Au: {}, Page: {}, Taille: {}", 
                    dateDebut, dateFin, page, size);
            PageDataDto<ConteneurAffectationDto> result = apurementService.findByDateCreatedBetween(
                    dateDebut, dateFin, page, size);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des conteneurs par période", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Récupère les conteneurs pour l'apurement avec filtres avancés
     * 
     * @param page Numéro de page (commence à 0)
     * @param size Taille de la page (max 100)
     * @param dateDebut Date de début de la période (optionnel)
     * @param dateFin Date de fin de la période (optionnel)
     * @param status Statut des conteneurs (optionnel)
     * @param key Mot-clé de recherche (optionnel)
     * @return Page de conteneurs filtrés pour l'apurement
     */
    @GetMapping("/filtered")
    public ResponseEntity<PageDataDto<ConteneurAffectationDto>> getConteneursForApurement(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin,
            @RequestParam(required = false) Boolean status, // Maintenant optionnel
            @RequestParam(required = false) String key) {
        
        // Logs pour le débogage
        System.out.println("=== CONTRÔLEUR APUREMENT ===");
        System.out.println("Page: " + page + ", Size: " + size);
        System.out.println("DateDebut: " + dateDebut + ", DateFin: " + dateFin);
        System.out.println("Status: " + status + ", Key: '" + key + "'");
        
        PageDataDto<ConteneurAffectationDto> result = apurementService.findByApurement(
            page, size, dateDebut, dateFin, status, key);
        
        System.out.println("Résultats retournés: " + (result.getData() != null ? result.getData().size() : 0));
        
        return ResponseEntity.ok(result);
    }
    /**
     * Endpoint de santé pour vérifier que le contrôleur fonctionne
     * 
     * @return Message de confirmation
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("ApurementController is running");
    }
}
