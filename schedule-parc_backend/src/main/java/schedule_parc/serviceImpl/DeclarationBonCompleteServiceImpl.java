package schedule_parc.serviceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.client.ResourceAccessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Arrays;

import reactor.core.publisher.Mono;
import schedule_parc.apiConsumer.ApiConsumerSydonia;
import schedule_parc.dto.DeclarantDto;
import schedule_parc.dto.DeclarationBonCompleteDto;
import schedule_parc.dto.BonSortieSydoniaInfoDto;
import schedule_parc.dto.PageDataDto;
import schedule_parc.domain.Declaration;
import schedule_parc.domain.BonSortieSydonia;
import schedule_parc.domain.DetailSBonSortiSydonia;
import schedule_parc.domain.Utilisateur;
import schedule_parc.dto.sydonia.DeclarationDto;
import schedule_parc.enume.EnumStatut;
import schedule_parc.service.DeclarationBonCompleteService;
import schedule_parc.serviceImpl.UtilisateurServiceImpl;
import schedule_parc.repository.DeclarationRepository;
import schedule_parc.repository.BonSortieSydoniaRepository;
import schedule_parc.repository.DetailsBonSortiSydoniaRepository;
import schedule_parc.mapper.Mapper;
import schedule_parc.dto.sydonia.BonDeSortieDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.text.SimpleDateFormat;
@Service
public class DeclarationBonCompleteServiceImpl implements DeclarationBonCompleteService {
	private static final Logger log = LoggerFactory.getLogger(DeclarationBonCompleteServiceImpl.class);

    @Autowired
    private DeclarationRepository declarationRepository;

    @Autowired
    private BonSortieSydoniaRepository bonSortieSydoniaRepository;

    @Autowired
    private DetailsBonSortiSydoniaRepository detailsBonSortiSydoniaRepository;

    @Autowired
    private ApiConsumerSydonia apiConsumerSydonia;
	
    @Autowired
    private UtilisateurServiceImpl utilisateurService;
	 @Override
    public DeclarationBonCompleteDto creerDeclarationBonComplete(DeclarationBonCompleteDto declarationBonDto) {
		try {
            log.info("=== CRÉATION DECLARATION BON COMPLETE - DÉBUT ===");
        
            // Validation - comme votre validateDeclaration()
            validateDeclaration(declarationBonDto);
			 Declaration declaration = new Declaration();
            declaration.setRefDeclarant(declarationBonDto.getRefDeclarant());
           declaration.setAnnee(declarationBonDto.getAnnee());
            declaration.setQuitance(declarationBonDto.getNumeroQuittance());
           // declaration.setNumbl(Integer.parseInt(declarationBonDto.getNumbl()));
            declaration.setNumLiquidation(declarationBonDto.getRefLiquidation());
            declaration.setMontant(declarationBonDto.getMontant());
			declaration.setDeclarant(utilisateurService.getCurentUtilisateur().getDeclarant());
			 Declaration declarationSave = declarationRepository.save(declaration);
			  if(declarationBonDto.getBonsortieSydonia() != null && !declarationBonDto.getBonsortieSydonia().isEmpty()){
				  
				 BonSortieSydonia bonSortieSydonia = new BonSortieSydonia();
	                bonSortieSydonia.setDeclaration(declarationSave);
	                bonSortieSydonia.setDateSortie(declarationBonDto.getBonsortieSydonia().get(0).getDateBonSortie());
	                bonSortieSydonia.setRefbonsortie(declarationBonDto.getBonsortieSydonia().get(0).getNumeroBonsortie());
	                BonSortieSydonia bonSortieSydoniaSave = bonSortieSydoniaRepository.save(bonSortieSydonia);

                // Logique DetailSBonSortiSydonia 
	                if(declarationBonDto.getBonsortieSydonia().get(0).getDetailBonSorties() != null && 
	                        !declarationBonDto.getBonsortieSydonia().get(0).getDetailBonSorties().isEmpty()){
	                         
	                         declarationBonDto.getBonsortieSydonia().get(0).getDetailBonSorties().forEach(detail -> {
	                             DetailSBonSortiSydonia detailSBonSortiSydonia = new DetailSBonSortiSydonia();
	                             detailSBonSortiSydonia.setBonsortieSydonia(bonSortieSydoniaSave);

	                             detailSBonSortiSydonia.setStatus(EnumStatut.BonSortie);

	                             detailSBonSortiSydonia.setNumConteneur(detail.getNumConteneur());
	                             detailSBonSortiSydonia.setRefBonsortie(bonSortieSydoniaSave.getRefbonsortie());

	                             detailSBonSortiSydonia.setTitreTransport(detail.getTitreTransport());

	                             detailSBonSortiSydonia.setTypeConteneur(detail.getTypeConteneur());
	                             detailsBonSortiSydoniaRepository.save(detailSBonSortiSydonia);
	                         });
	                     }
	                 }
	                 
			  
		        Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
		        log.info("=== CRÉATION DECLARATION BON COMPLETE - SUCCÈS ===");
		        return Mapper.toDeclarationBonCompleteDto(declarationSave, utilisateurCourant);
		        
		    } catch (Exception e) {
		        log.error("Erreur lors de la création de la déclaration bon complete", e);
		        throw new RuntimeException("Erreur lors de la création de la déclaration bon complete", e);
		    }
		}
	  
    @Override
    public DeclarationBonCompleteDto getDeclarationBonCompleteById(String uuid) {
        try {
            log.info("=== RÉCUPÉRATION DECLARATION BON COMPLETE - UUID: {} ===", uuid);
        
            Declaration declaration = declarationRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceAccessException("Declaration not found"));
            
           
            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            
            return Mapper.toDeclarationBonCompleteDto(declaration, utilisateurCourant);
            
        } catch (Exception e) {
            log.error("Erreur lors de la récupération de la déclaration bon complete", e);
            throw new RuntimeException("Erreur lors de la récupération de la déclaration bon complete", e);
        }
    }

	@Override
    public DeclarationBonCompleteDto modifierDeclarationBonComplete(String uuid, DeclarationBonCompleteDto declarationBonDto) {
        try {
            log.info("=== MODIFICATION DECLARATION BON COMPLETE - UUID: {} ===", uuid);
    
            Declaration existing = declarationRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceAccessException("Declaration not found"));
            
            existing.setRefDeclarant(declarationBonDto.getRefDeclarant());
            existing.setAnnee(declarationBonDto.getAnnee());
            existing.setQuitance(declarationBonDto.getNumeroQuittance());
            //existing.setNumbl(Integer.parseInt(declarationBonDto.getNumbl()));
            existing.setNumLiquidation(declarationBonDto.getRefLiquidation());
            existing.setMontant(declarationBonDto.getMontant());
            Declaration declarationSave = declarationRepository.save(existing);
            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            return Mapper.toDeclarationBonCompleteDto(declarationSave, utilisateurCourant);
            
        } catch (Exception e) {
            log.error("Erreur lors de la modification de la déclaration bon complete", e);
            throw new RuntimeException("Erreur lors de la modification de la déclaration bon complete", e);
        }
    }
	@Override
    public List<DeclarationBonCompleteDto> getAllDeclarationsBonComplete() {
        try {
            log.info("=== RÉCUPÉRATION TOUTES DECLARATIONS BON COMPLETE ===");
            
            String declarantUuid = utilisateurService.getCurentUtilisateur().getDeclarant().getUuid();
            List<Declaration> declarations = declarationRepository.findByDeclarantUuid(declarantUuid);
            
            List<DeclarationBonCompleteDto> declarationBonCompleteDtos = new ArrayList<>();
            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            declarations.forEach(d -> declarationBonCompleteDtos.add(
                Mapper.toDeclarationBonCompleteDto(d, utilisateurCourant)
            ));
            
            return declarationBonCompleteDtos;
            
        } catch (Exception e) {
            log.error("Erreur lors de la récupération de toutes les déclarations bon complete", e);
            throw new RuntimeException("Erreur lors de la récupération de toutes les déclarations bon complete", e);
        }
    }
	@Override
    public void supprimerDeclarationBonComplete(String uuid) {
        try {
            log.info("=== SUPPRESSION DECLARATION BON COMPLETE - UUID: {} ===", uuid);
            Declaration declaration = declarationRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceAccessException("Declaration not found"));
            declarationRepository.delete(declaration);
            
            log.info("Déclaration bon complete supprimée avec succès: {}", uuid);
            
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de la déclaration bon complete", e);
            throw new RuntimeException("Erreur lors de la suppression de la déclaration bon complete", e);
        }
    }
	private void validateDeclaration(DeclarationBonCompleteDto dto) {
        if(dto.getAnnee() != null && dto.getAnnee().after(new Date())) {
            throw new ResourceAccessException("L'année ne peut pas être dans le futur");
        }
    }
	@Override
	public DeclarationBonCompleteDto findByRefDeclarant(String refDeclarant) {
	    Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
	    DeclarationBonCompleteDto declarationDto = new DeclarationBonCompleteDto();
	    
	    try {
	        // Bloquer et attendre le résultat
	        DeclarationDto dec = apiConsumerSydonia.getDeclaration(refDeclarant).block();
	        
	        if (dec != null) {
	            //declarationDto.setDateLiquidation(dec.getDateLiquidation());
	            declarationDto.setDateLiquidation(dec.getDateLiquidation());
	            declarationDto.setDateQuittance(dec.getDateQuittance());
	            declarationDto.setMontant(dec.getMontant());
	            declarationDto.setRefDeclarant(refDeclarant);
	            declarationDto.setNumeroQuittance(dec.getNumeroQuittance());
	            declarationDto.setRefLiquidation(dec.getRefLiquidation());
                declarationDto.setCodeDeclarant(dec.getCodeDeclarant());
                declarationDto.setNif(dec.getCodeEntreprise());
	            //declarationDto.setBonsortieSydonia(dec.getNumeroBonSortie());
	            //declarationDto.setNumeroBonSortie(dec.getNumeroBonSortie());
	            declarationDto.setUser(Mapper.toUserInfoDto(utilisateurCourant));
	            try {
	                List<BonDeSortieDto> bonsSortie = apiConsumerSydonia.getBonDeSortie(refDeclarant)
	                    .collectList()
	                    .block();
	                
	                if (bonsSortie != null && !bonsSortie.isEmpty()) {
	                    log.info("Bons de sortie récupérés: {}", bonsSortie.size());
	                    
	                    // ✅ UTILISEZ LE MAPPER :
	                    List<BonSortieSydoniaInfoDto> bonsConverted = Mapper.toBonSortieSydoniaInfoDtoList(bonsSortie);
	                    declarationDto.setBonsortieSydonia(bonsConverted);


	                    
	                    log.info("Bons convertis via Mapper: {}", bonsConverted.size());
	                }  
	                } catch (Exception e) {
	                log.warn("Erreur lors de la récupération des bons de sortie: {}", e.getMessage());
	            }
	        }
	        
	    } catch (Exception e) {
	        log.error("Erreur lors de la récupération de la déclaration", e);
	        throw new RuntimeException("Impossible de récupérer la déclaration", e);
	    }
	    return declarationDto;
	}
@Override
    public List<DeclarationBonCompleteDto> findByAnnee(Date annee) {
        List<Declaration> declarations = declarationRepository.findByAnnee(annee);
        List<DeclarationBonCompleteDto> declarationDtos = new ArrayList<>();
        Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
        
        declarations.forEach(d -> declarationDtos.add(
            Mapper.toDeclarationBonCompleteDto(d, utilisateurCourant)
        ));
        
        return declarationDtos;
    }
@Override
public PageDataDto<DeclarationBonCompleteDto> rechercheGlobale(String key, Date dateDebut, Date dateFin, int page, int size) {
    try {
        PageDataDto<DeclarationBonCompleteDto> pageData = new PageDataDto<>();

        String declarantUuid = utilisateurService.getCurentUtilisateur().getDeclarant().getUuid();

        Pageable pageable = PageRequest.of(page, size, Sort.by("annee").descending());

        // 🔥 AJOUT : CONVERSION DES DATES EN STRING POUR POSTGRESQL
        String dateDebutStr = null;
        String dateFinStr = null;
        
        if (dateDebut != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            dateDebutStr = sdf.format(dateDebut);
        }
        
        if (dateFin != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            dateFinStr = sdf.format(dateFin);
        }

        Page<Declaration> pageDeclarations;

        if (key == null && dateDebut == null && dateFin == null) {
            pageDeclarations = declarationRepository.findByDeclarantUuid1(declarantUuid, pageable);
        }
        else if (key != null && dateDebut == null && dateFin == null) {
            pageDeclarations = declarationRepository.findByKeyAndDeclarantUuid(key.toLowerCase(), declarantUuid, pageable);
        }
        else if (key == null && (dateDebut != null || dateFin != null)) {
            // 🔥 MODIFIÉ : Utilise les String au lieu des Date
            pageDeclarations = declarationRepository.findByDateRangeAndDeclarantUuid(dateDebutStr, dateFinStr, declarantUuid, pageable);
        }
        else {
            // 🔥 MODIFIÉ : Utilise les String au lieu des Date
            pageDeclarations = declarationRepository.findByKeyAndDateRangeAndDeclarantUuid(key, dateDebutStr, dateFinStr, declarantUuid, pageable);
        }

        List<DeclarationBonCompleteDto> declarationDtos = new ArrayList<>();
        Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();

        pageDeclarations.getContent().forEach(declaration -> {
            declarationDtos.add(Mapper.toDeclarationBonCompleteDto(declaration, utilisateurCourant));
        });

        pageData.setData(declarationDtos);
        pageData.getPage().setPageNumber(page);
        pageData.getPage().setSize(size);
        pageData.getPage().setTotalElements(pageDeclarations.getTotalElements());
        pageData.getPage().setTotalPages(pageDeclarations.getTotalPages());

        return pageData;

    } catch (Exception e) {
        log.error("Erreur lors de la recherche globale", e);
        throw new RuntimeException("Erreur lors de la recherche globale", e);
    }
}
}