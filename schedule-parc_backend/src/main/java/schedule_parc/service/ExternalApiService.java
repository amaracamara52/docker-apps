package schedule_parc.service;

import schedule_parc.dto.ApiResponseDto;
import schedule_parc.dto.StatistiqueDto;
import schedule_parc.dto.UserInfoDto;
import schedule_parc.dto.TableauDeBordSimpleDto;

public interface ExternalApiService {
	 ApiResponseDto getDataForExternalConsumption( 
	            String codeDeclarant,
	            String startDate,
	            String endDate,
	            String destination,
	            int page,
	            int size);

/**
 * Récupère uniquement les statistiques
 */
StatistiqueDto getStatisticsOnly(
        String codeDeclarant,
        String startDate,
        String endDate);
/**
 * Récupère uniquement les informations utilisateur
 */
UserInfoDto getCurrentUserInfo();

TableauDeBordSimpleDto getTableauDeBordSimple(); 
/**
 * Vérifie si l'API est disponible
 */
boolean isServiceAvailable();
}
