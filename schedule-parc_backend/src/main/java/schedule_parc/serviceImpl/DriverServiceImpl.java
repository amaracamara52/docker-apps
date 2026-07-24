package schedule_parc.serviceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


import schedule_parc.domain.Driver;
import schedule_parc.domain.DriverLangue;
import schedule_parc.domain.Langue;
import schedule_parc.domain.Utilisateur;
import schedule_parc.dto.DriverDto;
import schedule_parc.dto.DriverLangueDto;

import schedule_parc.enume.EnumRole;
import schedule_parc.mapper.Mapper;
import schedule_parc.repository.DriverLangueRepository;
import schedule_parc.repository.DriverRepository;
import schedule_parc.repository.LangueRepository;
import schedule_parc.repository.UtilisateurRepository;
import schedule_parc.service.DriverService;


@Service
public class DriverServiceImpl implements DriverService {
	private static final Logger log = LoggerFactory.getLogger(DriverServiceImpl.class);
    @Autowired
    private DriverRepository driverRepository;
    @Autowired
    private UtilisateurRepository utilisateurRepository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private DriverLangueRepository driverLangueRepository;
	@Autowired
	private LangueRepository langueRepository;
    
	@Override
	public DriverDto save(DriverDto driverDto) {
	    // 1. Créer et sauvegarder l'utilisateur
	    Utilisateur utilisateur = new Utilisateur();
	    List<EnumRole> roles = new ArrayList<>();
	    roles.add(EnumRole.DRIVER);
	    utilisateur.setRoles(roles);
	    utilisateur.setEnabled(true);
	    utilisateur.setEmail(driverDto.getEmail());
	    utilisateur.setTelephone(driverDto.getTelephone());
	    utilisateur.setUsername(driverDto.getUsername());
	    utilisateur.setPassword(passwordEncoder.encode("123456"));
	    utilisateur = utilisateurRepository.save(utilisateur);

	    if(utilisateur != null) {
	        // 2. Créer et sauvegarder le driver
	        Driver driver = new Driver();
	        driver.setUtilisateur(utilisateur);
	        driver.setNumberPermis(driverDto.getNumberPermis());
	        driver.setEntreprise(driverDto.getEntreprise());
	        driver.setDriver(driverDto.getDriver());
	        driver = driverRepository.save(driver);

	        // 3. Gérer les langues avec vérification
	        List<DriverLangueDto> driverLangues = driverDto.getPreferredLanguage();
	        if (driverLangues != null) {
	            for (DriverLangueDto driverlangue : driverLangues) {
	                // Vérifier si la langue existe avant d'essayer de la récupérer
	                Optional<Langue> langueOpt = langueRepository.findByUuid(driverlangue.getUuidLangue());
	                if (langueOpt.isPresent()) {
	                    DriverLangue driverLangue = new DriverLangue();
	                    driverLangue.setLangue(langueOpt.get());
	                    driverLangue.setDriver(driver);
	                    driverLangueRepository.save(driverLangue);
	                } else {
	                    // Log ou gestion de l'erreur si la langue n'existe pas
	                    log.warn("Langue avec UUID {} non trouvée", driverlangue.getUuidLangue());
	                }
	            }
	        }

	        return Mapper.todriverDto(driver);
	    }
	    
	    throw new IllegalStateException("Impossible de créer l'utilisateur");
	}
	@Override
	public DriverDto update(String uuid, DriverDto driverDto) {
		Driver driver = driverRepository.findByUuid(uuid)
	            .orElseThrow(() -> new RuntimeException("Driver not found"));

	        //driver.setEntreprise(driverDto.getEntreprise());
	     //   driver.setPreferredLanguage(driverDto.getPreferredLanguage());

	        return Mapper.todriverDto(driverRepository.save(driver));
		
	}
	@Override
	public void delete(String uuid) {
		 Driver driver = driverRepository.findByUuid(uuid)
		            .orElseThrow(() -> new RuntimeException("Driver not found"));
		        driverRepository.delete(driver);
		
	}
	@Override
	public DriverDto findByUuid(String uuid) {
		return Mapper.todriverDto(driverRepository.findByUuid(uuid)
	            .orElseThrow(() -> new RuntimeException("Driver not found")));
	}
	@Override
	public DriverDto findByNumberPermis(String Numberpermis) {
		return Mapper.todriverDto(driverRepository.findByNumberpermis(Numberpermis)
	            .orElseThrow(() -> new RuntimeException("Driver not found")));
	}
	@Override
	public DriverDto findByUtilisateur(String utilisateurUuid) {
		Utilisateur utilisateur = utilisateurRepository.findByUuid(utilisateurUuid)
	            .orElseThrow(() -> new RuntimeException("Utilisateur not found"));
	            
	        return Mapper.todriverDto(driverRepository.findByUtilisateur(utilisateur)
	            .orElseThrow(() -> new RuntimeException("Driver not found")));
	}
	@Override
	public List<DriverDto> findAll() {
		return driverRepository.findAll().stream()
	            .map(Mapper::todriverDto)
	            .collect(Collectors.toList());
	}
}
