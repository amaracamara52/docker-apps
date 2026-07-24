package schedule_parc.service;

import java.util.List;

import schedule_parc.dto.DetailBonSortieSidonyaDto;
import schedule_parc.enume.EnumStatut;

public interface DetailsBonSortiSydoniaService {
	
	List<DetailBonSortieSidonyaDto> findAll();
	DetailBonSortieSidonyaDto findByUuid(String uuid);
	DetailBonSortieSidonyaDto save(DetailBonSortieSidonyaDto dto);
	DetailBonSortieSidonyaDto update(String uuid, DetailBonSortieSidonyaDto dto);
    void delete(String uuid);
    List<DetailBonSortieSidonyaDto> findByBonsortieSydoniaUuid(String bonsortieSydoniaUuid);
    List<DetailBonSortieSidonyaDto> findByStatus(EnumStatut status);
    DetailBonSortieSidonyaDto findByNumConteneur(String numConteneur);
    List<DetailBonSortieSidonyaDto> findByTypeConteneur(String typeConteneur);
    DetailBonSortieSidonyaDto findByRefBonsortie(String refBonsortie);
}
