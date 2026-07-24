package schedule_parc.command;

import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import schedule_parc.domain.Utilisateur;
import schedule_parc.dto.UtilisateurDto;
import schedule_parc.enume.EnumRole;
import schedule_parc.repository.UtilisateurRepository;
import schedule_parc.service.UtilisateurService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Configuration
public class UtilisateurCommand {

    private static String USER_1 = "rdv@gmail.com";
    private static String USER_2 = "kouloubkolie@gmail.com";
    private static String PASSWORD = "123456";

    @Autowired
    private UtilisateurService utilisateurService;
    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Bean
    public void saveUserAdmin(){
        UtilisateurDto user = new UtilisateurDto();
        user.setEmail(USER_1);
        user.setPrenom("SYS");
        user.setNom("RDV");
        user.setPassword(PASSWORD);
        user.setTelephone("621000000");
        user.setUsername("SYS-RDV");
        user.setEnabled(true);
        user.setNonExpired(true);
        user.setNonLocked(true);
        List<EnumRole> enumRoles = new ArrayList<>();
        enumRoles.add(EnumRole.ADMIN);
        Optional<Utilisateur> utilisateur = utilisateurRepository.findByEmail(USER_1);

        user.setRoles(enumRoles);

        if(!utilisateur.isPresent()){
           utilisateurService.save(user);
        }

    }
}
