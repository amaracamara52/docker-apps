package schedule_parc.controller;

import java.util.Date;
import java.util.List;

import javax.validation.Valid;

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
import schedule_parc.dto.BonCompagnieDto;
import schedule_parc.service.BonCompagnieService;

@RestController
@CrossOrigin(origins = "*")
@Slf4j
public class BonCompagnieController {
    @Autowired
    private BonCompagnieService bonCompagnieService;

    @PostMapping("/bon-compagnie")
    public ResponseEntity<?> createboncompagnie(@RequestBody BonCompagnieDto dto) {
    	try {
            return new ResponseEntity<>(bonCompagnieService.save(dto), HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/bon-compagnie/{uuid}")
    public ResponseEntity<?> update(@PathVariable String uuid, @Valid @RequestBody BonCompagnieDto dto) {
        try {
            return ResponseEntity.ok(bonCompagnieService.update(uuid, dto));
        } catch (ResourceAccessException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/bon-compagnie/{uuid}")
    public ResponseEntity<?> delete(@PathVariable String uuid) {
        try {
            bonCompagnieService.delete(uuid);
            return ResponseEntity.ok("Bon de compagnie supprimé avec succès");
        } catch (ResourceAccessException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/bon-compagnie/{uuid}")
    public ResponseEntity<?> findByUuid(@PathVariable String uuid) {
        try {
            return ResponseEntity.ok(bonCompagnieService.findByUuid(uuid));
        } catch (ResourceAccessException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/bon-compagnie")
    public ResponseEntity<List<BonCompagnieDto>> findAll() {
        return ResponseEntity.ok(bonCompagnieService.findAll());
    }

    @GetMapping("/bon-compagnie/{refCompagnie}")
    public ResponseEntity<?> findByRefCompagnie(@PathVariable String refCompagnie) {
        try {
            return ResponseEntity.ok(bonCompagnieService.findByRefCompagnie(refCompagnie));
        } catch (ResourceAccessException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/bon-compagnie/{compagnie}")
    public ResponseEntity<List<BonCompagnieDto>> getBonCompagniesByCompagnie(
            @PathVariable String compagnie) {
        List<BonCompagnieDto> dtos = bonCompagnieService.findByCompagnie(compagnie);
        return ResponseEntity.ok(dtos);
    }
    @GetMapping("/bon-compagnie/{declarationUuid}")
    public ResponseEntity<List<BonCompagnieDto>> getBonCompagniesByDeclarationUuid(
            @PathVariable String declarationUuid) {
        List<BonCompagnieDto> dtos = bonCompagnieService.findByDeclarationUuid(declarationUuid);
        return ResponseEntity.ok(dtos);
    }
    
    @GetMapping("/bon-compagnie/date-emission")
    public ResponseEntity<List<BonCompagnieDto>> getBonCompagniesByDateEmissionBetween(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin) {
        List<BonCompagnieDto> dtos = bonCompagnieService.findByDateEmissionBetween(dateDebut, dateFin);
        return ResponseEntity.ok(dtos);
    }
    @GetMapping("/bon-compagnie/date-validite")
    public ResponseEntity<List<BonCompagnieDto>> getBonCompagniesByDateValiditeBetween(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin) {
        List<BonCompagnieDto> dtos = bonCompagnieService.findByDateValiditeBetween(dateDebut, dateFin);
        return ResponseEntity.ok(dtos);
    }
    @GetMapping("/bon-compagnie/{typeLivraison}")
    public ResponseEntity<List<BonCompagnieDto>> getBonCompagniesByTypeLivraison(
            @PathVariable String typeLivraison) {
        List<BonCompagnieDto> dtos = bonCompagnieService.findByTypeLivraison(typeLivraison);
        return ResponseEntity.ok(dtos);
    }
    
}
