package schedule_parc.serviceImpl;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.util.StringUtils;
import schedule_parc.domain.BonCompagnie;
import schedule_parc.domain.Declaration;
import schedule_parc.domain.StoredFile;
import schedule_parc.dto.BonCompagnieDto;
import schedule_parc.dto.StoredFileDto;
import schedule_parc.mapper.Mapper;
import schedule_parc.repository.BonCompagnieRepository;
import schedule_parc.repository.DeclarationRepository;
import schedule_parc.repository.StoredFilesRepository;
import schedule_parc.service.BonCompagnieService;
import schedule_parc.service.StoredFileService;

import java.util.Optional;

@Service
public class BonCompagnieServiceImpl  implements BonCompagnieService{

	private static final Logger log = LoggerFactory.getLogger(BonCompagnieServiceImpl.class);
	@Autowired
    private BonCompagnieRepository bonCompagnieRepository;
	
	@Autowired
	private StoredFileService storedFileService;
	@Autowired
	private DeclarationRepository declarationRepository;
	 @Autowired
	 private StoredFilesRepository storedFilesRepository;
	@Override
	public List<BonCompagnieDto> findAll() {
		return bonCompagnieRepository.findAll().stream()
			       .map(Mapper::toBonCompagnieDto)
			       .collect(Collectors.toList());
	}
	@Override
	public BonCompagnieDto findByUuid(String uuid) {
		return Mapper.toBonCompagnieDto(bonCompagnieRepository.findByUuid(uuid)
			       .orElseThrow(() -> new ResourceAccessException("Declaration not found")));
	}
	@Override
	public BonCompagnieDto save(BonCompagnieDto dto) {
	    
	    // 🔥 VALIDATIONS - SEULEMENT LES CHAMPS OBLIGATOIRES
	    if (dto.getCompagnie() == null || dto.getCompagnie().trim().isEmpty()) {
	        throw new IllegalArgumentException("Le nom de la compagnie est obligatoire");
	    }
	    
	    if (dto.getDateEmission() == null) {
	        throw new IllegalArgumentException("La date d'émission est obligatoire");
	    }
	    
	    if (dto.getDateValidite() == null) {
	        throw new IllegalArgumentException("La date de validité est obligatoire");
	    }
	    
	    if (dto.getTypeLivraison() == null || dto.getTypeLivraison().trim().isEmpty()) {
	        throw new IllegalArgumentException("Le type de livraison est obligatoire");
	    }
	    
	    // Validation des dates
	    if (dto.getDateValidite().before(dto.getDateEmission())) {
	        throw new IllegalArgumentException("La date de validité doit être postérieure à la date d'émission");
	    }
	    
	    BonCompagnie bonCompagnie;
	    
	    // Gestion UUID
	    if (dto.getUuid() != null && !dto.getUuid().trim().isEmpty()) {
	        // MISE À JOUR
	        Optional<BonCompagnie> existing = bonCompagnieRepository.findByUuid(dto.getUuid());
	        if (existing.isPresent()) {
	            bonCompagnie = existing.get();
	        } else {
	            throw new IllegalArgumentException("BonCompagnie non trouvé avec l'UUID: " + dto.getUuid());
	        }
	    } else {
	        // CRÉATION
	        bonCompagnie = new BonCompagnie();
	    }
	    
	    // ✅ CHAMPS OBLIGATOIRES
	    bonCompagnie.setCompagnie(dto.getCompagnie().trim());
	    bonCompagnie.setDateEmission(dto.getDateEmission());
	    bonCompagnie.setDateValidite(dto.getDateValidite());
	    bonCompagnie.setTypeLivraison(dto.getTypeLivraison().trim());
	    
	    // ✅ RÉFÉRENCE COMPAGNIE - FACULTATIF
	    if (dto.getRefCompagnie() != null && !dto.getRefCompagnie().trim().isEmpty()) {
	        bonCompagnie.setRefCompagnie(dto.getRefCompagnie().trim());
	        System.out.println("✅ Référence compagnie définie: " + dto.getRefCompagnie());
	    } else {
	        bonCompagnie.setRefCompagnie(null); // Explicitly set to null if empty
	        System.out.println("ℹ️ Aucune référence compagnie fournie (facultatif)");
	    }
	    
	    // Connaissement (facultatif aussi)
	    if (dto.getConnaissement() != null && !dto.getConnaissement().trim().isEmpty()) {
	        bonCompagnie.setConnaissement(dto.getConnaissement().trim());
	    } else {
	        bonCompagnie.setConnaissement(null);
	    }
	    
	    // Déclaration (obligatoire)
	    if (dto.getDeclarationUuid() != null) {
	        Optional<Declaration> declaration = declarationRepository.findByUuid(dto.getDeclarationUuid());
	        if (declaration.isPresent()) {
	            bonCompagnie.setDeclation(declaration.get());
	        } else {
	            throw new IllegalArgumentException("Déclaration non trouvée avec l'UUID: " + dto.getDeclarationUuid());
	        }
	    }
	    
	    // ✅ FICHIER - FACULTATIF
	    if (dto.getFileUuid() != null && !dto.getFileUuid().trim().isEmpty()) {
	        Optional<StoredFile> storedFile = storedFilesRepository.findByUuid(dto.getFileUuid());
	        if (storedFile.isPresent()) {
	            bonCompagnie.setFile(storedFile.get());
	            System.out.println("✅ Fichier attaché: " + dto.getFileUuid());
	        } else {
	            System.out.println("⚠️ Fichier non trouvé avec UUID: " + dto.getFileUuid());
	            // Ne pas bloquer, juste log
	        }
	    } else {
	        bonCompagnie.setFile(null); // Explicitly set to null if no file
	        System.out.println("ℹ️ Aucun fichier attaché (facultatif)");
	    }
	    
	    try {
	        BonCompagnie savedEntity = bonCompagnieRepository.save(bonCompagnie);
	        System.out.println("✅ Bon compagnie sauvegardé avec UUID: " + savedEntity.getUuid());
	        return Mapper.toBonCompagnieDto(savedEntity);
	    } catch (Exception e) {
	        System.err.println("❌ Erreur lors de la sauvegarde: " + e.getMessage());
	        throw new RuntimeException("Erreur lors de la sauvegarde du bon de compagnie: " + e.getMessage(), e);
	    }
	}
	@Override
	public BonCompagnieDto update(String uuid, BonCompagnieDto dto) {
		BonCompagnie boncompagnie= bonCompagnieRepository.findByUuid(uuid)
				.orElseThrow(() -> new ResourceAccessException("boncompagnie not found"));
		boncompagnie.setRefCompagnie(dto.getRefCompagnie());
		boncompagnie.setDateEmission(dto.getDateEmission());
		boncompagnie.setDateValidite(dto.getDateValidite());
		boncompagnie.setTypeLivraison(dto.getTypeLivraison());
		boncompagnie.setCompagnie(dto.getCompagnie());
        boncompagnie.setConnaissement(dto.getConnaissement());
         
         if(dto.getDeclarationUuid() != null){
             Optional<Declaration> declaration = declarationRepository.findByUuid(dto.getDeclarationUuid());
             if (declaration.isPresent()) {
            	 boncompagnie.setDeclation(declaration.get());
             }
         }
         if (dto.getFileUuid() != null) {
             Optional<StoredFile> storedFile = storedFilesRepository.findByUuid(dto.getFileUuid());
             if (storedFile.isPresent()) {
            	 boncompagnie.setFile(storedFile.get());
             }
         }
         BonCompagnie updatedEntity = bonCompagnieRepository.save(boncompagnie);
         return Mapper.toBonCompagnieDto(updatedEntity);
	}
	@Override
	public void delete(String uuid) {
		BonCompagnie boncompagnie=bonCompagnieRepository.findByUuid(uuid)
				.orElseThrow(() -> new ResourceAccessException("Declaration not found"));
		bonCompagnieRepository.delete(boncompagnie);
		
	}
	@Override
	public List<BonCompagnieDto> findByDeclarationUuid(String declarationUuid) {
		 List<BonCompagnie> bonCompagnieList = bonCompagnieRepository.findByDeclationUuid(declarationUuid);
		    return bonCompagnieList.stream()
		        .map(Mapper::toBonCompagnieDto)
		        .collect(Collectors.toList());
	}
	@Override
	public List<BonCompagnieDto> findByDateEmissionBetween(Date dateDebut, Date dateFin) {
		List<BonCompagnie> bonCompagnieList = bonCompagnieRepository.findByDateEmissionBetween(dateDebut, dateFin);
	    return bonCompagnieList.stream()
	        .map(Mapper::toBonCompagnieDto)
	        .collect(Collectors.toList());
	}
	@Override
	public List<BonCompagnieDto> findByTypeLivraison(String typeLivraison) {
		List<BonCompagnie> bonCompagnieList = bonCompagnieRepository.findByTypeLivraison(typeLivraison);
	    return bonCompagnieList.stream()
	        .map(Mapper::toBonCompagnieDto)
	        .collect(Collectors.toList());
	}
	@Override
	public BonCompagnieDto findByRefCompagnie(String refCompagnie) {
		BonCompagnie bonCompagnie = bonCompagnieRepository.findByRefCompagnie(refCompagnie)
		        .orElseThrow(() -> new ResourceAccessException("BonCompagnie with refCompagnie " + refCompagnie + " not found"));
		    return Mapper.toBonCompagnieDto(bonCompagnie);
	}
	@Override
	public List<BonCompagnieDto> findByCompagnie(String compagnie) {
		List<BonCompagnie> bonCompagnieList = bonCompagnieRepository.findByCompagnie(compagnie);
	    return bonCompagnieList.stream()
	        .map(Mapper::toBonCompagnieDto)
	        .collect(Collectors.toList());
	}
	
	@Override
	public List<BonCompagnieDto> findByDateValiditeBetween(Date startDate, Date endDate) {
		List<BonCompagnie> bonCompagnieList = bonCompagnieRepository.findByDateValiditeBetween(startDate, endDate);
	    return bonCompagnieList.stream()
	        .map(Mapper::toBonCompagnieDto)
	        .collect(Collectors.toList());
	}
	
	    

	
}
