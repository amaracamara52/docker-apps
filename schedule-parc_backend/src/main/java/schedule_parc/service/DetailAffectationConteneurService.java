package schedule_parc.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;

import schedule_parc.dto.DetailAffectationConteneurDto;

public interface DetailAffectationConteneurService {
	List<DetailAffectationConteneurDto> findAll();
    DetailAffectationConteneurDto findByUuid(String uuid);
    DetailAffectationConteneurDto save(DetailAffectationConteneurDto dto);
    DetailAffectationConteneurDto update(String uuid, DetailAffectationConteneurDto dto);
    void delete(String uuid);
    List<DetailAffectationConteneurDto> findByConteneurAffectationUuid(String conteneurAffectationUuid);
    List<DetailAffectationConteneurDto> findByStatus(Boolean status);
    DetailAffectationConteneurDto findByNumeroConteneur(String numeroConteneur);
    DetailAffectationConteneurDto findByNumero(String numero);
    List<DetailAffectationConteneurDto> findByTypeConteneurContaining(String typeConteneur);
    List<DetailAffectationConteneurDto> findByRefBonsortieContaining(String refBonsortie);
    List<DetailAffectationConteneurDto> findByNumeroConteneurContaining(String numeroConteneur);
    
}
