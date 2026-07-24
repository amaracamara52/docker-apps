package schedule_parc.serviceImpl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import schedule_parc.domain.Langue;
import schedule_parc.dto.LangueDto;
import schedule_parc.mapper.Mapper;
import schedule_parc.repository.LangueRepository;
import schedule_parc.service.LangueService;

@Service
public class LangueSeviceImpl  implements LangueService{
@Autowired
private LangueRepository langueRepository;
	@Override
	public LangueDto save(LangueDto langueDto) {
		 if (langueRepository.existsByLibelle(langueDto.getLibelle())) {
	            throw new RuntimeException("Une langue avec ce libellé existe déjà");
	        }

	        Langue langue = new Langue();
	        langue.setLibelle(langueDto.getLibelle());
	        langue.setDescription(langueDto.getDescription());

	        return Mapper.toLangueDto(langueRepository.save(langue));
	}

	@Override
	public LangueDto update(String uuid, LangueDto langueDto) {
		Langue langue = langueRepository.findById(uuid)
	            .orElseThrow(() -> new RuntimeException("Langue non trouvée"));

	        // Vérifier si le nouveau libellé n'existe pas déjà pour une autre langue
	        if (!langue.getLibelle().equals(langueDto.getLibelle()) && 
	            langueRepository.existsByLibelle(langueDto.getLibelle())) {
	            throw new RuntimeException("Une langue avec ce libellé existe déjà");
	        }

	        langue.setLibelle(langueDto.getLibelle());
	        langue.setDescription(langueDto.getDescription());
	        return Mapper.toLangueDto(langueRepository.save(langue));
	}

	@Override
	public void delete(String uuid) {
		Langue langue = langueRepository.findByUuid(uuid)
	            .orElseThrow(() -> new RuntimeException("Langue non trouvée"));
	        langueRepository.delete(langue);
		
	}

	@Override
	public LangueDto findByUuid(String uuid) {
		return Mapper.toLangueDto(langueRepository.findByUuid(uuid)
	            .orElseThrow(() -> new RuntimeException("Langue non trouvée")));
	}

	@Override
	public List<LangueDto> findAll() {
		return langueRepository.findAll().stream()
	            .map(Mapper::toLangueDto)
	            .collect(Collectors.toList());
	}

	@Override
	public LangueDto findByLibelle(String libelle) {
		return Mapper.toLangueDto(langueRepository.findByLibelle(libelle)
	            .orElseThrow(() -> new RuntimeException("Langue non trouvée")));
	}
	

}
