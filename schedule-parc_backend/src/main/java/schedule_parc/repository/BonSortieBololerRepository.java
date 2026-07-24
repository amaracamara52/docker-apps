package schedule_parc.repository;

import java.sql.Driver;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import schedule_parc.domain.DetailSBonSortiSydonia;
import schedule_parc.domain.BonSortieBolorer;

@Repository
public interface BonSortieBololerRepository extends JpaRepository<BonSortieBolorer, String> {
    
	Optional<BonSortieBolorer> findByUuid(String uuid);
    Optional<BonSortieBolorer> findByRefbonsortie(String refbonsortie);
    List<BonSortieBolorer> findByDateEmissionBetween(Date dateDebut, Date dateFin);
    List<BonSortieBolorer> findByDateValiditeBetween(Date dateDebut, Date dateFin);
    
    @Query("SELECT b FROM BonSortieBolorer b WHERE b.declation.uuid = :declarationUuid")
    List<BonSortieBolorer> findByDeclationUuid(@Param("declarationUuid") String declarationUuid);
    
    // Pour trouver les bons valides (où la date de validité est supérieure à la date actuelle)
    @Query("SELECT b FROM BonSortieBolorer b WHERE b.dateValidite >= :currentDate")
    List<BonSortieBolorer> findValidBons(@Param("currentDate") Date currentDate);
}