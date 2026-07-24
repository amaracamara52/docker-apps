package schedule_parc.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import schedule_parc.dto.DeclarationApiResponseDto;
import schedule_parc.dto.PageDataDto;
import schedule_parc.dto.PageDto;
import schedule_parc.dto.UserInfoDto;
import schedule_parc.service.DeclarationApiService;
import schedule_parc.dto.ListeDeclarationsSimpleDto;
import schedule_parc.dto.DeclarationSimpleDto;
@RestController
@RequestMapping("/api/declarations")
@CrossOrigin(origins = "*")
public class DeclarationApiController {
    
    private static final Logger log = LoggerFactory.getLogger(DeclarationApiController.class);
    
    @Autowired
    private DeclarationApiService declarationApiService;
    
    @GetMapping("/pagination")
    public ResponseEntity<DeclarationApiResponseDto> getDeclarations(
            @RequestParam(required = false) String codeDeclarant,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("=== API DÉCLARATIONS ===");
        log.info("Paramètres reçus: codeDeclarant={}, page={}, size={}", codeDeclarant, page, size);
        
        try {
            DeclarationApiResponseDto response = declarationApiService.getDeclarationsForExternalConsumption(
                codeDeclarant, page, size);
            
            log.info("Réponse générée avec succès pour l'utilisateur: {} | Déclarations: {}", 
                    response.getUser().getUsername(),
                    response.getData() != null ? response.getData().size() : 0);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Erreur dans l'endpoint déclarations: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createEmptyResponse());
        }
    }
    @GetMapping("/listedesdeclarations")
    public ResponseEntity<PageDataDto<DeclarationSimpleDto>> getListeDeclarationsSimplePaginee(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            PageDataDto<DeclarationSimpleDto> pageData = declarationApiService.getListeDeclarationsSimplePaginee(page, size);
            return ResponseEntity.ok(pageData);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération de la liste paginée", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    @GetMapping("/user-info")
    public ResponseEntity<UserInfoDto> getUserInfo() {
        log.info("=== API DÉCLARATIONS - INFOS UTILISATEUR ===");
        
        try {
            // Récupération via une requête minimale au service
            DeclarationApiResponseDto response = declarationApiService.getDeclarationsForExternalConsumption(null, 0, 1);
            UserInfoDto userInfo = response.getUser();
            
            log.info("Infos utilisateur récupérées: {} ({})", userInfo.getUsername(), userInfo.getRole());
            return ResponseEntity.ok(userInfo);
            
        } catch (Exception e) {
            log.error("Erreur récupération infos utilisateur: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new UserInfoDto("", "", "", "", ""));
        }
    }
    

    
    private DeclarationApiResponseDto createEmptyResponse() {
        UserInfoDto emptyUser = new UserInfoDto("", "", "", "", "");
        PageDto emptyPage = new PageDto();
        emptyPage.setSize(10);
        emptyPage.setTotalElements(0L);
        emptyPage.setTotalPages(0);
        emptyPage.setPageNumber(0);
        
        return new DeclarationApiResponseDto(emptyUser, new java.util.ArrayList<>());
    }
}