package schedule_parc.serviceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import schedule_parc.apiConsumer.ApiConsumerSydonia;
import schedule_parc.domain.*;
import schedule_parc.dto.DriverLangueDto;
import schedule_parc.dto.PageDataDto;
import schedule_parc.dto.SearchCritariaDto;
import schedule_parc.dto.UtilisateurDto;
import schedule_parc.dto.sydonia.DeclarantDto;
import schedule_parc.enume.EnumRole;
import schedule_parc.mapper.Mapper;
import schedule_parc.repository.*;
import schedule_parc.service.LivreurDeclarantService;
import schedule_parc.service.UtilisateurService;

@Service
public class UtilisateurServiceImpl implements UtilisateurService{
	private static final Logger log = LoggerFactory.getLogger(UtilisateurServiceImpl.class);
   @Autowired
   private UtilisateurRepository utilisateurRepository;
   @Autowired
   private PasswordEncoder passwordEncoder;
   @Autowired
   private DeclarantRepository declarantRepository;
	@Autowired
   private LangueRepository langueRepository;
	@Autowired
   private DriverLangueRepository driverLangueRepository;
	@Autowired
   private DriverRepository driverRepository;
	@Autowired
    private ApiConsumerSydonia apiConsumerSydonia;
	@Autowired
    private LivreurDeclarantService livreurDeclarantService;
	@Override
	public UtilisateurDto save(UtilisateurDto utilisateurDto) {
		// Vérification des doublons
        if (utilisateurRepository.existsByUsername(utilisateurDto.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (utilisateurRepository.existsByEmail(utilisateurDto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
     // Valider d'abord le code déclarant si c'est un LIVREUR
        if (utilisateurDto.getRoles().get(0) == EnumRole.LIVREUR) {
            if (utilisateurDto.getDeclarantDto() != null && utilisateurDto.getDeclarantDto().getCodeDeclarant() != null) {
                String codeDeclarant = utilisateurDto.getDeclarantDto().getCodeDeclarant();
                
                // Vérification Sydonia AVANT de créer l'utilisateur
                DeclarantDto sydoniaDeclarant;
                try {
                    sydoniaDeclarant = apiConsumerSydonia.getDeclarant(codeDeclarant).block();
                    if (sydoniaDeclarant == null) {
                        throw new RuntimeException("Code déclarant non trouvé dans Sydonia");
                    }
                } catch (Exception e) {
                    log.error("Error verifying declarant code: {}", e.getMessage());
                    throw new RuntimeException("Erreur lors de la vérification du code déclarant: " + e.getMessage());
                }
            }
        }
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(utilisateurDto.getNom());
        utilisateur.setPrenom(utilisateurDto.getPrenom());
        utilisateur.setEmail(utilisateurDto.getEmail());
        utilisateur.setTelephone(utilisateurDto.getTelephone());
        utilisateur.setUsername(utilisateurDto.getUsername());
        utilisateur.setPassword(passwordEncoder.encode("123456"));
//        utilisateur.setCodeDeclarant(utilisateurDto.getCodeDeclarant());
//        utilisateur.setCodeEntreprise(utilisateurDto.getCodeEntreprise());
        utilisateur.setRoles(utilisateurDto.getRoles());
        utilisateur.setEnabled(true);
        utilisateur.setNonExpired(true);
        utilisateur.setNonLocked(true);

		utilisateur = utilisateurRepository.save(utilisateur);


		switch (utilisateur.getRoles().get(0)){
		//enregistement de declarant
			case LIVREUR:
                if (utilisateurDto.getDeclarantDto() != null && utilisateurDto.getDeclarantDto().getCodeDeclarant() != null) {
                    String codeDeclarant = utilisateurDto.getDeclarantDto().getCodeDeclarant();
                    livreurDeclarantService.associateDeclarant(
                            utilisateur,
                            codeDeclarant,
                            utilisateurDto.getDeclarantDto().getPhoneDeclarant()
                    );
                }
				break;
				//enregistrement du chauffeur
			case DRIVER:
				Driver driver = new Driver();
				if(getCurentUtilisateur().getRoles().get(0) == EnumRole.LIVREUR){
					driver.setDeclarant(getCurentUtilisateur().getDeclarant());
					driver.setNumberPermis(utilisateurDto.getDriverDto().getNumberPermis());
					driver = driverRepository.save(driver);
					List<DriverLangueDto> langues = utilisateurDto.getDriverDto().getPreferredLanguage();
					for (DriverLangueDto langue:langues){
						Langue lang = langueRepository.findById(langue.getUuidLangue()).orElseThrow(null);
						DriverLangue driverLangue = new DriverLangue();

						driverLangue.setDriver(driver);
						driverLangue.setLangue(lang);
						driverLangue = driverLangueRepository.save(driverLangue);

					}
				}
	break;
		}

        return Mapper.toDto(utilisateurRepository.save(utilisateur));
	}

	@Override
	public UtilisateurDto update(String uuid, UtilisateurDto utilisateurDto) {
	    Utilisateur utilisateur = utilisateurRepository.findByUuid(uuid)
	            .orElseThrow(() -> new RuntimeException("Utilisateur not found"));

	    // Vérifications des doublons
	    if (!utilisateur.getUsername().equals(utilisateurDto.getUsername())
	            && utilisateurRepository.existsByUsername(utilisateurDto.getUsername())) {
	        throw new RuntimeException("Username already exists");
	    }
	    if (!utilisateur.getEmail().equals(utilisateurDto.getEmail())
	            && utilisateurRepository.existsByEmail(utilisateurDto.getEmail())) {
	        throw new RuntimeException("Email already exists");
	    }

	    utilisateur.setNom(utilisateurDto.getNom());
	    utilisateur.setPrenom(utilisateurDto.getPrenom());
	    utilisateur.setEmail(utilisateurDto.getEmail());
	    utilisateur.setTelephone(utilisateurDto.getTelephone());
	    utilisateur.setUsername(utilisateurDto.getUsername());
	    utilisateur.setCodeDeclarant(utilisateurDto.getCodeDeclarant());
	    utilisateur.setCodeEntreprise(utilisateurDto.getCodeEntreprise());

	    // Mot de passe
	    if (utilisateurDto.getPassword() != null && !utilisateurDto.getPassword().trim().isEmpty()) {
	        utilisateur.setPassword(passwordEncoder.encode(utilisateurDto.getPassword()));
	    }

	    // Mise à jour des rôles et gestion du déclarant
	    if (utilisateurDto.getRoles() != null && !utilisateurDto.getRoles().isEmpty()) {
	        utilisateur.setRoles(utilisateurDto.getRoles());
	        
	        // AJOUT : Gestion du déclarant selon le rôle
	        boolean estLivreur = utilisateurDto.getRoles().contains(EnumRole.LIVREUR);
	        
	        if (estLivreur) {
	            // Si c'est un déclarant, créer ou mettre à jour l'objet Declarant
	            if (utilisateur.getDeclarant() == null) {
	                Declarant declarant = new Declarant();
	                declarant.setCodeDeclarant(utilisateurDto.getCodeDeclarant());
	                declarant.setUtilisateur(utilisateur);
	                utilisateur.setDeclarant(declarant);
	            } else {
	                // Mettre à jour le code déclarant existant
	                utilisateur.getDeclarant().setCodeDeclarant(utilisateurDto.getCodeDeclarant());
	            }
	        } else {
	            // Si ce n'est plus un déclarant, supprimer l'association
	            if (utilisateur.getDeclarant() != null) {
	                // Optionnel : supprimer l'entité Declarant de la base
	                Declarant declarantASupprimer = utilisateur.getDeclarant();
	                utilisateur.setDeclarant(null);
	                // Si vous avez un DeclarantRepository, vous pouvez faire :
	                // declarantRepository.delete(declarantASupprimer);
	            }
	        }
	    }

	    return Mapper.toDto(utilisateurRepository.save(utilisateur));
	}
	@Override
	public void delete(String uuid) {
		Utilisateur utilisateur = utilisateurRepository.findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Utilisateur not found"));
        utilisateurRepository.delete(utilisateur);
		
	}
	@Override
	public UtilisateurDto getUtilisateurByEmail(String email) { 
		Optional<Utilisateur> utilisateurOptional = utilisateurRepository.findByEmail(email);
		Utilisateur utilisateur = utilisateurOptional.get();
		return Mapper.toDto(utilisateur);
	}

    @Override
    public UtilisateurDto getCurrentUser() {
        return Mapper.toDto(getCurentUtilisateur());
    }

    @Override
	public UtilisateurDto findByUuid(String uuid) {
		return Mapper.toDto(utilisateurRepository.findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Utilisateur not found")));
	}

	@Override
	public UtilisateurDto findByUsername(String username) {
		return Mapper.toDto(utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur not found")));
	}

	@Override
	public UtilisateurDto findByEmail(String email) {
		return Mapper.toDto(utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur not found")));
	}

    @Override
    public UtilisateurDto findByEmailOrPhone(String email) {
        Optional<Utilisateur> utilisateurOptional = utilisateurRepository.findByEmailOrPhone(email);
        Utilisateur utilisateur = utilisateurOptional.get();
        return Mapper.toDto(utilisateur);
    }

    @Override
	public List<UtilisateurDto> findAll() {
		return utilisateurRepository.findAll()
                .stream()
                .map(Mapper::toDto)
                .collect(Collectors.toList());
	}

    @Override
    public PageDataDto<UtilisateurDto> listeUtilisateur(SearchCritariaDto searchCritariaDto, int page, int size) {
        PageDataDto<UtilisateurDto> pageData = new PageDataDto<UtilisateurDto>();
      //  Authentication auth = SecurityContextHolder.getContext().getAuthentication();
       // Optional<Utilisateur> utilisateur = utilisateurRepository.findByEmail(auth.getName());
        // ILoggerFactory.info("principal {}", auth.getPrincipal());
        Pageable pageable = PageRequest.of(page, size);
       // Sort.Direction direction = Sort.Direction.fromString(searchCritariaDto.getSortDirection());
        Page<Utilisateur> listeUtilisateurs = utilisateurRepository.utilisateurWithPaginationSearchReactive(searchCritariaDto.getKeyword(),pageable);


        final List<UtilisateurDto> utilisateurDtos = new ArrayList<UtilisateurDto>();
        listeUtilisateurs.forEach(utilisateur -> {
            utilisateurDtos.add(Mapper.toDto(utilisateur));
        });
        pageData.setData(utilisateurDtos);
        pageData.getPage().setPageNumber(page);
        pageData.getPage().setSize(size);
        pageData.getPage().setTotalElements(listeUtilisateurs.getTotalElements());
        pageData.getPage().setTotalPages(listeUtilisateurs.getTotalPages());
      //  pageData.getPage().setNombreDeclaration(listeUtilisateurs.getSize()+1);

        return pageData;
    }

    @Override
	public void updatePassword(String uuid, String oldPassword, String newPassword) {
		 Utilisateur utilisateur = utilisateurRepository.findByUuid(uuid)
	                .orElseThrow(() -> new RuntimeException("Utilisateur not found"));

	        if (!passwordEncoder.matches(oldPassword, utilisateur.getPassword())) {
	            throw new RuntimeException("Invalid old password");
	        }

	        utilisateur.setPassword(passwordEncoder.encode(newPassword));
	        utilisateurRepository.save(utilisateur);
		
	}

	@Override
	public UtilisateurDto toggleEnabled(String uuid) {
		Utilisateur utilisateur = utilisateurRepository.findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Utilisateur not found"));
                
        utilisateur.setEnabled(!utilisateur.isEnabled());
       Utilisateur utilisateurUpdate =  utilisateurRepository.save(utilisateur);
       return Mapper.toDto(utilisateurUpdate);
	}

	@Override
	public void addRole(String uuid, EnumRole role) {
		Utilisateur utilisateur = utilisateurRepository.findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Utilisateur not found"));

        if (!utilisateur.getRoles().contains(role)) {
            utilisateur.getRoles().add(role);
            utilisateurRepository.save(utilisateur);
        }
		
	}

	@Override
	public void removeRole(String uuid, EnumRole role) {
		Utilisateur utilisateur = utilisateurRepository.findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Utilisateur not found"));

        if (utilisateur.getRoles().size() <= 1) {
            throw new RuntimeException("Cannot remove last role");
        }

        utilisateur.getRoles().remove(role);
        utilisateurRepository.save(utilisateur);
		
	}

	public Utilisateur getCurentUtilisateur() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String identifier = auth.getName();
		return utilisateurRepository.findByEmail(identifier)
				.or(() -> utilisateurRepository.findByKeycloakId(identifier))
				.or(() -> utilisateurRepository.findByUsername(identifier))
				.or(() -> utilisateurRepository.findByEmailOrPhone(identifier))
				.orElseThrow(() -> new RuntimeException("Utilisateur not found"));
	}

}
