package schedule_parc.service;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

import schedule_parc.dto.BonCompagnieDto;

public interface BonCompagnieService {
	List<BonCompagnieDto> findAll();
    BonCompagnieDto findByUuid(String uuid);
    BonCompagnieDto save(BonCompagnieDto dto);
    BonCompagnieDto update(String uuid, BonCompagnieDto dto);
    void delete(String uuid);
    List<BonCompagnieDto> findByDeclarationUuid(String declarationUuid);
    List<BonCompagnieDto> findByDateEmissionBetween(Date dateDebut, Date dateFin);
    List<BonCompagnieDto> findByTypeLivraison(String typeLivraison);
    BonCompagnieDto findByRefCompagnie(String refCompagnie);
    List<BonCompagnieDto> findByCompagnie(String compagnie);
    List<BonCompagnieDto> findByDateValiditeBetween(Date startDate, Date endDate);
    
}
