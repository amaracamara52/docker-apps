package schedule_parc.service;

import schedule_parc.dto.ConteneurAffectationDto;
import schedule_parc.dto.PageDataDto;

import java.util.Date;

public interface ApurementService {
   PageDataDto<ConteneurAffectationDto> findAll(int page, int size);
   PageDataDto<ConteneurAffectationDto> findByDateCreatedBetween(Date dateDebut, Date dateFin, int page, int size);
   PageDataDto<ConteneurAffectationDto> findByApurement(int page, int size, Date dateDebut, Date dateFin, Boolean  status, String key);


}

