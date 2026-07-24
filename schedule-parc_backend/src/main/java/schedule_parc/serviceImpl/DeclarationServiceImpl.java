package schedule_parc.serviceImpl;

import java.util.Date;
import java.text.SimpleDateFormat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import schedule_parc.dto.PageDataDto;
import org.springframework.data.domain.Sort;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;


// Imports pour Reactor (Flux)
import reactor.core.publisher.Flux;

// Imports pour vos DTOs et API
import schedule_parc.dto.sydonia.BonDeSortieDto;
import schedule_parc.apiConsumer.ApiConsumerSydonia;

// Imports pour vos exceptions personnalisées
import schedule_parc.exception.DuplicateResourceException;
import schedule_parc.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import schedule_parc.domain.BonSortieSydonia;
import schedule_parc.domain.ConteneurAffectation;
import schedule_parc.domain.Declarant;
import schedule_parc.domain.Utilisateur;
import schedule_parc.domain.Declaration;
import schedule_parc.domain.DetailAffectationConteneur;
import schedule_parc.domain.DetailSBonSortiSydonia;
import schedule_parc.dto.DeclarationDto;
import schedule_parc.enume.EnumStatut;
import schedule_parc.enume.EnumRole;
import schedule_parc.mapper.Mapper;
import schedule_parc.repository.BonSortieSydoniaRepository;
import schedule_parc.repository.DeclarantRepository;
import schedule_parc.repository.DeclarationRepository;
import schedule_parc.repository.DetailAffectationConteneurRepository;
import schedule_parc.repository.DetailsBonSortiSydoniaRepository;
import schedule_parc.repository.ConteneurAffectationRepository;
import schedule_parc.service.DeclarationService;
import java.math.BigDecimal;
import java.util.Set;
import java.util.HashSet;
import schedule_parc.dto.BonSortieSydoniaDto;
import schedule_parc.dto.DetailBonSortieSidonyaDto;
import org.springframework.transaction.annotation.Transactional;
@Service
public class DeclarationServiceImpl implements DeclarationService {
	   @Autowired
	   private DeclarationRepository declarationRepository;
	   @Autowired
	   private DetailAffectationConteneurRepository detailAffectationConteneurRepository;
	   @Autowired
	   private ConteneurAffectationRepository ConteneurRepository;
	   @Autowired
	   private DeclarantRepository declarantRepository;
	   @Autowired
	    private ConteneurAffectationRepository conteneurAffectationRepository;
	   @Autowired
	    private ApiConsumerSydonia apiConsumerSydonia;
	   @Autowired
	   private BonSortieSydoniaRepository bonSortieSydoniaRepository;
	   @Autowired
	   private DetailsBonSortiSydoniaRepository detailsBonSortiSydoniaRepository;
	   @Autowired
	   private UtilisateurServiceImpl utilisateurService;
	   private void validateDeclaration(DeclarationDto dto) {
		    // Validation de l'année
		    if (dto.getAnnee() != null && dto.getAnnee().after(new Date())) {
		        throw new ResourceAccessException("L'année ne peut pas être dans le futur");
		    }

		    // Validation des champs obligatoires de la déclaration
		    if (dto.getRefDeclarant() == null || dto.getRefDeclarant().trim().isEmpty()) {
		        throw new IllegalArgumentException("La référence du déclarant est obligatoire");
		    }

		    if (dto.getAnnee() == null) {
		        throw new IllegalArgumentException("L'année de la déclaration est obligatoire");
		    }

		    // Validation obligatoire du bon de sortie Sydonia
		    if (dto.getBonSortieSydoniaDto() == null) {
		        throw new IllegalArgumentException("Le bon de sortie Sydonia doit être sélectionné");
		    }

		    // Utilisez le type exact de votre DTO
		    var bonDto = dto.getBonSortieSydoniaDto();

		    // Validation des champs du bon de sortie
		    if (bonDto.getRefbonsortie() == null || bonDto.getRefbonsortie().trim().isEmpty()) {
		        throw new IllegalArgumentException("La référence du bon de sortie est obligatoire");
		    }


		    // Validation obligatoire des détails/conteneurs
		    if (bonDto.getDetailBonSortieSidonyaDtos() == null || bonDto.getDetailBonSortieSidonyaDtos().isEmpty()) {
		        throw new IllegalArgumentException("Attendez que vos conteneur soit afficher avant de valider");
		    }

		    // Validation de chaque détail/conteneur
		    for (int i = 0; i < bonDto.getDetailBonSortieSidonyaDtos().size(); i++) {
		        var detail = bonDto.getDetailBonSortieSidonyaDtos().get(i);
		        String prefix = "Conteneur " + (i + 1) + ": ";

		        if (detail.getNumConteneur() == null || detail.getNumConteneur().trim().isEmpty()) {
		            throw new IllegalArgumentException(prefix + "Le numéro de conteneur est obligatoire");
		        }

		        if (detail.getTypeConteneur() == null || detail.getTypeConteneur().trim().isEmpty()) {
		            throw new IllegalArgumentException(prefix + "Le type de conteneur est obligatoire");
		        }

		        if (detail.getTitreTransport() == null || detail.getTitreTransport().trim().isEmpty()) {
		            throw new IllegalArgumentException(prefix + "Le titre de transport est obligatoire");
		        }
		    }

		    // Vérification des doublons de conteneurs dans la même déclaration
		    Set<String> containerNumbers = new HashSet<>();
		    for (var detail : bonDto.getDetailBonSortieSidonyaDtos()) {
		        String containerNum = detail.getNumConteneur().trim().toUpperCase();
		        if (containerNumbers.contains(containerNum)) {
		            throw new IllegalArgumentException("Le conteneur " + containerNum + " est en double dans la déclaration");
		        }
		        containerNumbers.add(containerNum);
		    }

		    // Validation des dates cohérentes
		    if (dto.getDateLiquidation().after(new Date())) {
		        throw new IllegalArgumentException("La date de liquidation ne peut pas être dans le futur");
		    }

		    
		    
		}
	   @Override
	   public DeclarationDto save(DeclarationDto dto) {
	       validateDeclaration(dto);
	       
	       // VÉRIFICATION DES DOUBLONS AVANT APPEL API
	       if (dto.getBonSortieSydoniaDto() != null && dto.getBonSortieSydoniaDto().getRefbonsortie() != null) {
	           String refBonSortie = dto.getBonSortieSydoniaDto().getRefbonsortie().trim();
	           
	           //  je Vérifie en local d'abord
	           Optional<BonSortieSydonia> existingBonSortie = bonSortieSydoniaRepository.findByRefbonsortie(refBonSortie);
	           
	           if (existingBonSortie.isPresent()) {
	               BonSortieSydonia existing = existingBonSortie.get();
	               Declaration existingDeclaration = existing.getDeclaration();
	               
	               throw new DuplicateResourceException(String.format(
	                   "Le bon de sortie '%s' est déjà utilisé dans la déclaration '%s' (Déclarant: %s)",
	                   refBonSortie,
	                   existingDeclaration.getRefDeclarant(),
	                   existingDeclaration.getDeclarant().getCodeDeclarant()
	               ));
	           }
	           
	           // je Vérifie aussi côté Sydonia si nécessaire
	           try {
	               Flux<BonDeSortieDto> bonsSydonia = apiConsumerSydonia.getBonDeSortie(refBonSortie);
	               List<BonDeSortieDto> bonsExistants = bonsSydonia.collectList().block();
	               
	               if (bonsExistants == null || bonsExistants.isEmpty()) {
	                   throw new ResourceNotFoundException("Le bon de sortie '" + refBonSortie + "' n'existe pas dans Sydonia");
	               }
	               
	               // Vous pouvez ajouter d'autres validations Sydonia ici
	               System.out.println("Bon de sortie validé côté Sydonia: " + refBonSortie);
	               
	           } catch (Exception e) {
	               System.err.println(" Erreur lors de la vérification Sydonia: " + e.getMessage());
	               
	           }
	       }
	       
	       // je Continuer avec la création si tout est OK
	       Declaration declaration = new Declaration();
	       declaration.setRefDeclarant(dto.getRefDeclarant());
	       declaration.setAnnee(dto.getAnnee());
	       declaration.setQuitance(dto.getQuitance());
	       declaration.setNumbl(Integer.parseInt(dto.getNumbl()));
	       declaration.setNumLiquidation(dto.getNumbl());
	       declaration.setMontant(dto.getMontant());
	       declaration.setCodeOffice(dto.getCodeOffice());
	       declaration.setOffice(dto.getOffice());
	       declaration.setDateLiquidation(dto.getDateLiquidation());
	       declaration.setDateQuittance(dto.getDateQuittance());
	       declaration.setDeclarant(utilisateurService.getCurentUtilisateur().getDeclarant());
	       
	       Declaration declarationSave = declarationRepository.save(declaration);
	       
	       if(dto.getBonSortieSydoniaDto() != null){
	           BonSortieSydonia bonSortieSydonia = new BonSortieSydonia();
	           bonSortieSydonia.setDeclaration(declarationSave);
	           bonSortieSydonia.setDateSortie(dto.getBonSortieSydoniaDto().getDateSortie());
	           bonSortieSydonia.setRefbonsortie(dto.getBonSortieSydoniaDto().getRefbonsortie());
	           BonSortieSydonia bonSortieSydoniaSave = bonSortieSydoniaRepository.save(bonSortieSydonia);

	           if(!dto.getBonSortieSydoniaDto().getDetailBonSortieSidonyaDtos().isEmpty()){
	               dto.getBonSortieSydoniaDto().getDetailBonSortieSidonyaDtos().forEach(detail -> {
	                   DetailSBonSortiSydonia detailSBonSortiSydonia = new DetailSBonSortiSydonia();
	                   detailSBonSortiSydonia.setBonsortieSydonia(bonSortieSydoniaSave);
	                   detailSBonSortiSydonia.setStatus(EnumStatut.BonSortie);
	                   detailSBonSortiSydonia.setNumConteneur(detail.getNumConteneur());
					   detailSBonSortiSydonia.setTypeConteneur(detail.getTypeConteneur());
	                   detailSBonSortiSydonia.setRefBonsortie(bonSortieSydoniaSave.getRefbonsortie());

	                   detailSBonSortiSydonia.setTitreTransport(detail.getTitreTransport());
	                   detailsBonSortiSydoniaRepository.save(detailSBonSortiSydonia);
	               });
	           }
	       }

	       return Mapper.toDeclarationDto(declarationSave);
	   }
	@Override
	public DeclarationDto update(String uuid, DeclarationDto dto) {
		Declaration existing = declarationRepository.findByUuid(uuid)
			       .orElseThrow(() -> new ResourceAccessException("Declaration not found"));
			   
			   existing.setRefDeclarant(dto.getRefDeclarant());
			   existing.setAnnee(dto.getAnnee());
			   existing.setQuitance(dto.getQuitance());
			   existing.setNumbl(Integer.parseInt(dto.getNumbl()));
			   existing.setNumLiquidation(dto.getNumLiquidation());
			   
			   if(dto.getDeclarant().getUuid() != null && !dto.getDeclarant().getUuid().isEmpty()) {
			       Declarant declarant = declarantRepository.findByUuid(dto.getDeclarant().getUuid())
			           .orElseThrow(() -> new ResourceAccessException("Declarant not found"));
			       existing.setDeclarant(declarant);
			   }
			   
			   return Mapper.toDeclarationDto(declarationRepository.save(existing));
	}

	@Transactional
	public void delete(String uuid) {
	    Declaration declaration = declarationRepository.findByUuid(uuid)
	        .orElseThrow(() -> new ResourceAccessException("Declaration not found"));

	    // Vérifier s'il y a des conteneurs déjà sortis
	    int conteneursSortis = conteneurAffectationRepository.countSortedContainersByDeclaration(uuid);

	    System.out.println("=== DEBUG SUPPRESSION ===");
	    System.out.println("Declaration UUID: " + uuid);
	    System.out.println("Conteneurs sortis: " + conteneursSortis);

	    if (conteneursSortis > 0) {
	        System.out.println("SUPPRESSION BLOQUÉE - Conteneurs déjà sortis détectés");
	        throw new IllegalStateException(
	            "Impossible de supprimer la déclaration : " +
	            conteneursSortis + " conteneur(s) sont déjà sortis du parc"
	        );
	    }

	    // Récupérer tous les conteneurs liés à cette déclaration
	    List<ConteneurAffectation> conteneurs = conteneurAffectationRepository.findByDeclarationUuid(uuid);
	    System.out.println("Conteneurs trouvés: " + conteneurs.size());

	    // Supprimer dans l'ordre des dépendances
	    for (ConteneurAffectation conteneur : conteneurs) {
	        // 1. Supprimer les détails d'affectation pour ce conteneur
	        List<DetailAffectationConteneur> details = detailAffectationConteneurRepository.findByConteneurUuid(conteneur.getUuid());
	        System.out.println("Détails trouvés pour conteneur " + conteneur.getUuid() + ": " + details.size());
	        
	        if (!details.isEmpty()) {
	            detailAffectationConteneurRepository.deleteAll(details);
	            System.out.println("Détails supprimés: " + details.size());
	        }
	        
	        // 2. Supprimer le conteneur
	        conteneurAffectationRepository.delete(conteneur);
	        System.out.println("Conteneur supprimé: " + conteneur.getUuid());
	    }
	    
	    // Forcer la synchronisation
	    detailAffectationConteneurRepository.flush();
	    conteneurAffectationRepository.flush();
	    
	    // 3. Supprimer la déclaration
	    declarationRepository.delete(declaration);
	    declarationRepository.flush();
	    
	    // Vérification finale
	    boolean exists = declarationRepository.existsByUuid(uuid);
	    System.out.println("Déclaration existe encore après suppression: " + exists);
	    
	    System.out.println("SUPPRESSION EFFECTUÉE");
	}
	private boolean hasContainersInSortieOrAttente(Declaration declaration) {
	    // Pour votre structure avec conteneur_affectation
	    // Si le statut boolean true signifie "actif" ou "en cours"
	    
	    // Option 1 : Via repository query
	    return conteneurAffectationRepository.existsByDeclarationUuidAndStatusTrue(
	        declaration.getUuid()
	    );
	    
	}

	@Override
	public DeclarationDto findByUuid(String uuid) {
		return Mapper.toDeclarationDto(declarationRepository.findByUuid(uuid)
			       .orElseThrow(() -> new ResourceAccessException("Declaration not found")));
	}


	@Override
	public DeclarationDto findByNumLiquidation(String numLiquidation) {
		   return Mapper.toDeclarationDto(declarationRepository.findByNumLiquidation(numLiquidation)
		       .orElseThrow(() -> new ResourceAccessException("Declaration not found with numLiquidation: " + numLiquidation)));
		}

	@Override
	public List<DeclarationDto> findByAnnee(Date annee) {
		return declarationRepository.findByAnnee(annee).stream()
		           .map(Mapper::toDeclarationDto)
		           .collect(Collectors.toList());
	}

	@Override
	public List<DeclarationDto> findByDeclarant(String declarantUuid) {
		Declarant declarant = declarantRepository.findByUuid(declarantUuid)
			       .orElseThrow(() -> new ResourceAccessException("Declarant not found"));
			   return declarationRepository.findByDeclarant(declarant).stream()
			       .map(Mapper::toDeclarationDto)
			       .collect(Collectors.toList());
	}

	@Override
	public DeclarationDto findByRefDeclarant(String refDeclarant) {
		return Mapper.toDeclarationDto(declarationRepository.findByRefDeclarant(refDeclarant)
		        .orElseThrow(() -> new ResourceAccessException("Declaration not found with refDeclarant: " + refDeclarant)));
		
	}

	@Override
	public DeclarationDto findByNumbl(int numbl) {
		return Mapper.toDeclarationDto(declarationRepository.findByNumbl(numbl)
		        .orElseThrow(() -> new ResourceAccessException("Declaration not found with numbl: " + numbl)));
		
	}

	@Override
	public List<DeclarationDto> findByQuitance(String quitance) {
		return declarationRepository.findByQuitance(quitance).stream()
		           .map(Mapper::toDeclarationDto)
		           .collect(Collectors.toList());
	}
	
@Override
	public PageDataDto<DeclarationDto> findAll(int page, int size) {
	    // Créer le PageDataDto vide comme dans rechercheGlobale
	    PageDataDto<DeclarationDto> pageData = new PageDataDto<>();
	    
	    Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
	    EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);

	    // Créer le Pageable avec tri comme dans rechercheGlobale
	    Pageable pageable = PageRequest.of(page, size, Sort.by("annee").descending());
	    Page<Declaration> declarationPage;

	    try {
	        switch (roleUtilisateur) {
	            case DG:
	            case DGA:
	            case CHEF_BUREAU_PARC:
	            case DIS:
	                // Le DG peut voir toutes les déclarations avec pagination
	                declarationPage = declarationRepository.findAll(pageable);
	                break;

	            case LIVREUR:
	                // Le déclarant ne voit que ses propres déclarations avec pagination
	                if (utilisateurCourant.getDeclarant() != null && utilisateurCourant.getDeclarant().getUuid() != null) {
	                    declarationPage = declarationRepository.findByDeclarantUuid(
	                        utilisateurCourant.getDeclarant().getUuid(), pageable);
	                } else {
	                    throw new RuntimeException("Utilisateur déclarant sans déclarant associé");
	                }
	                break;

	            default:
	                throw new RuntimeException("Rôle non supporté pour l'accès aux déclarations: " + roleUtilisateur);
	        }
	        
	        System.out.println("Résultats trouvés: " + declarationPage.getTotalElements());
	        
	    } catch (Exception e) {
	        System.err.println("ERREUR dans findAll: " + e.getMessage());
	        e.printStackTrace();
	        throw e;
	    }

	    // Convertir les entités en DTOs - MÊME FAÇON que rechercheGlobale
	    List<DeclarationDto> declarationDtos = new ArrayList<>();
	    declarationPage.getContent().forEach(declaration -> {
	        declarationDtos.add(Mapper.toDeclarationDto(declaration));
	    });

	    // Configurer les métadonnées de pagination - MÊME FAÇON que rechercheGlobale
	    pageData.setData(declarationDtos);
	    pageData.getPage().setPageNumber(page);
	    pageData.getPage().setSize(size);
	    pageData.getPage().setTotalElements(declarationPage.getTotalElements());
	    pageData.getPage().setTotalPages(declarationPage.getTotalPages());

	    return pageData;
	}
	@Override
	public PageDataDto<DeclarationDto> rechercheGlobale(String key, Date dateDebut, Date dateFin, int page, int size) {

	    PageDataDto<DeclarationDto> pageData = new PageDataDto<>();

	    Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
	    EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);
	    
	    // ✅ PAR celle-ci :
	    String declarantUuid = null;
	    if (roleUtilisateur == EnumRole.LIVREUR) {
	        declarantUuid = utilisateurCourant.getDeclarant().getUuid();
	    }
	    // Créer l'objet de pagination
	    Pageable pageable = PageRequest.of(page, size, Sort.by("annee").descending());
	    //CONVERSION DES DATES EN STRING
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
	    
	    //Variable pour stocker les résultats
	    Page<Declaration> pageDeclarations;

	    try {
	        // ✅ CHANGEMENT 2 : Ajouter la condition pour DG et CHEF_DE_PARC
	        if (roleUtilisateur == EnumRole.DG || roleUtilisateur == EnumRole.CHEF_BUREAU_PARC||roleUtilisateur == EnumRole.DGA||roleUtilisateur == EnumRole.DIS) {
	            // DG et CHEF_DE_PARC voient toutes les déclarations
	            if (key == null && dateDebut == null && dateFin == null) {
	                System.out.println("Route " + roleUtilisateur + ": Aucun filtre - Toutes les déclarations");
	                pageDeclarations = declarationRepository.findAll(pageable);
	            }
	            else if (key != null && dateDebut == null && dateFin == null) {
	                System.out.println("Route " + roleUtilisateur + ": Mot-clé seulement - Global");
	                pageDeclarations = declarationRepository.findByKeyGlobal(key.toLowerCase(), pageable);
	            }
	            else if (key == null && (dateDebut != null || dateFin != null)) {
	                System.out.println("Route " + roleUtilisateur + ": Dates seulement - Global");
	                pageDeclarations = declarationRepository.findByDateRangeGlobal(dateDebutStr, dateFinStr, pageable);
	            }
	            else {
	                System.out.println("Route " + roleUtilisateur + ": Mot-clé + dates - Global");
	                pageDeclarations = declarationRepository.findByKeyAndDateRangeGlobal(
	                    key.toLowerCase(), dateDebutStr, dateFinStr, pageable);
	            }
	        }
	        else if (roleUtilisateur == EnumRole.LIVREUR) {
	            // VOTRE CODE ORIGINAL EXACTEMENT COMME AVANT :
	            if (key == null && dateDebut == null && dateFin == null) {
	                //Aucun filtre, retourner toutes les déclarations de l'utilisateur
	                System.out.println("Route: Aucun filtre");
	                pageDeclarations = declarationRepository.findByDeclarantUuid1(declarantUuid, pageable);
	            }
	            else if (key != null && dateDebut == null && dateFin == null) {
	                // Seulement filtre par mot-clé
	                System.out.println("Route: Mot-clé seulement");
	                pageDeclarations = declarationRepository.findByKeyAndDeclarantUuid(key.toLowerCase(), declarantUuid, pageable);
	            }
	            else if (key == null && (dateDebut != null || dateFin != null)) {
	                // Seulement filtre par dates
	                System.out.println("Route: Dates seulement");
	                pageDeclarations = declarationRepository.findByDateRangeAndDeclarantUuid(dateDebutStr, dateFinStr, declarantUuid, pageable);
	            }
	            else {
	                // Filtres combinés (mot-clé + dates)
	                System.out.println("Route: Mot-clé + dates");
	                pageDeclarations = declarationRepository.findByKeyAndDateRangeAndDeclarantUuid(
	                    key.toLowerCase(), dateDebutStr, dateFinStr, declarantUuid, pageable);
	            }
	        }
	        else {
	            throw new RuntimeException("Rôle non supporté pour la recherche globale: " + roleUtilisateur);
	        }

	        System.out.println("Résultats trouvés: " + pageDeclarations.getTotalElements());

	    } catch (Exception e) {
	        System.err.println("ERREUR dans rechercheGlobale: " + e.getMessage());
	        e.printStackTrace();
	        throw e;
	    }
	    // Convertir les entités en DTOs
	    List<DeclarationDto> declarationDtos = new ArrayList<>();
	    pageDeclarations.getContent().forEach(declaration -> {
	        declarationDtos.add(Mapper.toDeclarationDto(declaration));
	    });

	    // Configurer les métadonnées de pagination
	    pageData.setData(declarationDtos);
	    pageData.getPage().setPageNumber(page);
	    pageData.getPage().setSize(size);
	    pageData.getPage().setTotalElements(pageDeclarations.getTotalElements());
	    pageData.getPage().setTotalPages(pageDeclarations.getTotalPages());

	    return pageData;
	}

	
}
