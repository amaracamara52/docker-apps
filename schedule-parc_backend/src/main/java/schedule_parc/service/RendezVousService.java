package schedule_parc.service;

import java.util.List;
import java.util.Date;
import schedule_parc.dto.RendezVousDto;
import schedule_parc.dto.PageDataDto;
import schedule_parc.dto.ConteneurAffectationDto;
import schedule_parc.dto.ListesApurementDto;
import schedule_parc.dto.ListesApurementResponseDto;
import schedule_parc.dto.ListesrendezvousResponseDto;


public interface RendezVousService {
	
    ListesrendezvousResponseDto getListeRendezVousPaginee(int page, int size, Date dateDebut, Date dateFin);
	ListesrendezvousResponseDto getListeRendezVousPaginee(int page, int size);
	ListesrendezvousResponseDto getListeglobalaRendezVousPaginee(int page, int size, String codeDeclarant);
	//List<ConteneurAffectationDto> listeApurementOriginal();
//List<ListesApurementDto> listeApurement();	
 ListesApurementResponseDto listeApurement(int page, int size);
}