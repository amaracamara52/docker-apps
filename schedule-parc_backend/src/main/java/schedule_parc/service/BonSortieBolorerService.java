package schedule_parc.service;

import java.io.IOException;
import java.util.Date;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import schedule_parc.dto.BonSortieBolorerDto;

public interface BonSortieBolorerService {
	 List<BonSortieBolorerDto> findAll();
	    BonSortieBolorerDto findByUuid(String uuid);
	    BonSortieBolorerDto save(BonSortieBolorerDto dto);
	    BonSortieBolorerDto update(String uuid, BonSortieBolorerDto dto);
	    void delete(String uuid);
	    List<BonSortieBolorerDto> findByDeclarationUuid(String declarationUuid);
	    List<BonSortieBolorerDto> findByDateEmissionBetween(Date dateDebut, Date dateFin);
	    List<BonSortieBolorerDto> findByDateValiditeBetween(Date dateDebut, Date dateFin);
	    BonSortieBolorerDto findByRefbonsortie(String refbonsortie);
	    List<BonSortieBolorerDto> findValidBons();
}
