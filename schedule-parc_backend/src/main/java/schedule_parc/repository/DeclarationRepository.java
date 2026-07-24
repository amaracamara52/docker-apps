package schedule_parc.repository;

import java.util.Date;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import schedule_parc.domain.Declarant;
import schedule_parc.domain.Declaration;

@Repository
public interface DeclarationRepository extends JpaRepository<Declaration, String> {
    Optional<Declaration> findByUuid(String uuid);
    List<Declaration> findByDeclarant(Declarant declarant);
    @Query("select d from Declaration d where d.refDeclarant=:x ")
    Optional<Declaration> findByRefDeclarant(@Param("x") String refDeclarant);
    
    List<Declaration> findByQuitance(String quitance);
    
    Optional<Declaration> findByNumbl(int numbl); 
    
    Optional<Declaration> findByNumLiquidation(String numLiquidation); 
    
    List<Declaration> findByAnnee(Date annee);
    
    @Query("SELECT d FROM Declaration d WHERE d.declarant.uuid = :declarantUuid")
    List<Declaration> findByDeclarantUuid(@Param("declarantUuid") String declarantUuid);
    
    @Query("SELECT d FROM Declaration d WHERE d.declarant.uuid = :declarantUuid")
    Page<Declaration> findByDeclarantUuid1(@Param("declarantUuid") String declarantUuid, Pageable pageable);
 @Query("SELECT d FROM Declaration d WHERE d.declarant.uuid = :declarantUuid AND " +
        "(LOWER(d.refDeclarant) LIKE CONCAT('%', :key, '%') OR " +
        "LOWER(d.quitance) LIKE CONCAT('%', :key, '%') OR " +
        "LOWER(d.numLiquidation) LIKE CONCAT('%', :key, '%'))")
 Page<Declaration> findByKeyAndDeclarantUuid(
     @Param("key") String key,
     @Param("declarantUuid") String declarantUuid,
     Pageable pageable);

 //Nouvelle méthode pour dates (native query avec String)
 @Query(value = "SELECT * FROM declaration d " +
                "WHERE d.declarant_uuid = :declarantUuid " +
                "AND (:dateDebut IS NULL OR d.date_created >= CAST(:dateDebut AS DATE)) " +
                "AND (:dateFin IS NULL OR d.date_created <= CAST(:dateFin AS DATE) + INTERVAL '1 day') " +
                "ORDER BY d.date_created DESC",
        nativeQuery = true)
 Page<Declaration> findByDateRangeAndDeclarantUuid(
     @Param("dateDebut") String dateDebut,  
     @Param("dateFin") String dateFin,      
     @Param("declarantUuid") String declarantUuid,
     Pageable pageable);
 
 Page<Declaration>findAll(Pageable pageable);
 Page<Declaration> findByDeclarantUuid(String declarantUuid, Pageable pageable);
 
 // 3. Nouvelle méthode combinée (native query avec String)
 @Query(value = "SELECT * FROM declaration d " +
                "WHERE d.declarant_uuid = :declarantUuid " +
                "AND (LOWER(d.ref_declarant) LIKE LOWER(CONCAT('%', :key, '%')) OR " +
                "     LOWER(d.quitance) LIKE LOWER(CONCAT('%', :key, '%')) OR " +
                "     LOWER(d.num_liquidation) LIKE LOWER(CONCAT('%', :key, '%'))) " +
                "AND (:dateDebut IS NULL OR d.date_created >= CAST(:dateDebut AS DATE)) " +
                "AND (:dateFin IS NULL OR d.date_created <= CAST(:dateFin AS DATE) + INTERVAL '1 day') " +
                "ORDER BY d.date_created DESC",
        nativeQuery = true)
 Page<Declaration> findByKeyAndDateRangeAndDeclarantUuid(
     @Param("key") String key,
     @Param("dateDebut") String dateDebut,  
     @Param("dateFin") String dateFin,      
     @Param("declarantUuid") String declarantUuid,
     Pageable pageable);
    @Query("SELECT d FROM Declaration d WHERE d.declarant.codeDeclarant = :codeDeclarant ORDER BY d.dateCreated DESC")
    Page<Declaration> findByDeclarantCodeDeclarant(@Param("codeDeclarant") String codeDeclarant, Pageable pageable);

 @Query("SELECT d FROM Declaration d ORDER BY d.dateQuittance DESC NULLS LAST") 
 List<Declaration> findAllOrderByDateQuittanceDesc();

  @Query("SELECT d FROM Declaration d WHERE d.declarant.uuid = :declarantUuid ORDER BY d.dateQuittance DESC NULLS LAST")
  List<Declaration> findByDeclarantUuidOrderByDateQuittanceDesc(@Param("declarantUuid") String declarantUuid);
  @Query("SELECT d FROM Declaration d WHERE d.declarant.uuid = :declarantUuid")
  Page<Declaration> findByDeclarantUuidPaginated(@Param("declarantUuid") String declarantUuid, Pageable pageable);

//1. Recherche globale par mot-clé (toutes les déclarations)
@Query("SELECT d FROM Declaration d WHERE " +
      "LOWER(d.refDeclarant) LIKE LOWER(CONCAT('%', :key, '%')) OR " +
      "LOWER(d.quitance) LIKE LOWER(CONCAT('%', :key, '%')) OR " +
      "LOWER(d.numLiquidation) LIKE LOWER(CONCAT('%', :key, '%'))")
Page<Declaration> findByKeyGlobal(@Param("key") String key, Pageable pageable);

//2. Recherche globale par dates (toutes les déclarations)
@Query(value = "SELECT * FROM declaration d " +
              "WHERE (:dateDebut IS NULL OR d.date_created >= CAST(:dateDebut AS DATE)) " +
              "AND (:dateFin IS NULL OR d.date_created <= CAST(:dateFin AS DATE) + INTERVAL '1 day') " +
              "ORDER BY d.date_created DESC",
      nativeQuery = true)
Page<Declaration> findByDateRangeGlobal(
   @Param("dateDebut") String dateDebut,
   @Param("dateFin") String dateFin,
   Pageable pageable);

//3. Recherche globale combinée (toutes les déclarations)
@Query(value = "SELECT * FROM declaration d " +
              "WHERE (LOWER(d.ref_declarant) LIKE LOWER(CONCAT('%', :key, '%')) OR " +
              "       LOWER(d.quitance) LIKE LOWER(CONCAT('%', :key, '%')) OR " +
              "       LOWER(d.num_liquidation) LIKE LOWER(CONCAT('%', :key, '%'))) " +
              "AND (:dateDebut IS NULL OR d.date_created >= CAST(:dateDebut AS DATE)) " +
              "AND (:dateFin IS NULL OR d.date_created <= CAST(:dateFin AS DATE) + INTERVAL '1 day') " +
              "ORDER BY d.date_created DESC",
      nativeQuery = true)
Page<Declaration> findByKeyAndDateRangeGlobal(
   @Param("key") String key,
   @Param("dateDebut") String dateDebut,
   @Param("dateFin") String dateFin,
   Pageable pageable);
boolean existsByUuid(String uuid);
}

