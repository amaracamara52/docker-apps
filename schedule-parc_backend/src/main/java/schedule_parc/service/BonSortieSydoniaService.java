package schedule_parc.service;

import java.util.Date;
import java.util.List;

import schedule_parc.dto.BonSortieSydoniaDto;

public interface BonSortieSydoniaService {

	List<BonSortieSydoniaDto> findAll();
    BonSortieSydoniaDto findByUuid(String uuid);
    BonSortieSydoniaDto save(BonSortieSydoniaDto dto);
    BonSortieSydoniaDto update(String uuid, BonSortieSydoniaDto dto);
    void delete(String uuid);
    List<BonSortieSydoniaDto> findByDeclarationUuid(String declarationUuid);
    List<BonSortieSydoniaDto> findByDateEmissionBetween(Date dateDebut, Date dateFin);
    List<BonSortieSydoniaDto> findByDateSortieBetween(Date dateDebut, Date dateFin);
    BonSortieSydoniaDto findByRefbonsortie(String refbonsortie);
    List<BonSortieSydoniaDto> findRecentBons(int days);
}
