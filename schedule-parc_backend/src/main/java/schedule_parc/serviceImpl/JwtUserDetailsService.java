package schedule_parc.serviceImpl;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import schedule_parc.domain.Utilisateur;
import schedule_parc.mapper.Mapper;
import schedule_parc.repository.UtilisateurRepository;

@Service
public class JwtUserDetailsService implements UserDetailsService {
    Logger logger = LoggerFactory.getLogger(JwtUserDetailsService.class);

    @Autowired
    UtilisateurRepository utilisateurRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<Utilisateur> findByEmail = utilisateurRepository.findByEmail(username);
        if (findByEmail.isPresent()) {
            logger.info("user found {}", findByEmail.get().getPassword());
            return (Mapper.toUserDetails(findByEmail.get()));
        }
        throw new UsernameNotFoundException("User not found with username: " + username);
    }
	
	}
    

