package schedule_parc.repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import schedule_parc.domain.BonSortieSydonia;
import schedule_parc.domain.Declaration;
@Repository
public interface BonSortieSydoniaRepository extends JpaRepository<BonSortieSydonia, String>   {

	Optional<BonSortieSydonia> findByUuid(String uuid);
    Optional<BonSortieSydonia> findByRefbonsortie(String refbonsortie);
    List<BonSortieSydonia> findByDateEmissionBetween(Date dateDebut, Date dateFin);
    List<BonSortieSydonia> findByDateSortieBetween(Date dateDebut, Date dateFin);

    @Query("SELECT b FROM BonSortieSydonia b WHERE b.declaration.refDeclarant = :refDeclarant")
    List<BonSortieSydonia> getBonSortieByReferenceDec(@Param("refDeclarant") String refDeclarant);
    
    @Query("SELECT b FROM BonSortieSydonia b WHERE b.declaration.uuid = :declarationUuid")
    List<BonSortieSydonia> findByDeclarationUuid(@Param("declarationUuid") String declarationUuid);
    
    // Pour trouver les bons récents (émis dans les X derniers jours)
    @Query("SELECT b FROM BonSortieSydonia b WHERE b.dateEmission >= :startDate")
    List<BonSortieSydonia> findRecentBons(@Param("startDate") Date startDate);
}
