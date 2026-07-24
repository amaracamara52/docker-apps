package schedule_parc.controller;

import java.util.Date;
import schedule_parc.dto.PageDataDto;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ResourceAccessException;

import lombok.extern.slf4j.Slf4j;
import schedule_parc.dto.DeclarationDto;
import schedule_parc.service.DeclarationService;

@RestController
@CrossOrigin(origins = "*")
public class DeclarationController {
    @Autowired
    private DeclarationService declarationService;

    @PostMapping("/declaration")
    public ResponseEntity<?> create(@RequestBody DeclarationDto dto) {
        try {
            return new ResponseEntity<>(declarationService.save(dto), HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/declaration/{uuid}")
    public ResponseEntity<?> update(@PathVariable String uuid, @Valid @RequestBody DeclarationDto dto) {
        try {
            return ResponseEntity.ok(declarationService.update(uuid, dto));
        } catch (ResourceAccessException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
    @DeleteMapping("/declaration/{uuid}")
    public ResponseEntity<?> deleteDeclaration(@PathVariable String uuid) {
        try {
            declarationService.delete(uuid);
            return ResponseEntity.ok().body(Map.of("message", "Déclaration supprimée avec succès"));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Erreur lors de la suppression"));
        }
    }
    @GetMapping("/declaration/{uuid}")
    public ResponseEntity<?> findByUuid(@PathVariable String uuid) {
        try {
            return ResponseEntity.ok(declarationService.findByUuid(uuid));
        } catch (ResourceAccessException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }
    
    @GetMapping("/declaration/pagination")
    public ResponseEntity<PageDataDto<DeclarationDto>> getAllDeclarations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        PageDataDto<DeclarationDto> declarations = declarationService.findAll(page, size);
        return ResponseEntity.ok(declarations);
    }
    @GetMapping("/declaration/search")
    public ResponseEntity<PageDataDto<DeclarationDto>> rechercheDeclarations(
            @RequestParam(required = false) String key,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        PageDataDto<DeclarationDto> result = declarationService.rechercheGlobale(key, dateDebut, dateFin, page, size);
        
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
    
    @GetMapping("/declaration/{refDeclarant}")
    public ResponseEntity<?> findByRefDeclarant(@PathVariable String refDeclarant) {
        try {
            return ResponseEntity.ok(declarationService.findByRefDeclarant(refDeclarant));
        } catch (ResourceAccessException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }
    
    @GetMapping("/declaration/numero/{numLiquidation}")
    public ResponseEntity<?> findByNumLiquidation(@PathVariable String numLiquidation) {
        try {
            return ResponseEntity.ok(declarationService.findByNumLiquidation(numLiquidation));
        } catch (ResourceAccessException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }
    @GetMapping("/declaration/annee")
    public ResponseEntity<List<DeclarationDto>> getDeclarationsByAnnee(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date annee) {
        List<DeclarationDto> dtos = declarationService.findByAnnee(annee);
        return ResponseEntity.ok(dtos);
    }
}
