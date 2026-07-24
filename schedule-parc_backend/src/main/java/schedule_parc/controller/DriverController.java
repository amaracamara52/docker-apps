package schedule_parc.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import schedule_parc.dto.DriverDto;
import schedule_parc.service.DriverService;

@RestController
@RequestMapping("/api/driver")
public class DriverController {
	private static final Logger log = LoggerFactory.getLogger(DriverController.class);
	@Autowired
	private DriverService driverService;
	@PostMapping("/create")
    public ResponseEntity<DriverDto> createDriver(@RequestBody DriverDto driverDto) {
        log.info("Création d'un nouveau chauffeur");
        return new ResponseEntity<>(driverService.save(driverDto), HttpStatus.CREATED);
    }

    @PutMapping("update/{uuid}")
    public ResponseEntity<DriverDto> updateDriver(
            @PathVariable String uuid,@RequestBody DriverDto driverDto) {
        log.info("Mise à jour du chauffeur: {}", uuid);
        return ResponseEntity.ok(driverService.update(uuid, driverDto));
    }
    @DeleteMapping("delete/{uuid}")
    public ResponseEntity<Void> deleteDriver(@PathVariable String uuid) {
        log.info("Suppression du chauffeur: {}", uuid);
        driverService.delete(uuid);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<DriverDto> getDriverByUuid(@PathVariable String uuid) {
        log.info("Recherche du chauffeur: {}", uuid);
        return ResponseEntity.ok(driverService.findByUuid(uuid));
    }
    @GetMapping("/permis/{numeropermis}")
    public ResponseEntity<DriverDto> getDriverByPermis(@PathVariable String numeropermis) {
        log.info("Recherche du chauffeur par permis: {}", numeropermis);
        return ResponseEntity.ok(driverService.findByNumberPermis(numeropermis));
    }
    @GetMapping("/utilisateur/{utilisateurUuid}")
    public ResponseEntity<DriverDto> getDriverByUtilisateur(@PathVariable String utilisateurUuid) {
        log.info("Recherche du chauffeur par utilisateur: {}", utilisateurUuid);
        return ResponseEntity.ok(driverService.findByUtilisateur(utilisateurUuid));
    }

    @GetMapping("/all")
    public ResponseEntity<List<DriverDto>> getAllDrivers() {
        log.info("Récupération de tous les chauffeurs");
        return ResponseEntity.ok(driverService.findAll());
    }
    


}
