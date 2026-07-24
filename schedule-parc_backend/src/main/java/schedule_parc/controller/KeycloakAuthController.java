package schedule_parc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import schedule_parc.dto.UtilisateurDto;
import schedule_parc.service.UtilisateurService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class KeycloakAuthController {

    @Autowired
    private UtilisateurService utilisateurService;

    @GetMapping("/me")
    public ResponseEntity<UtilisateurDto> getAuthenticatedUser() {
        return ResponseEntity.ok(utilisateurService.getCurrentUser());
    }
}
