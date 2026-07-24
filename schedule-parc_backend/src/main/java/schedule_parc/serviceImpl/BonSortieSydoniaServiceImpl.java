package schedule_parc.serviceImpl;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import schedule_parc.domain.BonSortieSydonia;
import schedule_parc.domain.Declaration;
import schedule_parc.dto.BonSortieSydoniaDto;
import schedule_parc.mapper.Mapper;
import schedule_parc.repository.BonSortieSydoniaRepository;
import schedule_parc.repository.DeclarationRepository;
import schedule_parc.service.BonSortieSydoniaService;


@Service
public class BonSortieSydoniaServiceImpl implements BonSortieSydoniaService{
private static final Logger log = LoggerFactory.getLogger(BonSortieSydoniaServiceImpl.class);
    
    @Autowired
    private BonSortieSydoniaRepository bonSortieSydoniaRepository;
    
    @Autowired
    private DeclarationRepository declarationRepository;
    @Override
    public List<BonSortieSydoniaDto> findAll() {
        return bonSortieSydoniaRepository.findAll().stream()
               .map(Mapper::toBonSortieSydoniaDto)
               .collect(Collectors.toList());
    }
    @Override
    public BonSortieSydoniaDto findByUuid(String uuid) {
        return Mapper.toBonSortieSydoniaDto(bonSortieSydoniaRepository.findByUuid(uuid)
               .orElseThrow(() -> new ResourceAccessException("BonSortieSydonia not found")));
    }
    @Override
    public BonSortieSydoniaDto save(BonSortieSydoniaDto dto) {
        BonSortieSydonia bonSortieSydonia = new BonSortieSydonia();
      
        bonSortieSydonia.setRefbonsortie(dto.getRefbonsortie());
        bonSortieSydonia.setDateEmission(dto.getDateEmission());
        bonSortieSydonia.setDateSortie(dto.getDateSortie());
        
        if (dto.getDeclarationUuid() != null) {
            Optional<Declaration> declaration = declarationRepository.findByUuid(dto.getDeclarationUuid());
            declaration.ifPresent(bonSortieSydonia::setDeclaration);
        }
        
        BonSortieSydonia savedEntity = bonSortieSydoniaRepository.save(bonSortieSydonia);
        return Mapper.toBonSortieSydoniaDto(savedEntity);
        }
    @Override
    public BonSortieSydoniaDto update(String uuid, BonSortieSydoniaDto dto) {
        BonSortieSydonia bonSortieSydonia = bonSortieSydoniaRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceAccessException("BonSortieSydonia not found"));
        
        bonSortieSydonia.setRefbonsortie(dto.getRefbonsortie());
        bonSortieSydonia.setDateEmission(dto.getDateEmission());
        bonSortieSydonia.setDateSortie(dto.getDateSortie());
         
        if(dto.getDeclarationUuid() != null){
            Optional<Declaration> declaration = declarationRepository.findByUuid(dto.getDeclarationUuid());
            if (declaration.isPresent()) {
                bonSortieSydonia.setDeclaration(declaration.get());
            }
        }
        BonSortieSydonia updatedEntity = bonSortieSydoniaRepository.save(bonSortieSydonia);
        return Mapper.toBonSortieSydoniaDto(updatedEntity);
    }
    @Override
    public void delete(String uuid) {
        BonSortieSydonia bonSortieSydonia = bonSortieSydoniaRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceAccessException("BonSortieSydonia not found"));
        bonSortieSydoniaRepository.delete(bonSortieSydonia);
    }
    @Override
    public List<BonSortieSydoniaDto> findByDeclarationUuid(String declarationUuid) {
        return bonSortieSydoniaRepository.findByDeclarationUuid(declarationUuid).stream()
                .map(Mapper::toBonSortieSydoniaDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<BonSortieSydoniaDto> findByDateEmissionBetween(Date dateDebut, Date dateFin) {
        return bonSortieSydoniaRepository.findByDateEmissionBetween(dateDebut, dateFin).stream()
                .map(Mapper::toBonSortieSydoniaDto)
                .collect(Collectors.toList());
    }
    @Override
    public List<BonSortieSydoniaDto> findByDateSortieBetween(Date dateDebut, Date dateFin) {
        return bonSortieSydoniaRepository.findByDateSortieBetween(dateDebut, dateFin).stream()
                .map(Mapper::toBonSortieSydoniaDto)
                .collect(Collectors.toList());
    }

    @Override
    public BonSortieSydoniaDto findByRefbonsortie(String refbonsortie) {
        return Mapper.toBonSortieSydoniaDto(bonSortieSydoniaRepository.findByRefbonsortie(refbonsortie)
                .orElseThrow(() -> new ResourceAccessException("BonSortieSydonia with refbonsortie " + refbonsortie + " not found")));
    }
    @Override
    public List<BonSortieSydoniaDto> findRecentBons(int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -days);
        Date startDate = calendar.getTime();
        
        return bonSortieSydoniaRepository.findRecentBons(startDate).stream()
                .map(Mapper::toBonSortieSydoniaDto)
                .collect(Collectors.toList());
    }
}
