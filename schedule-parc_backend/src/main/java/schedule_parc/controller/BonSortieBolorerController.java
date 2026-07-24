package schedule_parc.controller;

import java.util.Date;
import java.util.List;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.multipart.MultipartFile;

import lombok.extern.slf4j.Slf4j;
import schedule_parc.dto.BonSortieBolorerDto;
import schedule_parc.service.BonSortieBolorerService;

@RestController
@RequestMapping("/api/bon-sorti-bolorer")
@CrossOrigin(origins = "*")
public class BonSortieBolorerController {
 private static final Logger log = LoggerFactory.getLogger(BonSortieBolorerController.class);
    
    @Autowired
    private BonSortieBolorerService bonSortieBolorerService;

    @GetMapping
    public ResponseEntity<List<BonSortieBolorerDto>> getAllBonSortieBolorers() {
        List<BonSortieBolorerDto> dtos = bonSortieBolorerService.findAll();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<?> getBonSortieBolorerByUuid(@PathVariable String uuid) {
        try {
            BonSortieBolorerDto dto = bonSortieBolorerService.findByUuid(uuid);
            return ResponseEntity.ok(dto);
        } catch (ResourceAccessException e) {
            log.error("Error retrieving bon sortie bolorer with UUID: {}", uuid, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    @PostMapping
    public ResponseEntity<?> createBonSortieBolorer(@RequestBody BonSortieBolorerDto dto) {
    	try {
            return new ResponseEntity<>(bonSortieBolorerService.save(dto), HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    	
    }
    @PutMapping("/{uuid}")
    public ResponseEntity<?> updateBonSortieBolorer(
            @PathVariable String uuid,
            @RequestBody BonSortieBolorerDto dto) {
        try {
            BonSortieBolorerDto updatedDto = bonSortieBolorerService.update(uuid, dto);
            return ResponseEntity.ok(updatedDto);
        } catch (ResourceAccessException e) {
            log.error("Error updating bon sortie bolorer with UUID: {}", uuid, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    @DeleteMapping("/{uuid}")
    public ResponseEntity<?> deleteBonSortieBolorer(@PathVariable String uuid) {
        try {
            bonSortieBolorerService.delete(uuid);
            return ResponseEntity.ok("Bon de compagnie supprimé avec succès");
        } catch (ResourceAccessException e) {
            log.error("Error deleting bon sortie bolorer with UUID: {}", uuid, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    @GetMapping("/refbonsortie/{refbonsortie}")
    public ResponseEntity<?> getBonSortieBolorerByRefbonsortie(@PathVariable String refbonsortie) {
        try {
            BonSortieBolorerDto dto = bonSortieBolorerService.findByRefbonsortie(refbonsortie);
            return ResponseEntity.ok(dto);
        } catch (ResourceAccessException e) {
            log.error("Error retrieving bon sortie bolorer with refbonsortie: {}", refbonsortie, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    @GetMapping("/declaration/{declarationUuid}")
    public ResponseEntity<List<BonSortieBolorerDto>> getBonSortieBolorersByDeclarationUuid(
            @PathVariable String declarationUuid) {
        List<BonSortieBolorerDto> dtos = bonSortieBolorerService.findByDeclarationUuid(declarationUuid);
        return ResponseEntity.ok(dtos);
    }
    @GetMapping("/date-emission")
    public ResponseEntity<List<BonSortieBolorerDto>> getBonSortieBolorersByDateEmissionBetween(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin) {
        List<BonSortieBolorerDto> dtos = bonSortieBolorerService.findByDateEmissionBetween(dateDebut, dateFin);
        return ResponseEntity.ok(dtos);
    }
    @GetMapping("/date-validite")
    public ResponseEntity<List<BonSortieBolorerDto>> getBonSortieBolorersByDateValiditeBetween(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin) {
        List<BonSortieBolorerDto> dtos = bonSortieBolorerService.findByDateValiditeBetween(dateDebut, dateFin);
        return ResponseEntity.ok(dtos);
    }
    @GetMapping("/valid-bons")
    public ResponseEntity<List<BonSortieBolorerDto>> getValidBonSortieBolorers() {
        List<BonSortieBolorerDto> dtos = bonSortieBolorerService.findValidBons();
        return ResponseEntity.ok(dtos);
    }

}
