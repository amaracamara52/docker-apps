package schedule_parc.repository;

import java.awt.print.Pageable;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import schedule_parc.domain.DetailAffectationConteneur;

@Repository
public interface DetailAffectationConteneurRepository extends JpaRepository<DetailAffectationConteneur, String>{

	/*@Query("SELECT d FROM DetailAffectationConteneur d WHERE d.numeroConteneur LIKE %:search% OR d.numero LIKE %:search% OR d.typeConteneur LIKE %:search% OR d.refBonsortie LIKE %:search% OR d.naturecolis LIKE %:search% OR d.refmanifeste LIKE %:search%")
    Page<DetailAffectationConteneur> search(@Param("search") String search, Pageable pageable);
	*/
    @Query("SELECT dac FROM DetailAffectationConteneur dac WHERE dac.conteneuraffictation.uuid = :x")
	List<DetailAffectationConteneur> findByConteneuraffictationUuid(@Param("x") String conteneuraffictationUuid);

    List<DetailAffectationConteneur> findByStatus(Boolean status);
    DetailAffectationConteneur findByNumeroConteneur(String numeroConteneur);
    @Query("select d from DetailAffectationConteneur d where d.conteneuraffictation.numero =:numero")
    List<DetailAffectationConteneur> listeByNumero(@Param("numero") String numero);
    @Query("SELECT dac FROM DetailAffectationConteneur dac WHERE dac.conteneuraffictation.uuid = :conteneurUuid")
    List<DetailAffectationConteneur> findByConteneurUuid(@Param("conteneurUuid") String conteneurUuid);

}
