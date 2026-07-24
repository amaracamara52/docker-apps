package schedule_parc.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import schedule_parc.domain.BonSortieBolorer;
import schedule_parc.domain.DetailSBonSortiSydonia;
import schedule_parc.enume.EnumStatut;

@Repository
public interface DetailsBonSortiSydoniaRepository extends JpaRepository<DetailSBonSortiSydonia, String>   {
	@Query("SELECT d FROM DetailSBonSortiSydonia d WHERE d.bonsortieSydonia.uuid = :bonsortieSydoniaUuid")
    List<DetailSBonSortiSydonia> findByBonsortieSydoniaUuid(@Param("bonsortieSydoniaUuid") String bonsortieSydoniaUuid);
	 List<DetailSBonSortiSydonia> findByStatus(EnumStatut status);
    Optional<DetailSBonSortiSydonia> findByNumConteneur(String numConteneur);
    List<DetailSBonSortiSydonia> findByTypeConteneur(String typeConteneur);
   // Optional<DetailSBonSortiSydonia> findByRefBonsortie(String refBonsortie);

    Optional<DetailSBonSortiSydonia> findByUuid(String uuid);
}
