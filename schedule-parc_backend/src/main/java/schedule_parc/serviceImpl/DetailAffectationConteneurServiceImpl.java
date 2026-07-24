package schedule_parc.serviceImpl;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import schedule_parc.domain.DetailAffectationConteneur;
import schedule_parc.dto.DetailAffectationConteneurDto;
import schedule_parc.mapper.Mapper;
import schedule_parc.repository.ConteneurAffectationRepository;
import schedule_parc.repository.DetailAffectationConteneurRepository;
import schedule_parc.service.DetailAffectationConteneurService;
import java.util.ArrayList;
import java.util.List;
@Service
public class DetailAffectationConteneurServiceImpl implements DetailAffectationConteneurService {
	
	@Autowired
	private DetailAffectationConteneurRepository detailAffectationConteneurRepository;

	@Override
	public List<DetailAffectationConteneurDto> findAll() {
        return null;
    }

	@Override
	 public DetailAffectationConteneurDto findByUuid(String uuid) {
        return null;
    }

	@Override
	public DetailAffectationConteneurDto save(DetailAffectationConteneurDto dto) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public DetailAffectationConteneurDto update(String uuid, DetailAffectationConteneurDto dto) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void delete(String uuid) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public List<DetailAffectationConteneurDto> findByConteneurAffectationUuid(String conteneurAffectationUuid) {
		// TODO Auto-generated method stub
		List<DetailAffectationConteneur> detailAffectationConteneurs = detailAffectationConteneurRepository.findByConteneuraffictationUuid(conteneurAffectationUuid);
		List<DetailAffectationConteneurDto> detailDTos = new ArrayList<>();
		detailAffectationConteneurs.forEach(d -> detailDTos.add( Mapper.toDetailAffectationConteneurDto(d)));
		return detailDTos;
	}

	@Override
	public List<DetailAffectationConteneurDto> findByStatus(Boolean status) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public DetailAffectationConteneurDto findByNumeroConteneur(String numeroConteneur) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public DetailAffectationConteneurDto findByNumero(String numero) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<DetailAffectationConteneurDto> findByTypeConteneurContaining(String typeConteneur) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<DetailAffectationConteneurDto> findByRefBonsortieContaining(String refBonsortie) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<DetailAffectationConteneurDto> findByNumeroConteneurContaining(String numeroConteneur) {
		// TODO Auto-generated method stub
		return null;
	}

}
