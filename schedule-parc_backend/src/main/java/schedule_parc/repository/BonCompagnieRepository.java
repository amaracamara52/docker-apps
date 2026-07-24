package schedule_parc.repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import schedule_parc.domain.BonCompagnie;
import schedule_parc.domain.DetailSBonSortiSydonia;

@Repository
public interface BonCompagnieRepository extends JpaRepository<BonCompagnie, String> {
	Optional<BonCompagnie> findByUuid(String uuid);
    List<BonCompagnie> findByCompagnie(String compagnie);
    Optional<BonCompagnie> findByRefCompagnie(String refCompagnie);
    List<BonCompagnie> findByDateEmissionBetween(Date dateDebut, Date dateFin);
    List<BonCompagnie> findByDateValiditeBetween(Date dateDebut, Date dateFin);
    List<BonCompagnie> findByTypeLivraison(String typeLivraison);
    Optional<BonCompagnie> findByConnaissement(String connaissement);
    
    @Query("SELECT b FROM BonCompagnie b WHERE b.declation.uuid = :declarationUuid")
    List<BonCompagnie> findByDeclationUuid(@Param("declarationUuid") String declarationUuid);
}
