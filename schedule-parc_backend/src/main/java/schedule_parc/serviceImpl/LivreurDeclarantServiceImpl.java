package schedule_parc.serviceImpl;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import schedule_parc.apiConsumer.ApiConsumerSydonia;
import schedule_parc.domain.Declarant;
import schedule_parc.domain.Utilisateur;
import schedule_parc.dto.sydonia.DeclarantDto;
import schedule_parc.repository.DeclarantRepository;
import schedule_parc.repository.UtilisateurRepository;
import schedule_parc.service.LivreurDeclarantService;

@Service
public class LivreurDeclarantServiceImpl implements LivreurDeclarantService {

    private static final Logger log = LoggerFactory.getLogger(LivreurDeclarantServiceImpl.class);

    @Autowired
    private DeclarantRepository declarantRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private ApiConsumerSydonia apiConsumerSydonia;

    @Override
    public void associateDeclarant(Utilisateur utilisateur, String codeDeclarant, String phoneDeclarant) {
        if (codeDeclarant == null || codeDeclarant.trim().isEmpty()) {
            throw new RuntimeException("Le code déclarant est obligatoire pour le rôle LIVREUR");
        }

        Optional<Declarant> existingDeclarant = declarantRepository.findByCodeDeclarant(codeDeclarant);
        if (existingDeclarant.isPresent()) {
            log.info("Association LIVREUR avec déclarant existant: {}", codeDeclarant);
            utilisateur.setCodeDeclarant(existingDeclarant.get().getCodeDeclarant());
            utilisateur.setDeclarant(existingDeclarant.get());
            utilisateurRepository.save(utilisateur);
            return;
        }

        try {
            DeclarantDto sydoniaDeclarant = apiConsumerSydonia.getDeclarant(codeDeclarant).block();
            if (sydoniaDeclarant == null) {
                throw new RuntimeException("Code déclarant non trouvé dans Sydonia");
            }

            Declarant declarant = new Declarant();
            declarant.setCodeDeclarant(codeDeclarant);
            declarant.setLibelleDeclarant(sydoniaDeclarant.getLibelle());
            declarant.setPhoneDeclarant(phoneDeclarant);
            declarant.setAdresseDeclarant(sydoniaDeclarant.getAdresse());
            declarant = declarantRepository.save(declarant);

            utilisateur.setCodeDeclarant(declarant.getCodeDeclarant());
            utilisateur.setDeclarant(declarant);
            utilisateurRepository.save(utilisateur);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Sydonia indisponible pour {} — création déclarant local: {}", codeDeclarant, e.getMessage());
            Declarant declarant = new Declarant();
            declarant.setCodeDeclarant(codeDeclarant);
            declarant.setLibelleDeclarant("Declarant " + codeDeclarant);
            declarant.setPhoneDeclarant(phoneDeclarant);
            declarant = declarantRepository.save(declarant);

            utilisateur.setCodeDeclarant(declarant.getCodeDeclarant());
            utilisateur.setDeclarant(declarant);
            utilisateurRepository.save(utilisateur);
        }
    }
}
