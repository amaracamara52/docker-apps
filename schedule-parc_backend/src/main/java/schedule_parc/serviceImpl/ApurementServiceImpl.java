package schedule_parc.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import schedule_parc.domain.ConteneurAffectation;
import schedule_parc.domain.Utilisateur;
import schedule_parc.dto.ConteneurAffectationDto;
import schedule_parc.dto.PageDataDto;
import schedule_parc.enume.EnumRole;
import schedule_parc.mapper.Mapper;
import schedule_parc.repository.ConteneurAffectationRepository;
import schedule_parc.service.ApurementService;
import schedule_parc.serviceImpl.UtilisateurServiceImpl;

import java.util.*;

@Service
public class ApurementServiceImpl implements ApurementService {
	private static final Logger log = LoggerFactory.getLogger(ApurementServiceImpl.class);
    @Autowired
    private ConteneurAffectationRepository conteneurAffectationRepository;
    @Autowired
    private UtilisateurServiceImpl utilisateurService;

    @Override
    public PageDataDto<ConteneurAffectationDto> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ConteneurAffectation> pageConteneurs = conteneurAffectationRepository.findAll(pageable);
        List<ConteneurAffectationDto> conteneurAffectationDtos = new ArrayList<>();
        pageConteneurs.getContent().forEach(conteneur -> {
            conteneurAffectationDtos.add(Mapper.toConteneurAffectationDto(conteneur));

            
        });
        PageDataDto<ConteneurAffectationDto> pageData = new PageDataDto<>();
        pageData.setData(conteneurAffectationDtos);
        pageData.getPage().setPageNumber(page);
        pageData.getPage().setSize(size);
        pageData.getPage().setTotalElements(pageConteneurs.getTotalElements());
        pageData.getPage().setTotalPages(pageConteneurs.getTotalPages());
        return pageData;
    }

    @Override
    public PageDataDto<ConteneurAffectationDto> findByDateCreatedBetween(Date dateDebut, Date dateFin, int page, int size) {
        Utilisateur utilisateur = utilisateurService.getCurentUtilisateur();
        EnumRole roleUtilisateur = utilisateur.getRoles().get(0);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ConteneurAffectation> pageConteneurs = null;
        
        log.info("findByDateCreatedBetween - Role: {}, DateDebut: {}, DateFin: {}", 
                 roleUtilisateur, dateDebut, dateFin);
        
        switch (roleUtilisateur) {
            case LIVREUR:
                // Le déclarant ne voit que ses propres conteneurs
                pageConteneurs = conteneurAffectationRepository.findByDeclarationUuidAndDateCreatedBetweenAndStatus(
                    utilisateur.getDeclarant().getUuid(), dateDebut, dateFin, true, pageable);
                break;
                
            case CHEF_BUREAU_PARC, DG, DIS, DOUANE, DGA:
                // Ces rôles voient tous les conteneurs
                pageConteneurs = conteneurAffectationRepository.findByPeriodeAndStatus(
                    dateDebut, dateFin, true, pageable);
                break;
                
            default:
                log.warn("Rôle non autorisé pour cette opération: {}", roleUtilisateur);
                pageConteneurs = null;
                break;
        }
        
        List<ConteneurAffectationDto> conteneurAffectationDtos = new ArrayList<>();
        
        if(pageConteneurs != null) {
            pageConteneurs.getContent().forEach(conteneur -> {
                conteneurAffectationDtos.add(Mapper.toConteneurAffectationDto(conteneur));
            });
        }
        
        PageDataDto<ConteneurAffectationDto> pageData = new PageDataDto<>();
        pageData.setData(conteneurAffectationDtos);
        pageData.getPage().setPageNumber(page);
        pageData.getPage().setSize(size);
        
        if(pageConteneurs != null) {
            pageData.getPage().setTotalElements(pageConteneurs.getTotalElements());
            pageData.getPage().setTotalPages(pageConteneurs.getTotalPages());
        } else {
            pageData.getPage().setTotalElements(0);
            pageData.getPage().setTotalPages(0);
        }
        
        return pageData;
    }
    @Override
    public PageDataDto<ConteneurAffectationDto> findByApurement(int page, int size, Date dateDebut, Date dateFin, Boolean status, String key) {
        Utilisateur utilisateur = utilisateurService.getCurentUtilisateur();
        EnumRole roleUtilisateur = utilisateur.getRoles().get(0);
        Pageable pageable = PageRequest.of(page, size);
        Page<ConteneurAffectation> pageConteneurs = null;

        log.info("Recherche apurement - Role: {}, DateDebut: {}, DateFin: {}, Status: {}, Key: '{}'", 
                 roleUtilisateur, dateDebut, dateFin, status, key);

        switch (roleUtilisateur) {
            case LIVREUR:
                String declarantUuid = utilisateur.getDeclarant().getUuid();
                
                if(dateDebut != null && dateFin != null && key != null && !key.trim().isEmpty()) {
                    if(status != null) {
                        pageConteneurs = conteneurAffectationRepository.findByDeclarationUuidAndDateCreatedBetweenAndStatusAndKey(
                            declarantUuid, dateDebut, dateFin, status, key, pageable);
                    } else {
                        pageConteneurs = conteneurAffectationRepository.findByDeclarationUuidAndDateCreatedBetweenAndKey(
                            declarantUuid, dateDebut, dateFin, key, pageable);
                    }
                } else if(dateDebut != null && dateFin != null) {
                    if(status != null) {
                        pageConteneurs = conteneurAffectationRepository.findByDeclarationUuidAndDateCreatedBetweenAndStatus(
                            declarantUuid, dateDebut, dateFin, status, pageable);
                    } else {
                        pageConteneurs = conteneurAffectationRepository.findByDeclarationUuidAndDateCreatedBetween(
                            declarantUuid, dateDebut, dateFin, pageable);
                    }
                } else if(key != null && !key.trim().isEmpty()) {
                    if(status != null) {
                        pageConteneurs = conteneurAffectationRepository.findByDeclarationUuidAndKeyAndStatus(
                            declarantUuid, key, status, pageable);
                    } else {
                        pageConteneurs = conteneurAffectationRepository.findByDeclarationUuidAndKey(
                            declarantUuid, key, pageable);
                    }
                } else {
                    if(status != null) {
                        pageConteneurs = conteneurAffectationRepository.findByDeclarationUuidAndStatus(
                            declarantUuid, status, pageable);
                    } else {
                        pageConteneurs = conteneurAffectationRepository.findByDeclarationUuid(
                            declarantUuid, pageable);
                    }
                }
                break;

            case CHEF_BUREAU_PARC:
            case DG:
            case DIS:
            case DGA:
            case DOUANE:
                if(dateDebut != null && dateFin != null && key != null && !key.trim().isEmpty()) {
                    if(status != null) {
                        pageConteneurs = conteneurAffectationRepository.findByPeriodeAndKeyAndStatus(
                            dateDebut, dateFin, key, status, pageable);
                    } else {
                        pageConteneurs = conteneurAffectationRepository.findByPeriodeAndKey(
                            dateDebut, dateFin, key, pageable);
                    }
                } else if(dateDebut != null && dateFin != null) {
                    if(status != null) {
                        pageConteneurs = conteneurAffectationRepository.findByPeriodeAndStatus(
                            dateDebut, dateFin, status, pageable);
                    } else {
                        pageConteneurs = conteneurAffectationRepository.findByPeriode(
                            dateDebut, dateFin, pageable);
                    }
                } else if(key != null && !key.trim().isEmpty()) {
                    if(status != null) {
                        pageConteneurs = conteneurAffectationRepository.findByKeyAndStatus(
                            key, status, pageable);
                    } else {
                        pageConteneurs = conteneurAffectationRepository.findByKey(
                            key, pageable);
                    }
                } else {
                    if(status != null) {
                        pageConteneurs = conteneurAffectationRepository.findByStatus(
                            status, pageable);
                    } else {
                        pageConteneurs = conteneurAffectationRepository.findAll(pageable);
                    }
                }
                break;

            default:
                log.warn("Rôle non autorisé: {}", roleUtilisateur);
                pageConteneurs = null;
                break;
        }

        // Traitement des résultats (déduplication et mapping)
        List<ConteneurAffectationDto> conteneurAffectationDtos = new ArrayList<>();
        Set<String> processedUuids = new HashSet<>();
        
        if(pageConteneurs != null) {
            log.info("Résultats trouvés: {} éléments", pageConteneurs.getContent().size());
            
            pageConteneurs.getContent().forEach(conteneur -> {
                String uuid = conteneur.getUuid();
                if(!processedUuids.contains(uuid)) {
                    processedUuids.add(uuid);
                    conteneurAffectationDtos.add(Mapper.toConteneurAffectationDto(conteneur));
                } else {
                    log.warn("UUID {} déjà traité, ignoré pour éviter doublon", uuid);
                }
            });
        } else {
            log.warn("Aucun résultat trouvé");
        }
        
        log.info("Après traitement: {} éléments", conteneurAffectationDtos.size());
        
        // Construction de la réponse
        PageDataDto<ConteneurAffectationDto> pageData = new PageDataDto<>();
        pageData.setData(conteneurAffectationDtos);
        pageData.getPage().setPageNumber(page);
        pageData.getPage().setSize(size);
        
        if(pageConteneurs != null) {
            pageData.getPage().setTotalElements(pageConteneurs.getTotalElements());
            pageData.getPage().setTotalPages(pageConteneurs.getTotalPages());
        } else {
            pageData.getPage().setTotalElements(0);
            pageData.getPage().setTotalPages(0);
        }
        
        return pageData;
    }
    }
