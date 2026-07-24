package schedule_parc.controller;



import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.ResourceAccessException;

import schedule_parc.dto.DetailBonSortieSidonyaDto;
import schedule_parc.enume.EnumStatut;
import schedule_parc.service.DetailsBonSortiSydoniaService;

import java.util.List;

@RestController
@RequestMapping("/api/detail-bon-sorti-sydonias")
@CrossOrigin(origins = "*")
public class DetailSBonSortiSydoniaController {

    private static final Logger log = LoggerFactory.getLogger(DetailSBonSortiSydoniaController.class);
    
    @Autowired
    private DetailsBonSortiSydoniaService detailSBonSortiSydoniaService;

    @GetMapping
    public ResponseEntity<List<DetailBonSortieSidonyaDto>> getAllDetailSBonSortiSydonias() {
        List<DetailBonSortieSidonyaDto> dtos = detailSBonSortiSydoniaService.findAll();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<?> getDetailSBonSortiSydoniaByUuid(@PathVariable String uuid) {
        try {
        	DetailBonSortieSidonyaDto dto = detailSBonSortiSydoniaService.findByUuid(uuid);
            return ResponseEntity.ok(dto);
        } catch (ResourceAccessException e) {
            log.error("Error retrieving detail bon sorti sydonia with UUID: {}", uuid, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<DetailBonSortieSidonyaDto> createDetailSBonSortiSydonia(@RequestBody DetailBonSortieSidonyaDto dto) {
    	DetailBonSortieSidonyaDto createdDto = detailSBonSortiSydoniaService.save(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdDto);
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<?> updateDetailSBonSortiSydonia(
            @PathVariable String uuid,
            @RequestBody DetailBonSortieSidonyaDto dto) {
        try {
        	DetailBonSortieSidonyaDto updatedDto = detailSBonSortiSydoniaService.update(uuid, dto);
            return ResponseEntity.ok(updatedDto);
        } catch (ResourceAccessException e) {
            log.error("Error updating detail bon sorti sydonia with UUID: {}", uuid, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<?> deleteDetailSBonSortiSydonia(@PathVariable String uuid) {
        try {
            detailSBonSortiSydoniaService.delete(uuid);
            return ResponseEntity.ok("Bon de compagnie supprimé avec succès");
        } catch (ResourceAccessException e) {
            log.error("Error deleting detail bon sorti sydonia with UUID: {}", uuid, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/bon-sorti-sydonia/{bonsortieSydoniaUuid}")
    public ResponseEntity<List<DetailBonSortieSidonyaDto>> getDetailSBonSortiSydoniasByBonsortieSydoniaUuid(
            @PathVariable String bonsortieSydoniaUuid) {
        List<DetailBonSortieSidonyaDto> dtos = detailSBonSortiSydoniaService.findByBonsortieSydoniaUuid(bonsortieSydoniaUuid);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<DetailBonSortieSidonyaDto>> getDetailSBonSortiSydoniasByStatus(
            @PathVariable EnumStatut status) {
        List<DetailBonSortieSidonyaDto> dtos = detailSBonSortiSydoniaService.findByStatus(status);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/num-conteneur/{numConteneur}")
    public ResponseEntity<?> getDetailSBonSortiSydoniaByNumConteneur(
            @PathVariable String numConteneur) {
        try {
        	DetailBonSortieSidonyaDto dto = detailSBonSortiSydoniaService.findByNumConteneur(numConteneur);
            return ResponseEntity.ok(dto);
        } catch (ResourceAccessException e) {
            log.error("Error retrieving detail bon sorti sydonia with numConteneur: {}", numConteneur, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/type-conteneur/{typeConteneur}")
    public ResponseEntity<List<DetailBonSortieSidonyaDto>> getDetailSBonSortiSydoniasByTypeConteneur(
            @PathVariable String typeConteneur) {
        List<DetailBonSortieSidonyaDto> dtos = detailSBonSortiSydoniaService.findByTypeConteneur(typeConteneur);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/ref-bonsortie/{refBonsortie}")
    public ResponseEntity<?> getDetailSBonSortiSydoniaByRefBonsortie(
            @PathVariable String refBonsortie) {
        try {
        	DetailBonSortieSidonyaDto dto = detailSBonSortiSydoniaService.findByRefBonsortie(refBonsortie);
            return ResponseEntity.ok(dto);
        } catch (ResourceAccessException e) {
            log.error("Error retrieving detail bon sorti sydonia with refBonsortie: {}", refBonsortie, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }




}