package schedule_parc.service;
import schedule_parc.dto.DeclarationApiResponseDto;
import schedule_parc.dto.DeclarationSimpleDto;
import schedule_parc.dto.PageDataDto;

public interface DeclarationApiService{
 
 DeclarationApiResponseDto getDeclarationsForExternalConsumption(
            String codeDeclarant,
            int page,
            int size);
 PageDataDto<DeclarationSimpleDto> getListeDeclarationsSimplePaginee(int page, int size);
}