package schedule_parc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import schedule_parc.dto.PageDataDto;
import schedule_parc.dto.SearchCritariaDto;
import schedule_parc.dto.UtilisateurDto;
import schedule_parc.enume.EnumRole;
import schedule_parc.mapper.Mapper;
import schedule_parc.service.UtilisateurService;

import java.util.Date;
import java.util.Optional;
import java.util.Map;
@RestController
@RequestMapping("/api/utilisateurs")
@CrossOrigin(origins = "*")
public class UtilisateurController {
	
	@Autowired
    private UtilisateurService utilisateurService;
	
	@PostMapping("/create")
    public ResponseEntity<UtilisateurDto> create(@RequestBody UtilisateurDto utilisateurDto) {
        return ResponseEntity.ok(utilisateurService.save(utilisateurDto));
    }

    @PutMapping("update/{uuid}")
    public ResponseEntity<UtilisateurDto> update(@PathVariable String uuid, @RequestBody UtilisateurDto utilisateurDto) {
        return ResponseEntity.ok(utilisateurService.update(uuid, utilisateurDto));
    }
    @DeleteMapping("delete/{uuid}")
    public ResponseEntity<Void> delete(@PathVariable String uuid) {
        utilisateurService.delete(uuid);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/{uuid}")
    public ResponseEntity<UtilisateurDto> findByUuid(@PathVariable String uuid) {
        return ResponseEntity.ok(utilisateurService.findByUuid(uuid));
    }
    @GetMapping("/username/{username}")
    public ResponseEntity<UtilisateurDto> findByUsername(@PathVariable String username) {
        return ResponseEntity.ok(utilisateurService.findByUsername(username));
    }

    @GetMapping("/check/emailOrPhone/{key}")
    public ResponseEntity<UtilisateurDto> findByEmailOrPhone(@PathVariable String key) {
        return ResponseEntity.ok(utilisateurService.findByEmailOrPhone(key));
    }
    @PutMapping("/{uuid}/password")
    public ResponseEntity<?> updatePassword(
            @PathVariable String uuid,
            @RequestBody Map<String, String> passwords) {
        
        System.out.println("=== Modification mot de passe pour UUID: " + uuid);
        System.out.println("Données reçues: " + passwords);
        
        try {
            utilisateurService.updatePassword(
                uuid, 
                passwords.get("oldPassword"), 
                passwords.get("newPassword")
            );
            
            System.out.println("Mot de passe modifié avec succès");
            return ResponseEntity.ok().body(Map.of("message", "Mot de passe modifié avec succès"));
            
        } catch (RuntimeException e) {
            System.err.println("Erreur: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            System.err.println("Erreur inattendue: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of("message", "Erreur interne du serveur"));
        }
    }
    @PutMapping("/{uuid}/toggle-enabled")
    public ResponseEntity<UtilisateurDto> toggleEnabled(@PathVariable String uuid) {
        UtilisateurDto utilisateurDto =   utilisateurService.toggleEnabled(uuid);
        return ResponseEntity.ok(utilisateurDto);
    }
    @PutMapping("/{uuid}/roles")
    public ResponseEntity<Void> addRole(@PathVariable String uuid,@RequestParam EnumRole role) {
        utilisateurService.addRole(uuid, role);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/current")
    public UtilisateurDto getCurrentUser(){
        return utilisateurService.getCurrentUser();
    }


    @GetMapping("/page")
    public ResponseEntity<PageDataDto<UtilisateurDto>> findTicketWithPaginationAndKey(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dateCreated") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection){

        // Définir les dates par défaut si non fournies
       // Date effectiveStartDate = Optional.ofNullable(startDate)
             //   .orElseGet(() -> new Date());

       // Date effectiveEndDate = Optional.ofNullable(endDate)
              //  .orElseGet(() -> new Date());

        // Créer l'objet de critères de recherche
        SearchCritariaDto criteria = new SearchCritariaDto();
        criteria.setKeyword(keyword);
      //  criteria.setStartDate(effectiveStartDate);
      //  criteria.setEndDate(effectiveEndDate);
        criteria.setSortBy(sortBy);
        criteria.setSortDirection(sortDirection);

        PageDataDto<UtilisateurDto> pageDataDto = utilisateurService.listeUtilisateur(criteria,page,size);

        return   ResponseEntity.ok(pageDataDto);

    }


}
