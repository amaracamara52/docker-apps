package schedule_parc.service;

import java.util.List;


import schedule_parc.dto.LangueDto;

public interface LangueService {
	 LangueDto save(LangueDto langueDto);
	    LangueDto update(String uuid, LangueDto langueDto);
	    void delete(String uuid);
	    LangueDto findByUuid(String uuid);
	    List<LangueDto> findAll();
	    LangueDto findByLibelle(String libelle);

}
