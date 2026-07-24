package schedule_parc.service;

import schedule_parc.domain.Utilisateur;

public interface LivreurDeclarantService {

    void associateDeclarant(Utilisateur utilisateur, String codeDeclarant, String phoneDeclarant);
}
