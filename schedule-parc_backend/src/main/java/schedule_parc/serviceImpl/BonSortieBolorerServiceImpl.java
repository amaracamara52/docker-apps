package schedule_parc.serviceImpl;


import java.io.IOException;
import java.sql.Driver;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.multipart.MultipartFile;

import schedule_parc.domain.DetailSBonSortiSydonia;
import schedule_parc.domain.StoredFile;
import schedule_parc.domain.BonSortieBolorer;
import schedule_parc.domain.Declaration;
import schedule_parc.dto.BonSortieBolorerDto;
import schedule_parc.dto.StoredFileDto;
import schedule_parc.mapper.Mapper;
import schedule_parc.repository.DetailsBonSortiSydoniaRepository;
import schedule_parc.repository.BonSortieBololerRepository;
import schedule_parc.repository.DeclarationRepository;
import schedule_parc.repository.DriverRepository;
import schedule_parc.repository.StoredFilesRepository;
import schedule_parc.service.BonSortieBolorerService;
import schedule_parc.service.StoredFileService;

@Service
public class BonSortieBolorerServiceImpl implements BonSortieBolorerService{
	private static final Logger log = LoggerFactory.getLogger(BonSortieBolorerServiceImpl.class);
	@Autowired
    private BonSortieBololerRepository bonSortieBolorerRepository;
    @Autowired
    private DeclarationRepository declarationRepository;
    @Autowired
    private StoredFileService storedFileService;
    @Autowired
	 private StoredFilesRepository storedFilesRepository;
	@Override
	public List<BonSortieBolorerDto> findAll() {
		return bonSortieBolorerRepository.findAll().stream()
	               .map(Mapper::toBonSortieBolorerDto)
	               .collect(Collectors.toList());
	}
	@Override
	public BonSortieBolorerDto findByUuid(String uuid) {
		return Mapper.toBonSortieBolorerDto(bonSortieBolorerRepository.findByUuid(uuid)
	               .orElseThrow(() -> new ResourceAccessException("BonSortieBolorer not found")));
	}
	@Override
	public BonSortieBolorerDto save(BonSortieBolorerDto dto) {
	    BonSortieBolorer bonSortieBolorer = new BonSortieBolorer();
	    
	    // ✅ CHAMP FACULTATIF - Seulement si non vide
	    if (dto.getRefbonsortie() != null && !dto.getRefbonsortie().trim().isEmpty()) {
	        bonSortieBolorer.setRefbonsortie(dto.getRefbonsortie());
	    }
	    
	    bonSortieBolorer.setDateEmission(dto.getDateEmission());
	    bonSortieBolorer.setDateValidite(dto.getDateValidite());
	    
	    if (dto.getDeclarationUuid() != null) {
	        Optional<Declaration> declaration = declarationRepository.findByUuid(dto.getDeclarationUuid());
	        declaration.ifPresent(bonSortieBolorer::setDeclation);
	    }
	    
	    // ✅ FICHIER - FACULTATIF
	    if (dto.getFileUuid() != null && !dto.getFileUuid().trim().isEmpty()) {
	        Optional<StoredFile> storedFile = storedFilesRepository.findByUuid(dto.getFileUuid());
	        if (storedFile.isPresent()) {
	        	bonSortieBolorer.setFile(storedFile.get());
	            System.out.println("✅ Fichier attaché: " + dto.getFileUuid());
	        } else {
	            System.out.println("⚠️ Fichier non trouvé avec UUID: " + dto.getFileUuid());
	            // Ne pas bloquer, juste log
	        }
	    } else {
	    	bonSortieBolorer.setFile(null); // Explicitly set to null if no file
	        System.out.println("ℹ️ Aucun fichier attaché (facultatif)");
	    }
	    
	    try {
	    	BonSortieBolorer savedEntity = bonSortieBolorerRepository.save(bonSortieBolorer);
	        System.out.println("✅ Bon bolorer sauvegardé avec UUID: " + savedEntity.getUuid());
	        return Mapper.toBonSortieBolorerDto(savedEntity);
	    } catch (Exception e) {
	        System.err.println("❌ Erreur lors de la sauvegarde: " + e.getMessage());
	        throw new RuntimeException("Erreur lors de la sauvegarde du bon de bolorer: " + e.getMessage(), e);
	    }
	    
	   
	}

	// ✅ MODIFICATION 2: Modifier aussi la méthode update()

	@Override
	public BonSortieBolorerDto update(String uuid, BonSortieBolorerDto dto) {
	    BonSortieBolorer bonSortieBolorer = bonSortieBolorerRepository.findByUuid(uuid)
	            .orElseThrow(() -> new ResourceAccessException("BonSortieBolorer not found"));
	    
	    // ✅ CHAMP FACULTATIF - Seulement si non vide
	    if (dto.getRefbonsortie() != null && !dto.getRefbonsortie().trim().isEmpty()) {
	        bonSortieBolorer.setRefbonsortie(dto.getRefbonsortie());
	    }
	    
	    bonSortieBolorer.setDateEmission(dto.getDateEmission());
	    bonSortieBolorer.setDateValidite(dto.getDateValidite());
	     
	    if(dto.getDeclarationUuid() != null){
	        Optional<Declaration> declaration = declarationRepository.findByUuid(dto.getDeclarationUuid());
	        if (declaration.isPresent()) {
	            bonSortieBolorer.setDeclation(declaration.get());
	        }
	    }
	    
	    // ✅ CHAMP FACULTATIF - Seulement si non vide
	    if (dto.getFileUuid() != null && !dto.getFileUuid().trim().isEmpty()) {
	        Optional<StoredFile> storedFile = storedFilesRepository.findByUuid(dto.getFileUuid());
	        if (storedFile.isPresent()) {
	            bonSortieBolorer.setFile(storedFile.get());
	        }
	    }
	    
	    BonSortieBolorer updatedEntity = bonSortieBolorerRepository.save(bonSortieBolorer);
	    return Mapper.toBonSortieBolorerDto(updatedEntity);
	}
	@Override
    public void delete(String uuid) {
        BonSortieBolorer bonSortieBolorer = bonSortieBolorerRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceAccessException("BonSortieBolorer not found"));
        bonSortieBolorerRepository.delete(bonSortieBolorer);
    }

    @Override
    public List<BonSortieBolorerDto> findByDeclarationUuid(String declarationUuid) {
        return bonSortieBolorerRepository.findByDeclationUuid(declarationUuid).stream()
                .map(Mapper::toBonSortieBolorerDto)
                .collect(Collectors.toList());
    }
    @Override
    public List<BonSortieBolorerDto> findByDateEmissionBetween(Date dateDebut, Date dateFin) {
        return bonSortieBolorerRepository.findByDateEmissionBetween(dateDebut, dateFin).stream()
                .map(Mapper::toBonSortieBolorerDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<BonSortieBolorerDto> findByDateValiditeBetween(Date dateDebut, Date dateFin) {
        return bonSortieBolorerRepository.findByDateValiditeBetween(dateDebut, dateFin).stream()
                .map(Mapper::toBonSortieBolorerDto)
                .collect(Collectors.toList());
    }
	@Override
    public BonSortieBolorerDto findByRefbonsortie(String refbonsortie) {
        return Mapper.toBonSortieBolorerDto(bonSortieBolorerRepository.findByRefbonsortie(refbonsortie)
                .orElseThrow(() -> new ResourceAccessException("BonSortieBolorer with refbonsortie " + refbonsortie + " not found")));
    }

    @Override
    public List<BonSortieBolorerDto> findValidBons() {
        Date currentDate = new Date();
        return bonSortieBolorerRepository.findValidBons(currentDate).stream()
                .map(Mapper::toBonSortieBolorerDto)
                .collect(Collectors.toList());
    }
	
	
}