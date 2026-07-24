package schedule_parc.service;

import java.util.Date;
import schedule_parc.dto.PageDataDto;
import java.util.List;

import schedule_parc.dto.DeclarationDto;

public interface DeclarationService {
	DeclarationDto save(DeclarationDto dto);
	   DeclarationDto update(String uuid, DeclarationDto dto);
	   void delete(String uuid);
	   DeclarationDto findByUuid(String uuid);
	   //List<DeclarationDto> findAll();
	   DeclarationDto findByRefDeclarant(String refDeclarant);
	   DeclarationDto findByNumLiquidation(String numLiquidation);
	   DeclarationDto findByNumbl(int numbl);
	   List<DeclarationDto> findByQuitance(String quitance);
	   List<DeclarationDto> findByAnnee(Date annee);
	   List<DeclarationDto> findByDeclarant(String declarantUuid);
	   PageDataDto<DeclarationDto> rechercheGlobale(String key,Date dateDebut,Date dateFin,int page,int size);
	   //PageDataDto<DeclarationDto> findAllWithPagination(int page, int size, String codeDeclarant);
	   PageDataDto<DeclarationDto> findAll(int page, int size);
    
}
