package schedule_parc.mapper;

import java.io.UnsupportedEncodingException;
import java.util.*;
import java.util.stream.Collectors;
import schedule_parc.dto.sydonia.BonDeSortieDto;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.text.SimpleDateFormat;
import java.util.Date;
import schedule_parc.domain.*;
import schedule_parc.dto.*;
import schedule_parc.enume.EnumRole;


public class Mapper {

	public static LangueDto toLangueDto(Langue langue) {
		LangueDto dto=new LangueDto();
		dto.setLibelle(langue.getLibelle());
		dto.setDescription(langue.getDescription());
		return dto;
	}
	//driver
	public static DriverDto todriverDto(Driver driver) {
	    DriverDto dto = new DriverDto();
	    
	    // UUID du driver
	    if (driver != null) {
	        dto.setUuid(driver.getUuid());
	        dto.setNumberPermis(driver.getNumberPermis());
	        dto.setDriver(driver.getDriver());
	        dto.setEntreprise(driver.getEntreprise());
	        // Gestion du declarant
	        if (driver.getDeclarant() != null) {
	            dto.setEntreprise(driver.getDeclarant().getEntrepriseDeclarant());
	        }
	        
	        // Gestion de l'utilisateur
	        if (driver.getUtilisateur() != null) {
	            dto.setUtilisateurUuid(driver.getUtilisateur().getUuid());
	            
	            // Construction du nom complet
	            String nom = driver.getUtilisateur().getNom();
	            String prenom = driver.getUtilisateur().getPrenom();
	            String nomComplet = (nom != null ? nom : "") + 
	                              (nom != null && prenom != null ? " " : "") + 
	                              (prenom != null ? prenom : "");
	            dto.setDriver(nomComplet.trim());
	        }
	        
	        // Gestion des langues
	        List<DriverLangue> driverLangues = driver.getDriverLangues();
	        if (driverLangues != null) {
	            List<DriverLangueDto> driverLangueDtos = new ArrayList<>();
	            driverLangues.forEach(driverlangue -> {
	                if (driverlangue != null) {
	                    driverLangueDtos.add(Mapper.toDriverLangueDto(driverlangue));
	                }
	            });
	            dto.setPreferredLanguage(driverLangueDtos);
	        }
	    }
	    
	    return dto;
	}
	
	// BonCompagnie 
    public static BonCompagnieDto toBonCompagnieDto(BonCompagnie bonCompagnie) {
    	if (bonCompagnie == null) {
            return null;
        }
        
        BonCompagnieDto dto = new BonCompagnieDto();
        dto.setUuid(bonCompagnie.getUuid());
        dto.setRefCompagnie(bonCompagnie.getRefCompagnie());
        dto.setDateEmission(bonCompagnie.getDateEmission());
        dto.setDateValidite(bonCompagnie.getDateValidite());
        dto.setTypeLivraison(bonCompagnie.getTypeLivraison());
        dto.setCompagnie(bonCompagnie.getCompagnie());
        //dto.setConnaissement(bonCompagnie.getDeclation().getBonSortieSydonia().getDetailSBonSortiSydonias().get(0).getTitreTransport());
        dto.setRefDeclaration(bonCompagnie.getDeclation().getRefDeclarant());
		dto.setDeclarationUuid(bonCompagnie.getDeclation().getUuid());
        if (bonCompagnie.getFile() != null) {
            dto.setFileUuid(bonCompagnie.getFile().getUuid());
            //dto.setFile(toStoredFileDto(bonCompagnie.getFile()));


			byte[] encodeBase64 = Base64.getEncoder().encode(bonCompagnie.getFile().getBytes());
			String base64Encoded;
			try {
				base64Encoded = new String(encodeBase64, "UTF-8");
				dto.setFile("data:"+bonCompagnie.getFile().getType()+";base64,"+base64Encoded);
			} catch (UnsupportedEncodingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        }
        
        return dto;
           
    }




	public static  ConteneurAffectationDto toConteneurAffectationForByBon(BonSortieSydonia bonSortieSydonia){
		ConteneurAffectationDto  dto = new ConteneurAffectationDto();
		dto.setQuittance(bonSortieSydonia.getDeclaration().getQuitance());
		dto.setReferenceBolorer(bonSortieSydonia.getDeclaration().getBonSortieBolorer().getRefbonsortie());
		dto.setReferenceCompagnie(bonSortieSydonia.getDeclaration().getBonCompagnie().getRefCompagnie());
		dto.setReference(bonSortieSydonia.getRefbonsortie());
		dto.setReferenceDeclaration(bonSortieSydonia.getDeclaration().getRefDeclarant());
		dto.setDeclarationUuid(bonSortieSydonia.getDeclaration().getUuid());
		List<DetailSBonSortiSydonia> detailSBonSortiSydonias = bonSortieSydonia.getDetailSBonSortiSydonias();
		List<DetailAffectationConteneurDto> detailAffectationConteneurDtos = new ArrayList<>();

		detailSBonSortiSydonias.forEach(detail -> {
			DetailAffectationConteneurDto tc = new DetailAffectationConteneurDto();
			tc.setNumeroConteneur(detail.getNumConteneur());
			tc.setTitreTransport(detail.getTitreTransport());
			tc.setTypeConteneur(detail.getTypeConteneur());

			if(detail.getDetailAffectationConteneur() != null){
				tc.setOld_selected(detail.getDetailAffectationConteneur().isSeleted());

			}

			if(detail.getDetailAffectationConteneur() == null){
				detailAffectationConteneurDtos.add(tc);
			}

		});

		dto.setDetailAffectationConteneurDtos(detailAffectationConteneurDtos);

		return dto;
	}

 // BonSortieBolorer 
    public static BonSortieBolorerDto toBonSortieBolorerDto(BonSortieBolorer bonSortieBolorer) {
    	if (bonSortieBolorer == null) {
            return null;
        }

        BonSortieBolorerDto dto = new BonSortieBolorerDto();
        dto.setUuid(bonSortieBolorer.getUuid());
        dto.setRefbonsortie(bonSortieBolorer.getRefbonsortie());
        dto.setDateEmission(bonSortieBolorer.getDateEmission());
        dto.setDateValidite(bonSortieBolorer.getDateValidite());
        if (bonSortieBolorer.getDeclation() != null) {
            dto.setDeclarationUuid(bonSortieBolorer.getDeclation().getUuid());
            dto.setRefDeclarantion(bonSortieBolorer.getDeclation().getRefDeclarant());
           
        }
        if (bonSortieBolorer.getFile() != null) {
            dto.setFileUuid(bonSortieBolorer.getFile().getUuid());
           // dto.setFile(toStoredFileDto(bonSortieBolorer.getFile()));

			byte[] encodeBase64 = Base64.getEncoder().encode(bonSortieBolorer.getFile().getBytes());
			String base64Encoded;
			try {
				base64Encoded = new String(encodeBase64, "UTF-8");
				dto.setFile("data:"+bonSortieBolorer.getFile().getType()+";base64,"+base64Encoded);
			} catch (UnsupportedEncodingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        }
        
        return dto;
    }
    
 // BonSortiSydonia
    public static DetailBonSortieSidonyaDto toDetailSBonSortiSydoniaDto(DetailSBonSortiSydonia detailsbonSortiSydonia) {
    	 if (detailsbonSortiSydonia == null) {
    	        return null;
    	    }
    	    
    	 DetailBonSortieSidonyaDto dto = new DetailBonSortieSidonyaDto();
    	    dto.setUuid(detailsbonSortiSydonia.getUuid());
    	    dto.setNumConteneur(detailsbonSortiSydonia.getNumConteneur());
    	    dto.setTypeConteneur(detailsbonSortiSydonia.getTypeConteneur());
    	    dto.setRefBonsortie(detailsbonSortiSydonia.getRefBonsortie());

			dto.setTitreTransport(detailsbonSortiSydonia.getTitreTransport());
    	    if (detailsbonSortiSydonia.getBonsortieSydonia() != null) {
    	        dto.setBonsortieSydoniaUuid(detailsbonSortiSydonia.getBonsortieSydonia().getUuid());
    	    }

			if(detailsbonSortiSydonia.getDetailAffectationConteneur() != null){
				dto.setOut(detailsbonSortiSydonia.getDetailAffectationConteneur().getStatus());
			}


    	    
    	    return dto;
    }
    // bonsortiesydonia
    public static BonSortieSydoniaDto toBonSortieSydoniaDto(BonSortieSydonia bonSortieSydonia) {
        if (bonSortieSydonia == null) {
            return null;
        }

        BonSortieSydoniaDto dto = new BonSortieSydoniaDto();
        dto.setUuid(bonSortieSydonia.getUuid());
        dto.setRefbonsortie(bonSortieSydonia.getRefbonsortie());
        dto.setDateEmission(bonSortieSydonia.getDateEmission());
        dto.setDateSortie(bonSortieSydonia.getDateSortie());
        
        if (bonSortieSydonia.getDeclaration() != null) {
            dto.setDeclarationUuid(bonSortieSydonia.getDeclaration().getUuid());
            dto.setRefdeclaration(bonSortieSydonia.getDeclaration().getRefDeclarant());
        }

		if(!bonSortieSydonia.getDetailSBonSortiSydonias().isEmpty()){
			List<DetailBonSortieSidonyaDto> detailBonSortieSidonyaDtos = new ArrayList<>();
			List<DetailSBonSortiSydonia> detailSBonSortiSydonias = bonSortieSydonia.getDetailSBonSortiSydonias();
			detailSBonSortiSydonias.forEach(d -> detailBonSortieSidonyaDtos.add(Mapper.toDetailSBonSortiSydoniaDto(d)));
			dto.setDetailBonSortieSidonyaDtos(detailBonSortieSidonyaDtos);
		}
        
        return dto;
    }
 // Declaration Mapper
    public static DeclarationDto toDeclarationDto(Declaration declaration) {
        DeclarationDto dto = new DeclarationDto();
        dto.setUuid(declaration.getUuid());
        dto.setRefDeclarant(declaration.getRefDeclarant());
        dto.setAnnee(declaration.getAnnee());
        dto.setQuitance(declaration.getQuitance());
        dto.setNumbl(String.valueOf(declaration.getNumbl())); 
        dto.setNumLiquidation(declaration.getNumLiquidation());
		dto.setOffice(declaration.getOffice());
		dto.setCodeOffice(declaration.getCodeOffice());
		dto.setMontant(declaration.getMontant());
		dto.setDateQuittance(declaration.getDateQuittance());
		dto.setDateLiquidation(declaration.getDateLiquidation());
		if(declaration.getBonSortieSydonia() != null){
			dto.setBonSortieSydoniaDto(Mapper.toBonSortieSydoniaDto(declaration.getBonSortieSydonia()));
		}
        
        if(declaration.getDeclarant() != null) {
            dto.setDeclarant(Mapper.toDeclarantDto(declaration.getDeclarant()));
        }

		if(declaration.getBonCompagnie() != null){
			dto.setBonCompagnieDto(Mapper.toBonCompagnieDto(declaration.getBonCompagnie()));
		}

		if(declaration.getBonSortieBolorer() != null){
			dto.setBonSortieBolorerDto(Mapper.toBonSortieBolorerDto(declaration.getBonSortieBolorer()));
		}
        return dto;
    }
    
	
	// conteneurAffectation
	public static ConteneurAffectationDto toConteneurAffectationDto(ConteneurAffectation entity) {
        if (entity == null) {
            return null;
        }
        
        ConteneurAffectationDto dto = new ConteneurAffectationDto();
        dto.setUuid(entity.getUuid());
        dto.setReference(entity.getReference());
        dto.setNomcompletDriver(entity.getNomcompletDriver());
        dto.setPhoneDriver(entity.getPhoneDriver());
        dto.setPermitDriver(entity.getPermitDriver());
        dto.setDestination(entity.getDestination());
        dto.setCommune(entity.getCommune());
        dto.setImmarticulation(entity.getImmarticulation());
        dto.setStatus(entity.isStatus());
        dto.setNumero(entity.getNumero());
        dto.setDateSortie(entity.getDateSortie());
        
        if (entity.getUtilisateur() != null) {
            dto.setUtilisateurUuid(entity.getUtilisateur().getUuid());
        }
        
        if (entity.getDeclaration() != null) {
            dto.setDeclarationUuid(entity.getDeclaration().getUuid());
			dto.setQuittance(entity.getDeclaration().getQuitance());
			dto.setReferenceBolorer(entity.getDeclaration().getBonSortieBolorer().getRefbonsortie());
			dto.setReferenceCompagnie(entity.getDeclaration().getBonCompagnie().getRefCompagnie());
			dto.setCompagnie(entity.getDeclaration().getBonCompagnie().getCompagnie());
			dto.setReference(entity.getDeclaration().getBonSortieSydonia().getRefbonsortie());
			dto.setReferenceDeclaration(entity.getDeclaration().getRefDeclarant());

        }

		// List<DetailAffectationConteneur> detailAffectationConteneurs = entity.getDetailAffectationConteneurs();
		// List<DetailAffectationConteneurDto> detailAffectationConteneurDtos = new ArrayList<>();
		//  System.out.println("uuid "+ entity.getNumero());
		// detailAffectationConteneurs.forEach(d -> {
		// 	detailAffectationConteneurDtos.add(Mapper.toDetailAffectationConteneurDto(d));
		// 	  System.out.println("detailAffectationConteneurDtos "+ d.getNumeroConteneur());
		// 	});

		// dto.setDetailAffectationConteneurDtos(detailAffectationConteneurDtos);
        
        return dto;
    }
	//detail conteneur affectation 
	public static DetailAffectationConteneurDto toDetailAffectationConteneurDto(DetailAffectationConteneur detailAffectationConteneur) {
        if (detailAffectationConteneur == null) {
            return null;
        }
        
        DetailAffectationConteneurDto dto = new DetailAffectationConteneurDto();
        dto.setUuid(detailAffectationConteneur.getUuid());
        dto.setNumeroConteneur(detailAffectationConteneur.getNumeroConteneur());
        dto.setNumero(detailAffectationConteneur.getConteneuraffictation().getNumero());
        dto.setTypeConteneur(detailAffectationConteneur.getDetailSBonSortiSydonia().getTypeConteneur());
        dto.setRefBonsortie(detailAffectationConteneur.getDetailSBonSortiSydonia().getRefBonsortie());
        dto.setStatus(detailAffectationConteneur.getStatus());

		dto.setTitreTransport(detailAffectationConteneur.getDetailSBonSortiSydonia().getTitreTransport());
		dto.setStatus(detailAffectationConteneur.getStatus());
		dto.setOld_selected(detailAffectationConteneur.isSeleted());
        if (detailAffectationConteneur.getConteneuraffictation() != null) {
            dto.setConteneuraffictationUuid(detailAffectationConteneur.getConteneuraffictation().getUuid());
        }
        
        return dto;
    }
	//utilisateur
	public static UtilisateurDto toDto(Utilisateur utilisateur) {
		UtilisateurDto dto = new UtilisateurDto();
	       dto.setUuid(utilisateur.getUuid());
	       dto.setNom(utilisateur.getNom());
	       dto.setPrenom(utilisateur.getPrenom());
	       dto.setEmail(utilisateur.getEmail());
	       dto.setTelephone(utilisateur.getTelephone());
	       dto.setUsername(utilisateur.getUsername());
	       dto.setCodeDeclarant(utilisateur.getCodeDeclarant());
	       dto.setCodeEntreprise(utilisateur.getCodeEntreprise());
	       dto.setRoles(utilisateur.getRoles());
	       dto.setNonExpired(utilisateur.isNonExpired());
	       dto.setNonLocked(utilisateur.isNonLocked());
	       dto.setEnabled(utilisateur.isEnabled());
		  if(utilisateur.getDeclarant() != null)
		  {
			  dto.setCodeDeclarant(utilisateur.getDeclarant().getCodeDeclarant());
			  dto.setCodeEntreprise(utilisateur.getDeclarant().getEntrepriseDeclarant());
			  dto.setDeclarantDto(Mapper.toDeclarantDto(utilisateur.getDeclarant()));
		  }
	       return dto;
}
	
	//UserDetails
	public static UserDetails toUserDetails(Utilisateur user) {
		Collection<SimpleGrantedAuthority> authorities = new ArrayList<SimpleGrantedAuthority>();
		for(Iterator iterator = user.getRoles().iterator(); iterator.hasNext();){
			EnumRole enumRole = (EnumRole) iterator.next();
			authorities.add(new SimpleGrantedAuthority(enumRole.name()));
		}
		UserDetails userdetails = new User(user.getEmail(), user.getPassword(), authorities);
		return userdetails;
	}

	//DriverLangue
	public static DriverLangueDto toDriverLangueDto(DriverLangue driverLangue){
		DriverLangueDto  dto = new DriverLangueDto();
		dto.setDriver(driverLangue.getDriver().getUtilisateur().getNom()+" "+driverLangue.getDriver().getUtilisateur().getPrenom());
		dto.setLangue(driverLangue.getLangue().getLibelle());
		dto.setUuidDriver(driverLangue.getDriver().getUuid());
		dto.setUuidLangue(driverLangue.getLangue().getUuid());
		return dto;
	}

	//Declarant
	public static DeclarantDto toDeclarantDto(Declarant declarant){
		DeclarantDto dto = new DeclarantDto();
		dto.setAdresseDeclarant(declarant.getAdresseDeclarant());
		dto.setLibelleDeclarant(declarant.getLibelleDeclarant());
		dto.setPhoneDeclarant(declarant.getPhoneDeclarant());
		dto.setCodeDeclarant(declarant.getCodeDeclarant());
		List<Driver> drivers = declarant.getDrivers();
		List<DriverDto> driverDtos = new ArrayList<>();
		drivers.forEach(d -> driverDtos.add(Mapper.todriverDto(d)));
		dto.setDriverDtos(driverDtos);

		return dto;
	}
	
	public static StoredFileDto toStoredFileDto(StoredFile storedFile) {
		StoredFileDto dto = new StoredFileDto();
		dto.setUuid(storedFile.getUuid());
		dto.setBytes(storedFile.getBytes());
		dto.setName(storedFile.getName());
		dto.setType(storedFile.getType());
		return dto;
	}

	public static StoredFileInfoDto toStoredFileInfoDto(StoredFile storedFile) {
		StoredFileInfoDto dto = new StoredFileInfoDto();
		dto.setUuid(storedFile.getUuid());
		dto.setName(storedFile.getName());
		return dto;
	}

	public static DeclarationBonCompleteDto toDeclarationBonCompleteDto(Declaration declaration, Utilisateur utilisateur) {
		if (declaration == null) {
			return null;
		}
		DeclarationBonCompleteDto dto = new DeclarationBonCompleteDto();

		
		//dto.setUuid(declaration.getUuid());
		dto.setRefDeclarant(declaration.getRefDeclarant());
		//dto.setAnnee(declaration.getAnnee());
		//dto.setAnnee(declaration.getAnnee());
		dto.setNumeroQuittance(declaration.getQuitance());
		//dto.setNumbl(String.valueOf(declaration.getNumbl()));
		dto.setRefLiquidation(declaration.getNumLiquidation());
		dto.setMontant(declaration.getMontant());
		//dto.setDateLiquidation(declaration.getDateLiquidation());
		//dto.setDateQuittance(declaration.getDateQuittance());


		if (utilisateur != null) {
			dto.setUser(Mapper.toUserInfoDto(utilisateur));
		}
		if (declaration.getBonSortieSydonia() != null) {
			List<BonSortieSydoniaInfoDto> bonSorties = new ArrayList<>();
			bonSorties.add(Mapper.toBonSortieSydoniaInfoDto(declaration.getBonSortieSydonia()));
			dto.setBonsortieSydonia(bonSorties);
		}
		return dto;
	}


	public static UserInfoDto1 toUserInfoDto(Utilisateur utilisateur) {
		if (utilisateur == null) {
			return null;
		}

		UserInfoDto1 dto = new UserInfoDto1();
		dto.setNom(utilisateur.getNom());
		dto.setPrenom(utilisateur.getPrenom());
		dto.setUsername(utilisateur.getUsername());
		dto.setEmail(utilisateur.getEmail());
		dto.setRoles(utilisateur.getRoles());

		return dto;
	}
	public static BonSortieSydoniaInfoDto toBonSortieSydoniaInfoDto(BonSortieSydonia bonSortieSydonia) {
		if (bonSortieSydonia == null) {
			return null;
		}

		BonSortieSydoniaInfoDto dto = new BonSortieSydoniaInfoDto();
		dto.setNumeroBonsortie(bonSortieSydonia.getRefbonsortie());
		dto.setDateBonSortie(bonSortieSydonia.getDateSortie());


		if (!bonSortieSydonia.getDetailSBonSortiSydonias().isEmpty()) {
			List<DetailBonSortieSidonyaDto> detailBonSorties = new ArrayList<>();
			List<DetailSBonSortiSydonia> detailSBonSortiSydonias = bonSortieSydonia.getDetailSBonSortiSydonias();
			detailSBonSortiSydonias.forEach(d -> detailBonSorties.add(Mapper.toDetailSBonSortiSydoniaDto(d)));
			dto.setDetailBonSorties(detailBonSorties);
		}

		return dto;
	}


	public static List<BonSortieSydoniaInfoDto> toBonSortieSydoniaInfoDtoList(List<BonDeSortieDto> bonsSydonia) {
	    if (bonsSydonia == null || bonsSydonia.isEmpty()) {
	        return new ArrayList<>();
	    }
	    
	    List<BonSortieSydoniaInfoDto> result = new ArrayList<>();
	    
	    for (BonDeSortieDto bonSydonia : bonsSydonia) {
	        BonSortieSydoniaInfoDto bonInfo = new BonSortieSydoniaInfoDto();
	        bonInfo.setNumeroBonsortie(bonSydonia.getNumeroBonSortie());
	        
	        try {
	            if (bonSydonia.getDateSortie() != null) {
	               
	                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS");
	                Date dateSortie = sdf.parse(bonSydonia.getDateSortie());
	                bonInfo.setDateBonSortie(dateSortie);
	            }
	        } catch (Exception e) {
	            bonInfo.setDateBonSortie(null);
	        }
	        
	        
	        bonInfo.setDetailBonSorties(null);
	        
	        result.add(bonInfo);
	    }
	    
	    return result;
	}

	}