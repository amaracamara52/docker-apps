package schedule_parc.serviceImpl;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import schedule_parc.domain.DetailSBonSortiSydonia;
import schedule_parc.domain.BonSortieSydonia;
import schedule_parc.domain.Declaration;
import schedule_parc.dto.DetailBonSortieSidonyaDto;
import schedule_parc.enume.EnumStatut;
import schedule_parc.mapper.Mapper;
import schedule_parc.repository.DetailsBonSortiSydoniaRepository;
import schedule_parc.repository.BonSortieSydoniaRepository;
import schedule_parc.repository.DeclarationRepository;
import schedule_parc.service.DetailsBonSortiSydoniaService;
import java.util.Optional;

@Service
public class DetailsBonSortiSydoniaServiceImpl implements DetailsBonSortiSydoniaService{
private static final Logger log = LoggerFactory.getLogger(DetailsBonSortiSydoniaServiceImpl.class);
    
    @Autowired
    private DetailsBonSortiSydoniaRepository detailSBonSortiSydoniaRepository;
    
    @Autowired
    private BonSortieSydoniaRepository bonSortieSydoniaRepository;
    
    @Override
    public List<DetailBonSortieSidonyaDto> findAll() {
        return detailSBonSortiSydoniaRepository.findAll().stream()
               .map(Mapper::toDetailSBonSortiSydoniaDto)
               .collect(Collectors.toList());
    }
    @Override
    public DetailBonSortieSidonyaDto findByUuid(String uuid) {
        return Mapper.toDetailSBonSortiSydoniaDto(detailSBonSortiSydoniaRepository.findByUuid(uuid)
               .orElseThrow(() -> new ResourceAccessException("DetailSBonSortiSydonia not found")));
    }
    @Override
    public DetailBonSortieSidonyaDto save(DetailBonSortieSidonyaDto dto) {
        DetailSBonSortiSydonia entity = new DetailSBonSortiSydonia();
        entity.setNumConteneur(dto.getNumConteneur());
        entity.setTypeConteneur(dto.getTypeConteneur());
        entity.setRefBonsortie(dto.getRefBonsortie());
        if (dto.getBonsortieSydoniaUuid() != null) {
            Optional<BonSortieSydonia> bonSortieSydonia = bonSortieSydoniaRepository.findByUuid(dto.getBonsortieSydoniaUuid());
            bonSortieSydonia.ifPresent(entity::setBonsortieSydonia);
        }
        
        DetailSBonSortiSydonia savedEntity = detailSBonSortiSydoniaRepository.save(entity);
        return Mapper.toDetailSBonSortiSydoniaDto(savedEntity);
    }
        
    @Override
    public DetailBonSortieSidonyaDto update(String uuid, DetailBonSortieSidonyaDto dto) {
        DetailSBonSortiSydonia entity = detailSBonSortiSydoniaRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceAccessException("DetailSBonSortiSydonia not found"));
        
        entity.setNumConteneur(dto.getNumConteneur());
        entity.setTypeConteneur(dto.getTypeConteneur());
        entity.setRefBonsortie(dto.getRefBonsortie());

        if(dto.getBonsortieSydoniaUuid() != null){
            Optional<BonSortieSydonia> bonSortieSydonia = bonSortieSydoniaRepository.findByUuid(dto.getBonsortieSydoniaUuid());
            if (bonSortieSydonia.isPresent()) {
                entity.setBonsortieSydonia(bonSortieSydonia.get());
            }
        }
        
        DetailSBonSortiSydonia updatedEntity = detailSBonSortiSydoniaRepository.save(entity);
        return Mapper.toDetailSBonSortiSydoniaDto(updatedEntity);
    }
    @Override
    public void delete(String uuid) {
        DetailSBonSortiSydonia entity = detailSBonSortiSydoniaRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceAccessException("DetailSBonSortiSydonia not found"));
        detailSBonSortiSydoniaRepository.delete(entity);
    }
    @Override
    public List<DetailBonSortieSidonyaDto> findByBonsortieSydoniaUuid(String bonsortieSydoniaUuid) {
        return detailSBonSortiSydoniaRepository.findByBonsortieSydoniaUuid(bonsortieSydoniaUuid).stream()
                .map(Mapper::toDetailSBonSortiSydoniaDto)
                .collect(Collectors.toList());
    }
    @Override
    public List<DetailBonSortieSidonyaDto> findByStatus(EnumStatut status) {
        return detailSBonSortiSydoniaRepository.findByStatus(status).stream()
                .map(Mapper::toDetailSBonSortiSydoniaDto)
                .collect(Collectors.toList());
    }
    @Override
    public DetailBonSortieSidonyaDto findByNumConteneur(String numConteneur) {
        return Mapper.toDetailSBonSortiSydoniaDto(detailSBonSortiSydoniaRepository.findByNumConteneur(numConteneur)
                .orElseThrow(() -> new ResourceAccessException("DetailSBonSortiSydonia with numConteneur " + numConteneur + " not found")));
    }

    @Override
    public List<DetailBonSortieSidonyaDto> findByTypeConteneur(String typeConteneur) {
        return detailSBonSortiSydoniaRepository.findByTypeConteneur(typeConteneur).stream()
                .map(Mapper::toDetailSBonSortiSydoniaDto)
                .collect(Collectors.toList());
    }
    @Override
    public DetailBonSortieSidonyaDto findByRefBonsortie(String refBonsortie) {
        return null;
    }




	    
	    
		
}
