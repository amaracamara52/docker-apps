package schedule_parc.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import schedule_parc.dto.LangueDto;
import schedule_parc.service.LangueService;

@RestController
@RequestMapping("/api/langues")
public class LangueController {
    
    @Autowired
    private LangueService langueService;

    @PostMapping("/create")
    public ResponseEntity<LangueDto> create(@RequestBody LangueDto langueDto) {
        return ResponseEntity.ok(langueService.save(langueDto));
    }

    @PutMapping("/update/{uuid}")
    public ResponseEntity<LangueDto> update(
            @PathVariable String uuid,
            @RequestBody LangueDto langueDto) {
        return ResponseEntity.ok(langueService.update(uuid, langueDto));
    }

    @DeleteMapping("/delete/{uuid}")
    public ResponseEntity<Void> delete(@PathVariable String uuid) {
        langueService.delete(uuid);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<LangueDto> findByUuid(@PathVariable String uuid) {
        return ResponseEntity.ok(langueService.findByUuid(uuid));
    }

    @GetMapping("/all")
    public ResponseEntity<List<LangueDto>> findAll() {
        return ResponseEntity.ok(langueService.findAll());
    }

    @GetMapping("/libelle/{libelle}")
    public ResponseEntity<LangueDto> findByLibelle(@PathVariable String libelle) {
        return ResponseEntity.ok(langueService.findByLibelle(libelle));
    }
}
