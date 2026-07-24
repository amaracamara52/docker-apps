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

import schedule_parc.dto.ApiResponseDto;
import schedule_parc.dto.ListeConteneursExterneDto;
import schedule_parc.dto.StatistiqueDto;
import schedule_parc.dto.UserInfoDto;
import schedule_parc.service.ExternalApiService;
import schedule_parc.dto.TableauDeBordSimpleDto;
@RestController
@RequestMapping("/api/external")
@CrossOrigin(origins = "*")
public class ExternalApiController {
    
    private static final Logger log = LoggerFactory.getLogger(ExternalApiController.class);
    
    @Autowired
    private ExternalApiService externalApiService;
    
   
    @GetMapping("/dashboard-data")
    public ResponseEntity<ApiResponseDto> getDashboardData(
            @RequestParam(required = false) String codeDeclarant,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String destination,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("=== APPEL API EXTERNE ===");
        log.info("Paramètres reçus: codeDeclarant={}, startDate={}, endDate={}, destination={}, page={}, size={}", 
                codeDeclarant, startDate, endDate, destination, page, size);
        
        try {
            ApiResponseDto response = externalApiService.getDataForExternalConsumption(
                codeDeclarant, startDate, endDate, destination, page, size);
            
            log.info("Réponse générée avec succès pour l'utilisateur: {}", response.getUser().getUsername());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Erreur dans l'endpoint externe: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createEmptyResponse());
        }
    }
    
    // Endpoint pour obtenir uniquement les statistiques
     
    @GetMapping("/statistics-only")
    public ResponseEntity<StatistiqueDto> getStatisticsOnly(
            @RequestParam(required = false) String codeDeclarant,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        log.info("=== API EXTERNE - STATISTIQUES UNIQUEMENT ===");
        log.info("Paramètres: codeDeclarant={}, startDate={}, endDate={}", codeDeclarant, startDate, endDate);
        
        try {
            StatistiqueDto statistiques = externalApiService.getStatisticsOnly(codeDeclarant, startDate, endDate);
            
            log.info("Statistiques récupérées: Total={}, EnAttente={}, Sortis={}", 
                    statistiques.getTotalDesConteneurs(),
                    statistiques.getTotalDesConteneurEnAttente(),
                    statistiques.getTotalDesConteneurSortie());
            
            return ResponseEntity.ok(statistiques);
            
        } catch (Exception e) {
            log.error("Erreur récupération statistiques: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new StatistiqueDto(0L, 0L, 0L));
        }
    }
    
    
    @GetMapping("/user-info")
    public ResponseEntity<UserInfoDto> getUserInfo() {
        log.info("=== API EXTERNE - INFOS UTILISATEUR ===");
        
        try {
            UserInfoDto userInfo = externalApiService.getCurrentUserInfo();
            
            log.info("Infos utilisateur récupérées: {} ({})", userInfo.getUsername(), userInfo.getRole());
            return ResponseEntity.ok(userInfo);
            
        } catch (Exception e) {
            log.error("Erreur récupération infos utilisateur: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new UserInfoDto("", "", "", "", ""));
        }
    }
    
    private ApiResponseDto createEmptyResponse() {
        UserInfoDto emptyUser = new UserInfoDto("", "", "", "", "");
        StatistiqueDto emptyStats = new StatistiqueDto(0L, 0L, 0L);
        ListeConteneursExterneDto emptyList = new ListeConteneursExterneDto();
        
        return new ApiResponseDto(emptyUser, emptyStats, emptyList.getData());
    }
    @GetMapping("/tableau-bord")
    public ResponseEntity<TableauDeBordSimpleDto> getTableauDeBordSimple() {
        try {
            TableauDeBordSimpleDto tableauDeBord = externalApiService.getTableauDeBordSimple();
            return ResponseEntity.ok(tableauDeBord);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération du tableau de bord simple", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}