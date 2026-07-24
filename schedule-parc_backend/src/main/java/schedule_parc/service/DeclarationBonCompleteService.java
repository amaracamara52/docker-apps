package schedule_parc.service;

import java.time.LocalDateTime;
import java.util.List;

import schedule_parc.dto.DeclarationBonCompleteDto;

import java.util.Date;
import schedule_parc.dto.PageDataDto;

public interface DeclarationBonCompleteService {
	DeclarationBonCompleteDto creerDeclarationBonComplete(DeclarationBonCompleteDto declarationBonDto);
	DeclarationBonCompleteDto getDeclarationBonCompleteById(String uuid);
	 DeclarationBonCompleteDto modifierDeclarationBonComplete(String uuid, DeclarationBonCompleteDto declarationBonDto);
	 List<DeclarationBonCompleteDto> getAllDeclarationsBonComplete();
	 void supprimerDeclarationBonComplete(String uuid);
	 PageDataDto<DeclarationBonCompleteDto> rechercheGlobale(String key, Date dateDebut, Date dateFin, int page, int size);
	 DeclarationBonCompleteDto findByRefDeclarant(String refDeclarant);
	 List<DeclarationBonCompleteDto> findByAnnee(Date annee);
}