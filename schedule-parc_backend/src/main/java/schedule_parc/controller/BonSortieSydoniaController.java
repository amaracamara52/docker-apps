package schedule_parc.controller;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.ResourceAccessException;

import schedule_parc.dto.BonSortieSydoniaDto;
import schedule_parc.service.BonSortieSydoniaService;

import java.util.Date;
import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class BonSortieSydoniaController {

    private static final Logger log = LoggerFactory.getLogger(BonSortieSydoniaController.class);
    
    @Autowired
    private BonSortieSydoniaService bonSortieSydoniaService;

    @GetMapping("/bon-sortie-sydonias")
    public ResponseEntity<List<BonSortieSydoniaDto>> getAllBonSortieSydonias() {
        List<BonSortieSydoniaDto> dtos = bonSortieSydoniaService.findAll();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/bon-sortie-sydonias/{uuid}")
    public ResponseEntity<?> getBonSortieSydoniaByUuid(@PathVariable String uuid) {
        try {
            BonSortieSydoniaDto dto = bonSortieSydoniaService.findByUuid(uuid);
            return ResponseEntity.ok(dto);
        } catch (ResourceAccessException e) {
            log.error("Error retrieving bon sortie sydonia with UUID: {}", uuid, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping("/bon-sortie-sydonias")
    public ResponseEntity<?> createBonSortieSydonia(@RequestBody BonSortieSydoniaDto dto) {
    	try {
            return new ResponseEntity<>(bonSortieSydoniaService.save(dto), HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    	
    }

    @PutMapping("/bon-sortie-sydonias/{uuid}")
    public ResponseEntity<?> updateBonSortieSydonia(@PathVariable String uuid,@RequestBody BonSortieSydoniaDto dto) {
        try {
            BonSortieSydoniaDto updatedDto = bonSortieSydoniaService.update(uuid, dto);
            return ResponseEntity.ok(updatedDto);
        } catch (ResourceAccessException e) {
            log.error("Error updating bon sortie sydonia with UUID: {}", uuid, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/bon-sortie-sydonias/{uuid}")
    public ResponseEntity<?> deleteBonSortieSydonia(@PathVariable String uuid) {
        try {
            bonSortieSydoniaService.delete(uuid);
            return ResponseEntity.ok("Bon de compagnie supprimé avec succès");
        } catch (ResourceAccessException e) {
            log.error("Error deleting bon sortie sydonia with UUID: {}", uuid, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/bon-sortie-sydonias/{refbonsortie}")
    public ResponseEntity<?> getBonSortieSydoniaByRefbonsortie(
            @PathVariable String refbonsortie) {
        try {
            BonSortieSydoniaDto dto = bonSortieSydoniaService.findByRefbonsortie(refbonsortie);
            return ResponseEntity.ok(dto);
        } catch (ResourceAccessException e) {
            log.error("Error retrieving bon sortie sydonia with refbonsortie: {}", refbonsortie, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("//bon-sortie-sydonias/{declarationUuid}")
    public ResponseEntity<List<BonSortieSydoniaDto>> getBonSortieSydoniasByDeclarationUuid(
            @PathVariable String declarationUuid) {
        List<BonSortieSydoniaDto> dtos = bonSortieSydoniaService.findByDeclarationUuid(declarationUuid);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/bon-sortie-sydonias/date-emission")
    public ResponseEntity<List<BonSortieSydoniaDto>> getBonSortieSydoniasByDateEmissionBetween(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin) {
        List<BonSortieSydoniaDto> dtos = bonSortieSydoniaService.findByDateEmissionBetween(dateDebut, dateFin);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/bon-sortie-sydonias/date-sortie")
    public ResponseEntity<List<BonSortieSydoniaDto>> getBonSortieSydoniasByDateSortieBetween(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin) {
        List<BonSortieSydoniaDto> dtos = bonSortieSydoniaService.findByDateSortieBetween(dateDebut, dateFin);
        return ResponseEntity.ok(dtos);
    }
    
    @GetMapping("/bon-sortie-sydonias/{days}")
    public ResponseEntity<List<BonSortieSydoniaDto>> getRecentBonSortieSydonias(
            @PathVariable int days) {
        List<BonSortieSydoniaDto> dtos = bonSortieSydoniaService.findRecentBons(days);
        return ResponseEntity.ok(dtos);
    }
}