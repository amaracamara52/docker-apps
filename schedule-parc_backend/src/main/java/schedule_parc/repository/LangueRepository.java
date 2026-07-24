package schedule_parc.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import schedule_parc.domain.Langue;

public interface LangueRepository extends JpaRepository<Langue,String> {

	boolean existsByLibelle(String libelle);
	   Optional<Langue> findByUuid(String uuid);
	    // Recherche par libellé
	    Optional<Langue> findByLibelle(String libelle);
	    // Rechercher par libellé contenant (recherche partielle)
	    List<Langue> findByLibelleContainingIgnoreCase(String libelle);
	    // Rechercher par description contenant
	    List<Langue> findByDescriptionContainingIgnoreCase(String description);
}
