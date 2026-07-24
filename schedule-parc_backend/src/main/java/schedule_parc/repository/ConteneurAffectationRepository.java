package schedule_parc.repository;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import schedule_parc.dto.PageDataDto;
import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import schedule_parc.domain.ConteneurAffectation;
import org.springframework.data.jpa.repository.Modifying;
@Repository
public interface ConteneurAffectationRepository extends JpaRepository<ConteneurAffectation, String> {
	 List<ConteneurAffectation> findByStatus(boolean status);
	 @Query("select c from  ConteneurAffectation c where c.declaration.declarant.codeDeclarant =:code")
	 List<ConteneurAffectation> findByDeclarant(@Param("code") String codeDeclarant);
	 //   List<ConteneurAffectation> findByUtilisateurId(Long utilisateurId);
	    ConteneurAffectation findByReference(String reference);
	    ConteneurAffectation findByNumero(String numero);
	        
	        // Méthode pour recherche par code déclarant avec pagination
	        @Query("SELECT c FROM ConteneurAffectation c WHERE c.declaration.declarant.codeDeclarant = :codeDeclarant and  c.dateCreated between :dateDebut and :dateFin")
	        Page<ConteneurAffectation> findByDeclarantPaginated(
	                @Param("codeDeclarant") String codeDeclarant, 
					@Param("dateDebut") Date dateDebut,
					@Param("dateFin") Date dateFin,
	                Pageable pageable);
	        

			 @Query("SELECT c FROM ConteneurAffectation c WHERE c.dateCreated between :dateDebut and :dateFin")
	        Page<ConteneurAffectation> findByNotDeclarantPaginated(
					@Param("dateDebut") Date dateDebut,
					@Param("dateFin") Date dateFin,
	                Pageable pageable);
	        // Méthode pour recherche par statut avec pagination
	        Page<ConteneurAffectation> findByStatus(boolean status, Pageable pageable);
	        
	        // Méthode pour recherche par clé (numero, reference ou commune) avec code déclarant
	        @Query("SELECT c FROM ConteneurAffectation c WHERE c.declaration.declarant.codeDeclarant = :codeDeclarant AND (lower(c.numero) LIKE concat('%', :key, '%') OR lower(c.reference) LIKE concat('%', :key, '%') OR lower(c.commune) LIKE concat('%', :key, '%'))")
	        Page<ConteneurAffectation> findByKeyAndDeclarant(
	                @Param("key") String key,
	                @Param("codeDeclarant") String codeDeclarant,
	                Pageable pageable);
	        
	        // Méthode pour recherche par plage de dates de sortie avec code déclarant
	        @Query("SELECT c FROM ConteneurAffectation c WHERE c.declaration.declarant.codeDeclarant = :codeDeclarant AND (:dateDebut IS NULL OR c.dateSortie >= :dateDebut) AND (:dateFin IS NULL OR c.dateSortie <= :dateFin)")
	        Page<ConteneurAffectation> findByDateSortieRangeAndDeclarant(
	                @Param("dateDebut") Date dateDebut,
	                @Param("dateFin") Date dateFin,
	                @Param("codeDeclarant") String codeDeclarant,
	                Pageable pageable);
	        
	        // Méthode pour recherche combinée (clé + plage de dates) avec code déclarant
	        @Query("SELECT c FROM ConteneurAffectation c WHERE c.declaration.declarant.codeDeclarant = :codeDeclarant AND (lower(c.numero) LIKE concat('%', :key, '%') OR lower(c.reference) LIKE concat('%', :key, '%') OR lower(c.commune) LIKE concat('%', :key, '%')) AND (:dateDebut IS NULL OR c.dateSortie >= :dateDebut) AND (:dateFin IS NULL OR c.dateSortie <= :dateFin)")
	        Page<ConteneurAffectation> findByKeyAndDateSortieRangeAndDeclarant(
	                @Param("key") String key,
	                @Param("dateDebut") Date dateDebut,
	                @Param("dateFin") Date dateFin,
	                @Param("codeDeclarant") String codeDeclarant,
	                Pageable pageable);
	        
	        // Méthodes pour le rôle DOUANE (avec statut)
	        @Query("SELECT c FROM ConteneurAffectation c WHERE c.status = true AND (lower(c.numero) LIKE concat('%', :key, '%') OR lower(c.reference) LIKE concat('%', :key, '%') OR lower(c.commune) LIKE concat('%', :key, '%'))")
	        Page<ConteneurAffectation> findByKeyAndStatusTrue(
	                @Param("key") String key,
	                Pageable pageable);
	        
	        @Query("SELECT c FROM ConteneurAffectation c WHERE c.status = true AND (:dateDebut IS NULL OR c.dateSortie >= :dateDebut) AND (:dateFin IS NULL OR c.dateSortie <= :dateFin)")
	        Page<ConteneurAffectation> findByDateSortieRangeAndStatusTrue(
	                @Param("dateDebut") Date dateDebut,
	                @Param("dateFin") Date dateFin,
	                Pageable pageable);
	        
	        @Query("SELECT c FROM ConteneurAffectation c WHERE c.status = true AND (lower(c.numero) LIKE concat('%', :key, '%') OR lower(c.reference) LIKE concat('%', :key, '%') OR lower(c.commune) LIKE concat('%', :key, '%')) AND (:dateDebut IS NULL OR c.dateSortie >= :dateDebut) AND (:dateFin IS NULL OR c.dateSortie <= :dateFin)")
	        Page<ConteneurAffectation> findByKeyAndDateSortieRangeAndStatusTrue(
	                @Param("key") String key,
	                @Param("dateDebut") Date dateDebut,
	                @Param("dateFin") Date dateFin,
	                Pageable pageable);
	     // Méthode pour récupérer les appurements sortis pour un déclarant spécifique
	        @Query("SELECT c FROM ConteneurAffectation c WHERE c.status = true AND c.declaration.declarant.codeDeclarant = :codeDeclarant")
	        Page<ConteneurAffectation> findByStatusTrueAndDeclarant(
	                @Param("codeDeclarant") String codeDeclarant, 
	                Pageable pageable);
	        @Query("SELECT c FROM ConteneurAffectation c WHERE c.status = false AND c.declaration.declarant.codeDeclarant = :codeDeclarant")
	        Page<ConteneurAffectation> findByStatusFalseAndDeclarant(
	                @Param("codeDeclarant") String codeDeclarant, 
	                Pageable pageable);
	     // Liste globale paginée des conteneurs sortis
	     @Query("SELECT c FROM ConteneurAffectation c WHERE c.status = true " +
	            "ORDER BY c.dateSortie DESC")
	     Page<ConteneurAffectation> findAllSorties(Pageable pageable);
	  // Liste globale paginée des conteneurs 
	     @Query("SELECT c FROM ConteneurAffectation c ")
		     Page<ConteneurAffectation> findAllstatus(Pageable pageable);
	     //liste conteneurs
	     @Query("SELECT c FROM ConteneurAffectation c " +
		            "ORDER BY c.dateSortie DESC")
		     List<ConteneurAffectation> findAllSortiesAlls();
	     // methodes specifique PAR DÉCLARANT 
	     // Compter les conteneurs sortis par jour avec filtrage par déclarant (optionnel)
	     @Query("SELECT COUNT(c) FROM ConteneurAffectation c WHERE c.status = true " +
	            "AND CAST(c.dateSortie AS date) = CAST(:date AS date) " +
	            "AND (:codeDeclarant IS NULL OR c.declaration.declarant.codeDeclarant = :codeDeclarant)")
	     Long countSortiesByDate(@Param("date") Date date, @Param("codeDeclarant") String codeDeclarant);
	     // Compter les conteneurs sortis pour une plage de dates avec filtrage par déclarant
	     @Query("SELECT COUNT(c) FROM ConteneurAffectation c WHERE c.status = true " +
	            "AND c.dateSortie >= :dateDebut AND c.dateSortie <= :dateFin " +
	            "AND (:codeDeclarant IS NULL OR c.declaration.declarant.codeDeclarant = :codeDeclarant)")
	     Long countSortiesByDateRange(@Param("dateDebut") Date dateDebut,
	                                  @Param("dateFin") Date dateFin,
	                                  @Param("codeDeclarant") String codeDeclarant);
	     
	     // Statistiques groupées par jour pour un mois donné
	     @Query("SELECT CAST(c.dateSortie AS date) as jour, COUNT(c) as total " +
	            "FROM ConteneurAffectation c WHERE c.status = true " +
	            "AND c.dateSortie >= :dateDebut AND c.dateSortie <= :dateFin " +
	            "AND (:codeDeclarant IS NULL OR c.declaration.declarant.codeDeclarant = :codeDeclarant) " +
	            "GROUP BY CAST(c.dateSortie AS date) " +
	            "ORDER BY jour")
	     List<Object[]> getStatistiquesJournalieres(@Param("dateDebut") Date dateDebut, 
	                                                @Param("dateFin") Date dateFin,
	                                                @Param("codeDeclarant") String codeDeclarant);

	     // Liste paginée des conteneurs sortis avec filtrage par déclarant
	     @Query("SELECT c FROM ConteneurAffectation c WHERE c.status = true " +
	    	       "AND (:codeDeclarant IS NULL OR c.declaration.declarant.codeDeclarant = :codeDeclarant) " +
	    	       "ORDER BY c.dateSortie DESC")
	    	Page<ConteneurAffectation> findSortiesByDeclarant(@Param("codeDeclarant") String codeDeclarant,
	    	                                                  Pageable pageable);
	  // Liste paginée des conteneurs avec filtrage par déclarant
	     @Query("SELECT c FROM ConteneurAffectation c WHERE " +
	    	       "(:codeDeclarant IS NULL OR c.declaration.declarant.codeDeclarant = :codeDeclarant) " +
	    	       "ORDER BY c.uuid DESC")
	    	Page<ConteneurAffectation> findstatusByDeclarant(@Param("codeDeclarant") String codeDeclarant,
	    	                                                  Pageable pageable);
	     // Statistiques par semaine (groupées par semaine)
	     @Query("SELECT YEAR(c.dateSortie) as annee, EXTRACT(week FROM c.dateSortie) as semaine, COUNT(c) as total " +
	            "FROM ConteneurAffectation c WHERE c.status = true " +
	            "AND c.dateSortie >= :dateDebut AND c.dateSortie <= :dateFin " +
	            "AND (:codeDeclarant IS NULL OR c.declaration.declarant.codeDeclarant = :codeDeclarant) " +
	            "GROUP BY YEAR(c.dateSortie), EXTRACT(week FROM c.dateSortie) " +
	            "ORDER BY annee, semaine")
	     List<Object[]> getStatistiquesHebdomadaires(@Param("dateDebut") Date dateDebut, 
	                                                 @Param("dateFin") Date dateFin,
	                                                @Param("codeDeclarant") String codeDeclarant);
	     // Statistiques par mois
	     @Query("SELECT YEAR(c.dateSortie) as annee, MONTH(c.dateSortie) as mois, COUNT(c) as total " +
	            "FROM ConteneurAffectation c WHERE c.status = true " +
	            "AND c.dateSortie >= :dateDebut AND c.dateSortie <= :dateFin " +
	            "AND (:codeDeclarant IS NULL OR c.declaration.declarant.codeDeclarant = :codeDeclarant) " +
	            "GROUP BY YEAR(c.dateSortie), MONTH(c.dateSortie) " +
	            "ORDER BY annee, mois")
	     List<Object[]> getStatistiquesMensuelles(@Param("dateDebut") Date dateDebut, 
	                                              @Param("dateFin") Date dateFin,
	                                              @Param("codeDeclarant") String codeDeclarant);

	     
	    
	           
	  
	     
	  
	         
	         // Filtrage par code seulement
	         @Query(value = "SELECT c.* FROM conteneur_affectation c " +
	         "INNER JOIN declaration d ON c.declaration_uuid = d.uuid " +
	         "INNER JOIN declarant dec ON d.declarant_uuid = dec.uuid " +
	         "WHERE c.status = true " +
	         "AND (?1 IS NULL OR dec.code_declarant = ?1) " +
	         "ORDER BY c.date_sortie DESC", 
	         nativeQuery = true)
	         Page<ConteneurAffectation> findConteneursSortiesParCode(
	             String codeDeclarant, 
	             Pageable pageable);
	         
	         // Filtrage avec dates - NOUVELLE MÉTHODE
	         @Query(value = "SELECT c.* FROM conteneur_affectation c " +
	        	       "INNER JOIN declaration d ON c.declaration_uuid = d.uuid " +
	        	       "INNER JOIN declarant dec ON d.declarant_uuid = dec.uuid " +
	        	       "WHERE c.status = true " +
	        	       "AND (:codeDeclarant IS NULL OR dec.code_declarant = :codeDeclarant) " +
	        	       "AND (:dateDebut IS NULL OR DATE(c.date_sortie) >= DATE(:dateDebut)) " +
	        	       "AND (:dateFin IS NULL OR DATE(c.date_sortie) <= DATE(:dateFin)) " +
	        	       "ORDER BY c.date_sortie DESC",
	        	       nativeQuery = true)
	        	Page<ConteneurAffectation> findConteneursSortiesAvecDates(
	        	        @Param("codeDeclarant") String codeDeclarant,
	        	        @Param("dateDebut") String dateDebut,
	        	        @Param("dateFin") String dateFin,
	        	        Pageable pageable);
	         
	         // Recherche globale AVEC dates
@Query(value = "SELECT c.* FROM conteneur_affectation c " +
    "INNER JOIN declaration d ON c.declaration_uuid = d.uuid " +
    "INNER JOIN declarant dec ON d.declarant_uuid = dec.uuid " +
    "WHERE c.status = true " +
    "AND (COALESCE(?1, '') = '' OR dec.code_declarant = ?1) " +
    "AND (COALESCE(?2, '') = '' OR c.date_sortie >= CAST(?2 AS date)) " +
    "AND (COALESCE(?3, '') = '' OR c.date_sortie <= CAST(?3 AS date)) " +
    "AND (COALESCE(?4, '') = '' OR " +
    "  LOWER(c.numero) LIKE LOWER(CONCAT('%', ?4, '%')) OR " +
    "  LOWER(c.reference) LIKE LOWER(CONCAT('%', ?4, '%')) OR " +
    "  LOWER(c.commune) LIKE LOWER(CONCAT('%', ?4, '%')) OR " +
    "  LOWER(c.destination) LIKE LOWER(CONCAT('%', ?4, '%')) OR " +
    "  LOWER(c.nomcomplet_driver) LIKE LOWER(CONCAT('%', ?4, '%')) OR " +
    "  LOWER(d.ref_declarant) LIKE LOWER(CONCAT('%', ?4, '%'))) " +
    "ORDER BY c.date_sortie DESC",
    nativeQuery = true)
Page<ConteneurAffectation> findConteneursSortiesAvecRechercheGlobale(
    String codeDeclarant,
    String dateDebut,
    String dateFin,
    String searchKey,
    Pageable pageable);


	         // ATTENTION : L'ordre des paramètres a changé !
@Query(value = "SELECT c.* FROM conteneur_affectation c " +
	    "INNER JOIN declaration d ON c.declaration_uuid = d.uuid " +
	    "WHERE c.status = true " +
	    "AND (" +
	    "  LOWER(c.numero) LIKE LOWER(CONCAT('%', ?1, '%')) OR " +
	    "  LOWER(c.reference) LIKE LOWER(CONCAT('%', ?1, '%')) OR " +
	    "  LOWER(c.commune) LIKE LOWER(CONCAT('%', ?1, '%')) OR " +
	    "  LOWER(c.destination) LIKE LOWER(CONCAT('%', ?1, '%')) OR " +
	    "  LOWER(c.nomcomplet_driver) LIKE LOWER(CONCAT('%', ?1, '%')) OR " +
	    "  LOWER(d.ref_declarant) LIKE LOWER(CONCAT('%', ?1, '%'))" +
	    ") " +
	    "ORDER BY c.date_sortie DESC",
	    nativeQuery = true)
	Page<ConteneurAffectation> findConteneursBySearchTermSimple(
	    String searchTerm,
	    Pageable pageable);
//recherche sans date sortie
@Query(value = "SELECT c.* FROM conteneur_affectation c " +
	    "INNER JOIN declaration d ON c.declaration_uuid = d.uuid " +
	    "WHERE  " +
	    "  LOWER(c.numero) LIKE LOWER(CONCAT('%', ?1, '%')) OR " +
	    "  LOWER(c.reference) LIKE LOWER(CONCAT('%', ?1, '%')) OR " +
	    "  LOWER(c.commune) LIKE LOWER(CONCAT('%', ?1, '%')) OR " +
	    "  LOWER(c.destination) LIKE LOWER(CONCAT('%', ?1, '%')) OR " +
	    "  LOWER(c.nomcomplet_driver) LIKE LOWER(CONCAT('%', ?1, '%')) OR " +
	    "  LOWER(d.ref_declarant) LIKE LOWER(CONCAT('%', ?1, '%'))" ,
	    nativeQuery = true)
	Page<ConteneurAffectation> findConteneursBySearchTermSimplestatus(
	    String searchTerm,
	    Pageable pageable);
	        
	      // ====== STATISTIQUES GLOBALES (compter les conteneurs individuels) ======

	         @Query("SELECT COUNT(detail) FROM ConteneurAffectation ca " +
	                "JOIN ca.detailAffectationConteneurs detail WHERE ca.status = true " +
	                "AND CAST(ca.dateSortie AS date) = CAST(:date AS date)")
	         Long countConteneursSortiesByDateGlobal(@Param("date") Date date);

	         @Query("SELECT COUNT(detail) FROM ConteneurAffectation ca " +
	                "JOIN ca.detailAffectationConteneurs detail WHERE ca.status = true " +
	                "AND ca.dateSortie >= :dateDebut AND ca.dateSortie <= :dateFin")
	         Long countConteneursSortiesByDateRangeGlobal(@Param("dateDebut") Date dateDebut, 
	                                                    @Param("dateFin") Date dateFin);

	         @Query("SELECT COUNT(detail) FROM ConteneurAffectation ca " +
	                "JOIN ca.detailAffectationConteneurs detail WHERE ca.status = false")
	         Long countConteneursEnAttenteGlobal();
	         @Query("SELECT COUNT(detail) FROM ConteneurAffectation ca " +
		                "JOIN ca.detailAffectationConteneurs detail WHERE ca.status = true")
		         Long countConteneursEnSortieGlobal();
           @Query("SELECT COUNT(detail) FROM ConteneurAffectation ca "+
		    "JOIN ca.detailAffectationConteneurs detail")
           long counttous();

	         // ====== STATISTIQUES PAR DÉCLARANT ======

	         @Query("SELECT COUNT(detail) FROM ConteneurAffectation ca " +
	                "JOIN ca.detailAffectationConteneurs detail WHERE ca.status = true " +
	                "AND (:codeDeclarant IS NULL OR ca.declaration.declarant.codeDeclarant = :codeDeclarant) " +
	                "AND CAST(ca.dateSortie AS date) = CAST(:date AS date)")
	         Long countConteneursSortiesByDate(@Param("date") Date date, 
	                                         @Param("codeDeclarant") String codeDeclarant);

	         @Query("SELECT COUNT(detail) FROM ConteneurAffectation ca " +
	                "JOIN ca.detailAffectationConteneurs detail WHERE ca.status = true " +
	                "AND (:codeDeclarant IS NULL OR ca.declaration.declarant.codeDeclarant = :codeDeclarant) " +
	                "AND ca.dateSortie >= :dateDebut AND ca.dateSortie <= :dateFin")
	         Long countConteneursSortiesByDateRange(@Param("dateDebut") Date dateDebut, 
	                                              @Param("dateFin") Date dateFin,
	                                              @Param("codeDeclarant") String codeDeclarant);

	         @Query("SELECT COUNT(detail) FROM ConteneurAffectation ca " +
	                "JOIN ca.detailAffectationConteneurs detail WHERE ca.status = false " +
	                "AND (:codeDeclarant IS NULL OR ca.declaration.declarant.codeDeclarant = :codeDeclarant)")
	         Long countConteneursEnAttenteByDeclarant(@Param("codeDeclarant") String codeDeclarant);
	         @Query("SELECT COUNT(detail) FROM ConteneurAffectation ca " +
		                "JOIN ca.detailAffectationConteneurs detail WHERE ca.status = true " +
		                "AND (:codeDeclarant IS NULL OR ca.declaration.declarant.codeDeclarant = :codeDeclarant)")
		         Long countConteneursEnSotieByDeclarant(@Param("codeDeclarant") String codeDeclarant);
	         
	         @Query("SELECT COUNT(detail) FROM ConteneurAffectation ca "+
	     		    "JOIN ca.detailAffectationConteneurs detail"+
	     		   " WHERE (:codeDeclarant IS NULL OR ca.declaration.declarant.codeDeclarant = :codeDeclarant)")
	                Long countConteneursByDeclarant(@Param("codeDeclarant") String codeDeclarant);
	         
	         
	         //====== STATISTIQUES DÉTAILLÉES (journalières, hebdomadaires, mensuelles) ======

	         @Query("SELECT CAST(ca.dateSortie AS date) as jour, COUNT(detail) as total " +
	                "FROM ConteneurAffectation ca JOIN ca.detailAffectationConteneurs detail " +
	                "WHERE ca.status = true " +
	                "AND ca.dateSortie >= :dateDebut AND ca.dateSortie <= :dateFin " +
	                "GROUP BY CAST(ca.dateSortie AS date) " +
	                "ORDER BY jour")
	         List<Object[]> getStatistiquesConteneurJournalieresGlobal(@Param("dateDebut") Date dateDebut, 
	                                                                 @Param("dateFin") Date dateFin);

	         @Query("SELECT YEAR(ca.dateSortie) as annee, EXTRACT(week FROM ca.dateSortie) as semaine, COUNT(detail) as total " +
	                "FROM ConteneurAffectation ca JOIN ca.detailAffectationConteneurs detail " +
	                "WHERE ca.status = true " +
	                "AND ca.dateSortie >= :dateDebut AND ca.dateSortie <= :dateFin " +
	                "GROUP BY YEAR(ca.dateSortie), EXTRACT(week FROM ca.dateSortie) " +
	                "ORDER BY annee, semaine")
	         List<Object[]> getStatistiquesConteneurHebdomadairesGlobal(@Param("dateDebut") Date dateDebut, 
	                                                                  @Param("dateFin") Date dateFin);

	         @Query("SELECT YEAR(ca.dateSortie) as annee, MONTH(ca.dateSortie) as mois, COUNT(detail) as total " +
	                "FROM ConteneurAffectation ca JOIN ca.detailAffectationConteneurs detail " +
	                "WHERE ca.status = true " +
	                "AND ca.dateSortie >= :dateDebut AND ca.dateSortie <= :dateFin " +
	                "GROUP BY YEAR(ca.dateSortie), MONTH(ca.dateSortie) " +
	                "ORDER BY annee, mois")
	         List<Object[]> getStatistiquesConteneurMensuellesGlobal(@Param("dateDebut") Date dateDebut, 
	                                                                @Param("dateFin") Date dateFin);

	         // ====== STATISTIQUES DÉTAILLÉES PAR DÉCLARANT ======

	         @Query("SELECT CAST(ca.dateSortie AS date) as jour, COUNT(detail) as total " +
	                "FROM ConteneurAffectation ca JOIN ca.detailAffectationConteneurs detail " +
	                "WHERE ca.status = true " +
	                "AND (:codeDeclarant IS NULL OR ca.declaration.declarant.codeDeclarant = :codeDeclarant) " +
	                "AND ca.dateSortie >= :dateDebut AND ca.dateSortie <= :dateFin " +
	                "GROUP BY CAST(ca.dateSortie AS date) " +
	                "ORDER BY jour")
	         List<Object[]> getStatistiquesConteneurJournalieres(@Param("dateDebut") Date dateDebut, 
	                                                            @Param("dateFin") Date dateFin,
	                                                            @Param("codeDeclarant") String codeDeclarant);

	         @Query("SELECT YEAR(ca.dateSortie) as annee, EXTRACT(week FROM ca.dateSortie) as semaine, COUNT(detail) as total " +
	                "FROM ConteneurAffectation ca JOIN ca.detailAffectationConteneurs detail " +
	                "WHERE ca.status = true " +
	                "AND (:codeDeclarant IS NULL OR ca.declaration.declarant.codeDeclarant = :codeDeclarant) " +
	                "AND ca.dateSortie >= :dateDebut AND ca.dateSortie <= :dateFin " +
	                "GROUP BY YEAR(ca.dateSortie), EXTRACT(week FROM ca.dateSortie) " +
	                "ORDER BY annee, semaine")
	         List<Object[]> getStatistiquesConteneurHebdomadaires(@Param("dateDebut") Date dateDebut, 
	                                                             @Param("dateFin") Date dateFin,
	                                                             @Param("codeDeclarant") String codeDeclarant);

	         @Query("SELECT YEAR(ca.dateSortie) as annee, MONTH(ca.dateSortie) as mois, COUNT(detail) as total " +
	                "FROM ConteneurAffectation ca JOIN ca.detailAffectationConteneurs detail " +
	                "WHERE ca.status = true " +
	                "AND (:codeDeclarant IS NULL OR ca.declaration.declarant.codeDeclarant = :codeDeclarant) " +
	                "AND ca.dateSortie >= :dateDebut AND ca.dateSortie <= :dateFin " +
	                "GROUP BY YEAR(ca.dateSortie), MONTH(ca.dateSortie) " +
	                "ORDER BY annee, mois")
	         List<Object[]> getStatistiquesConteneurMensuelles(@Param("dateDebut") Date dateDebut, 
	                                                          @Param("dateFin") Date dateFin,
	                                                          @Param("codeDeclarant") String codeDeclarant);
	      // ====== MÉTHODES MANQUANTES POUR ExternalApiServiceImpl ======

	         @Query("SELECT COUNT(c) FROM ConteneurAffectation c WHERE c.status = false")
	         Long countEnAttenteGlobal();

	         @Query("SELECT COUNT(c) FROM ConteneurAffectation c WHERE c.status = true " +
	                "AND c.dateSortie >= :dateDebut AND c.dateSortie <= :dateFin")
	         Long countSortiesByDateRangeGlobal(@Param("dateDebut") Date dateDebut, 
	                                            @Param("dateFin") Date dateFin);

	         @Query("SELECT COUNT(c) FROM ConteneurAffectation c WHERE c.status = true")
	         Long countByStatusTrue();

	         @Query("SELECT COUNT(c) FROM ConteneurAffectation c WHERE c.status = false " +
	                "AND (:codeDeclarant IS NULL OR c.declaration.declarant.codeDeclarant = :codeDeclarant)")
	         Long countEnAttenteByDeclarant(@Param("codeDeclarant") String codeDeclarant);

	         @Query("SELECT COUNT(c) FROM ConteneurAffectation c WHERE c.status = true " +
	                "AND (:codeDeclarant IS NULL OR c.declaration.declarant.codeDeclarant = :codeDeclarant)")
	         Long countByStatusTrueAndDeclarant(@Param("codeDeclarant") String codeDeclarant);

	         @Query("SELECT CAST(c.dateSortie AS date) as jour, COUNT(c) as total " +
	                "FROM ConteneurAffectation c WHERE c.status = true " +
	                "AND c.dateSortie >= :dateDebut AND c.dateSortie <= :dateFin " +
	                "GROUP BY CAST(c.dateSortie AS date) " +
	                "ORDER BY jour")
	         List<Object[]> getStatistiquesJournalieresGlobal(@Param("dateDebut") Date dateDebut, 
	                                                         @Param("dateFin") Date dateFin);

	         @Query("SELECT YEAR(c.dateSortie) as annee, EXTRACT(week FROM c.dateSortie) as semaine, COUNT(c) as total " +
	                "FROM ConteneurAffectation c WHERE c.status = true " +
	                "AND c.dateSortie >= :dateDebut AND c.dateSortie <= :dateFin " +
	                "GROUP BY YEAR(c.dateSortie), EXTRACT(week FROM c.dateSortie) " +
	                "ORDER BY annee, semaine")
	         List<Object[]> getStatistiquesHebdomadairesGlobal(@Param("dateDebut") Date dateDebut, 
	                                                          @Param("dateFin") Date dateFin);

	         @Query("SELECT YEAR(c.dateSortie) as annee, MONTH(c.dateSortie) as mois, COUNT(c) as total " +
	                "FROM ConteneurAffectation c WHERE c.status = true " +
	                "AND c.dateSortie >= :dateDebut AND c.dateSortie <= :dateFin " +
	                "GROUP BY YEAR(c.dateSortie), MONTH(c.dateSortie) " +
	                "ORDER BY annee, mois")
	         List<Object[]> getStatistiquesMensuellesGlobal(@Param("dateDebut") Date dateDebut, 
	@Param("dateFin") Date dateFin);
	       
	          @Query(value = "SELECT " +
	        	       "COUNT(dac.uuid) as total_conteneurs, " +
	        	       "COUNT(CASE WHEN ca.status = true THEN 1 END) as conteneurs_sortis, " +
	        	       "COUNT(CASE WHEN ca.status = false THEN 1 END) as conteneurs_en_attente " +
	        	       "FROM detail_affectation_conteneur dac " +
	        	       "INNER JOIN conteneur_affectation ca ON dac.conteneuraffictation_uuid = ca.uuid " +
	        	       "INNER JOIN declaration d ON ca.declaration_uuid = d.uuid " +
	        	       "INNER JOIN declarant dec ON d.declarant_uuid = dec.uuid " +
	        	       "WHERE (:codeDeclarant IS NULL OR dec.code_declarant = :codeDeclarant) " +
	        	       "AND (:dateDebut IS NULL OR ca.date_sortie >= CAST(:dateDebut AS date)) " +
	        	       "AND (:dateFin IS NULL OR ca.date_sortie <= CAST(:dateFin AS date))",
	        	       nativeQuery = true)
	        	Object[] getStatistiquesConteneursDetail(
	        	    @Param("codeDeclarant") String codeDeclarant,
	        	    @Param("dateDebut") String dateDebut,  
	        	    @Param("dateFin") String dateFin       
	        	);
	          
	          
	          // methode pour le statistique pour le declarant

	       //  Méthode pour rechercher les conteneurs par terme de recherche et déclarant (erreur ligne 622)
	          @Query(value = "SELECT c.* FROM conteneur_affectation c " +
	        	       "INNER JOIN declaration d ON c.declaration_uuid = d.uuid " +
	        	       "INNER JOIN declarant dec ON d.declarant_uuid = dec.uuid " +
	        	       "WHERE c.status = true " +
	        	       "AND (:codeDeclarant IS NULL OR dec.code_declarant = :codeDeclarant) " +
	        	       "AND (" +
	        	       " LOWER(c.numero) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
	        	       " LOWER(c.reference) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
	        	       " LOWER(c.commune) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
	        	       " LOWER(c.destination) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
	        	       " LOWER(c.nomcomplet_driver) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
	        	       " LOWER(dec.code_declarant) LIKE LOWER(CONCAT('%', :searchTerm, '%'))" +
	        	       ") " +
	        	       "ORDER BY c.date_sortie DESC",
	        	       nativeQuery = true)
	        	Page<ConteneurAffectation> findConteneursBySearchTermAndDeclarant(
	        	        @Param("searchTerm") String searchTerm,
	        	        @Param("codeDeclarant") String codeDeclarant,
	        	        Pageable pageable);
	          
	          //  Méthode pour rechercher les conteneurs par terme de recherche et déclarant deux status 
	          @Query(value = "SELECT c.* FROM conteneur_affectation c " +
	        	       "INNER JOIN declaration d ON c.declaration_uuid = d.uuid " +
	        	       "INNER JOIN declarant dec ON d.declarant_uuid = dec.uuid " +
	        	       "WHERE " +
	        	       "(:codeDeclarant IS NULL OR dec.code_declarant = :codeDeclarant) " +
	        	       "AND (" +
	        	       " LOWER(c.numero) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
	        	       " LOWER(c.reference) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
	        	       " LOWER(c.commune) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
	        	       " LOWER(c.destination) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
	        	       " LOWER(c.nomcomplet_driver) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
	        	       " LOWER(dec.code_declarant) LIKE LOWER(CONCAT('%', :searchTerm, '%'))" +
	        	       ") " +
	        	       "ORDER BY c.uuid DESC",
	        	       nativeQuery = true)
	        	Page<ConteneurAffectation> findConteneursBySearchTermAndDeclarantstatus(
	        	        @Param("searchTerm") String searchTerm,
	        	        @Param("codeDeclarant") String codeDeclarant,
	        	        Pageable pageable);
	   
	       //  Méthode pour trouver les conteneurs par plage de dates globalement
	       @Query(value = "SELECT c.* FROM conteneur_affectation c " +
	               "WHERE c.status = true " +
	               "AND (:dateDebut IS NULL OR DATE(c.date_sortie) >= DATE(:dateDebut)) " +
	               "AND (:dateFin IS NULL OR DATE(c.date_sortie) <= DATE(:dateFin)) " +
	               "ORDER BY c.date_sortie DESC",
	               nativeQuery = true)
	       Page<ConteneurAffectation> findConteneursSortiesParDatesGlobal(
	           @Param("dateDebut") String dateDebut,
	           @Param("dateFin") String dateFin,
	           Pageable pageable);

	       //  Méthode pour compter les conteneurs par code 
	       @Query("SELECT COUNT(detail) FROM ConteneurAffectation ca " +
	               "JOIN ca.detailAffectationConteneurs detail " +
	               "WHERE ca.declaration.declarant.codeDeclarant = :codeDeclarant")
	       Long countConteneursParCode(@Param("codeDeclarant") String codeDeclarant);

	       //  Méthode pour compter les conteneurs sortis par code 
	       @Query("SELECT COUNT(detail) FROM ConteneurAffectation ca " +
	               "JOIN ca.detailAffectationConteneurs detail " +
	               "WHERE ca.status = true " +
	               "AND ca.declaration.declarant.codeDeclarant = :codeDeclarant")
	       Long countConteneursSortisParCode(@Param("codeDeclarant") String codeDeclarant);
	      
	   
	       
	       // ✅ NOUVELLE : Pour DG/DOUANE - vue globale avec filtrages optionnels
	       @Query("SELECT c FROM ConteneurAffectation c " +
	              "WHERE (:dateDebut IS NULL OR c.dateSortie >= :dateDebut) " +
	              "AND (:dateFin IS NULL OR c.dateSortie <= :dateFin) " +
	              "ORDER BY c.dateSortie DESC")
	       Page<ConteneurAffectation> findSortiesWithFilters(
	           @Param("dateDebut") Date dateDebut,
	           @Param("dateFin") Date dateFin,
	           Pageable pageable);
	       //liste rendez globale
		     @Query("SELECT c FROM ConteneurAffectation c ")
		     Page<ConteneurAffectation> findAll(Pageable pageable);
		     
		     @Query("SELECT c FROM ConteneurAffectation c " +
		              "WHERE (:codeDeclarant IS NULL OR c.declaration.declarant.codeDeclarant = :codeDeclarant)" )
		       Page<ConteneurAffectation> findrendezWithFilters(
		           @Param("codeDeclarant") String codeDeclarant,
		           Pageable pageable);
		     @Query("SELECT c FROM ConteneurAffectation c "+
			            "WHERE  (:codeDeclarant IS NULL OR c.declaration.declarant.codeDeclarant = :codeDeclarant) " )
			     Page<ConteneurAffectation> findrendezvousByDeclarant(@Param("codeDeclarant") String codeDeclarant, 
			                                                       Pageable pageable);
	   
		     

		     @Query("SELECT c FROM ConteneurAffectation c WHERE c.status = :status")
		     Page<ConteneurAffectation> findByStatusPaginated(
		         @Param("status") boolean status, 
		         Pageable pageable);
		     @Query("SELECT ca FROM ConteneurAffectation ca " +
		             "JOIN ca.detailAffectationConteneurs detail " +
		             "WHERE detail.numeroConteneur = :numeroConteneur AND ca.reference = :reference")
		      Optional<ConteneurAffectation> findByNumeroConteneurAndReference(
		          @Param("numeroConteneur") String numeroConteneur, 
		          @Param("reference") String reference);
		     
		     //pour le changement du moyen de transport
		     @Query("SELECT c FROM ConteneurAffectation c WHERE c.numero = :numero")
		     Optional<ConteneurAffectation> findByNumeroRdv(@Param("numero") String numero);
		     
		     @Query("SELECT c FROM ConteneurAffectation c " +
		    	       "WHERE c.numero = :numero " +
		    	       "AND c.declaration.declarant.codeDeclarant = :codeDeclarant")
		    	Optional<ConteneurAffectation> findByNumeroAndDeclarantCode(
		    	    @Param("numero") String numero, 
		    	    @Param("codeDeclarant") String codeDeclarant);
		    //pour evolution par jour
		  // Pour la vue globale DG
		     @Query(value = "SELECT COUNT(dac.uuid) " +
		                   "FROM detail_affectation_conteneur dac " +
		                   "INNER JOIN conteneur_affectation c ON dac.conteneuraffictation_uuid = c.uuid " +
		                   "WHERE c.status = true " +
		                   "AND DATE(c.date_sortie) = DATE(:jour)",
		            nativeQuery = true)
		     Long countDetailConteneursParJourGlobal(@Param("jour") Date jour);

		     // Pour les vues filtrées par déclarant
		     @Query(value = "SELECT COUNT(dac.uuid) " +
		                   "FROM detail_affectation_conteneur dac " +
		                   "INNER JOIN conteneur_affectation c ON dac.conteneuraffictation_uuid = c.uuid " +
		                   "INNER JOIN declaration d ON c.declaration_uuid = d.uuid " +
		                   "INNER JOIN declarant dec ON d.declarant_uuid = dec.uuid " +
		                   "WHERE c.status = true " +
		                   "AND DATE(c.date_sortie) = DATE(:jour) " +
		                   "AND (:codeDeclarant IS NULL OR dec.code_declarant = :codeDeclarant)",
		            nativeQuery = true)
		     Long countDetailConteneursParJour(@Param("jour") Date jour, 
		                                       @Param("codeDeclarant") String codeDeclarant);
		     
		 
		     @Query("SELECT COUNT(detail) FROM ConteneurAffectation ca " +
		            "JOIN ca.detailAffectationConteneurs detail " +
		            "JOIN ca.declaration d " +
		            "JOIN d.declarant dec " +
		            "WHERE ca.status = true " +
		            "AND CAST(ca.dateSortie AS date) = CAST(:date AS date) " +
		            "AND (:codeDeclarant IS NULL OR dec.codeDeclarant = :codeDeclarant)")
		     Long countConteneursSortiesByDateAndDeclarant(@Param("date") Date date, 
		                                                  @Param("codeDeclarant") String codeDeclarant);
		     
		  // 1. Compter les conteneurs par destination (simple et sûr)
		     @Query("SELECT ca.destination, COUNT(detail) " +
		            "FROM ConteneurAffectation ca " +
		            "JOIN ca.detailAffectationConteneurs detail " +
		            "WHERE ca.status = true " +
		            "GROUP BY ca.destination " +
		            "ORDER BY COUNT(detail) DESC")
		     List<Object[]> countConteneursParDestination();

		     // 2. Compter par destination pour une période (sans fonction DATE)
		     @Query("SELECT ca.destination, COUNT(detail) " +
		            "FROM ConteneurAffectation ca " +
		            "JOIN ca.detailAffectationConteneurs detail " +
		            "WHERE ca.status = true " +
		            "AND ca.dateSortie BETWEEN :dateDebut AND :dateFin " +
		            "GROUP BY ca.destination " +
		            "ORDER BY COUNT(detail) DESC")
		     List<Object[]> countConteneursParDestinationPeriode(
		         @Param("dateDebut") Date dateDebut, 
		         @Param("dateFin") Date dateFin
		     );

		     // 3. Compter par destination pour un déclarant
		     @Query("SELECT ca.destination, COUNT(detail) " +
		            "FROM ConteneurAffectation ca " +
		            "JOIN ca.detailAffectationConteneurs detail " +
		            "JOIN ca.declaration d " +
		            "JOIN d.declarant dec " +
		            "WHERE ca.status = true " +
      "AND (:codeDeclarant IS NULL OR dec.codeDeclarant = :codeDeclarant)" +
		            "GROUP BY ca.destination " +
		            "ORDER BY COUNT(detail) DESC")
		     List<Object[]> countConteneursParDestinationDeclarant(@Param("codeDeclarant") String codeDeclarant);

		     // 4. Statistiques complètes par destination
		     @Query("SELECT ca.destination, COUNT(detail), " +
		            "SUM(CASE WHEN detail.status = true THEN 1 ELSE 0 END) as sortis, " +
		            "SUM(CASE WHEN detail.status = false THEN 1 ELSE 0 END) as enAttente " +
		            "FROM ConteneurAffectation ca " +
		            "JOIN ca.detailAffectationConteneurs detail " +
		            "GROUP BY ca.destination " +
		            "ORDER BY COUNT(detail) DESC")
		     List<Object[]> getStatistiquesCompletesPardestination();

		     // 5. Conteneurs par destination aujourd'hui (sans DATE function)
		     @Query("SELECT ca.destination, COUNT(detail) " +
		            "FROM ConteneurAffectation ca " +
		            "JOIN ca.detailAffectationConteneurs detail " +
		            "WHERE ca.status = true " +
		            "AND YEAR(ca.dateSortie) = YEAR(CURRENT_DATE) " +
		            "AND MONTH(ca.dateSortie) = MONTH(CURRENT_DATE) " +
		            "AND DAY(ca.dateSortie) = DAY(CURRENT_DATE) " +
		            "GROUP BY ca.destination " +
		            "ORDER BY COUNT(detail) DESC")
		     List<Object[]> countConteneursParDestinationAujourdhui();

		     // 6. Version alternative pour aujourd'hui (plus compatible)
		     @Query("SELECT ca.destination, COUNT(detail) " +
		            "FROM ConteneurAffectation ca " +
		            "JOIN ca.detailAffectationConteneurs detail " +
		            "WHERE ca.status = true " +
		            "AND ca.dateSortie >= CURRENT_DATE " +
		            "AND ca.dateSortie < CURRENT_DATE + 1 " +
		            "GROUP BY ca.destination " +
		            "ORDER BY COUNT(detail) DESC")
		     List<Object[]> countConteneursParDestinationAujourdhuiV2();

		     // 7. Conteneurs par destination depuis une date
		     @Query("SELECT ca.destination, COUNT(detail) " +
		            "FROM ConteneurAffectation ca " +
		            "JOIN ca.detailAffectationConteneurs detail " +
		            "WHERE ca.status = true " +
		            "AND ca.dateSortie >= :dateDebut " +
		            "GROUP BY ca.destination " +
		            "ORDER BY COUNT(detail) DESC")
		     List<Object[]> countConteneursParDestinationDepuis(@Param("dateDebut") Date dateDebut);
		  // 12. Requête ultra-simple qui fonctionne à coup sûr
		     @Query("SELECT ca.destination, COUNT(ca) " +
		            "FROM ConteneurAffectation ca " +
		            "WHERE ca.status = true " +
		            "GROUP BY ca.destination " +
		            "ORDER BY COUNT(ca) DESC")
		     List<Object[]> countRendezVousParDestination();
		     @Query("SELECT ca.destination, ca.dateSortie, COUNT(detail) " +
		    	       "FROM ConteneurAffectation ca " +
		    	       "JOIN ca.detailAffectationConteneurs detail " +
		    	       "WHERE ca.status = true " +
		    	       "AND ca.dateSortie BETWEEN :dateDebut AND :dateFin " +
		    	       "GROUP BY ca.destination, ca.dateSortie " +
		    	       "ORDER BY ca.dateSortie DESC, COUNT(detail) DESC")
		    	List<Object[]> getEvolutionParDestination(
		    	    @Param("dateDebut") Date dateDebut, 
		    	    @Param("dateFin") Date dateFin);
		    	boolean existsByDeclarationUuidAndStatusTrue(String declarationUuid);
		    	@Query(value = "SELECT COUNT(*) FROM conteneur_affectation WHERE declaration_uuid = ?1 AND status = true", nativeQuery = true)
		    	int countActiveContainersByDeclaration(String declarationUuid);
		    	//conteneurs par type
		    	@Query("SELECT COUNT(dac) FROM ConteneurAffectation ca " +
		    		       "JOIN ca.detailAffectationConteneurs dac " +
		    		       "WHERE ca.status = true " +
		    		       "AND (dac.typeConteneur LIKE '20%' OR dac.typeConteneur LIKE '%20%')")
		    		Long countConteneurs20PiedsSortis();

		    		@Query("SELECT COUNT(dac) FROM ConteneurAffectation ca " +
		    		       "JOIN ca.detailAffectationConteneurs dac " +
		    		       "WHERE ca.status = true " +
		    		       "AND (dac.typeConteneur LIKE '40%' OR dac.typeConteneur LIKE '%40%')")
		    		Long countConteneurs40PiedsSortis();
		    		
		    		//par declarant
		    		// Versions filtrées par déclarant
		    		@Query("SELECT COUNT(dac) FROM ConteneurAffectation ca " +
		    		       "JOIN ca.detailAffectationConteneurs dac " +
		    		       "JOIN ca.declaration d " +
		   		              "JOIN d.declarant dec " +
		    			       "WHERE ca.status = true " +
		    			       "AND dec.codeDeclarant = :codeDeclarant " +
		    		       "AND (dac.typeConteneur LIKE '20%' OR dac.typeConteneur LIKE '%20%')")
		    		Long countConteneurs20PiedsSortisParDeclarant(@Param("codeDeclarant") String codeDeclarant);

		    		@Query("SELECT COUNT(dac) FROM ConteneurAffectation ca " +
		    		       "JOIN ca.detailAffectationConteneurs dac " +
		    		       "JOIN ca.declaration d " +
		   		              "JOIN d.declarant dec " +
		    			       "WHERE ca.status = true " +
		    			       "AND dec.codeDeclarant = :codeDeclarant " +
		    		       "AND (dac.typeConteneur LIKE '40%' OR dac.typeConteneur LIKE '%40%')")
		    		Long countConteneurs40PiedsSortisParDeclarant(@Param("codeDeclarant") String codeDeclarant);
		    		//autre pieds
		    		@Query("SELECT COUNT(dac) FROM ConteneurAffectation ca " +
		    			       "JOIN ca.detailAffectationConteneurs dac " +
		    			       "JOIN ca.declaration d " +
		   		              "JOIN d.declarant dec " +
		    			       "WHERE ca.status = true " +
		    			       "AND dec.codeDeclarant = :codeDeclarant " +
		    			       "AND dac.typeConteneur NOT LIKE '20%' " +
		    			       "AND dac.typeConteneur NOT LIKE '%20%' " +
		    			       "AND dac.typeConteneur NOT LIKE '40%' " +
		    			       "AND dac.typeConteneur NOT LIKE '%40%'")
		    			Long countConteneursAutresTypesSortisParDeclarant(@Param("codeDeclarant") String codeDeclarant);
		    		@Query("SELECT COUNT(dac) FROM ConteneurAffectation ca " +
		    			       "JOIN ca.detailAffectationConteneurs dac " +
		    			       "WHERE ca.status = true " +
		    			       "AND dac.typeConteneur NOT LIKE '20%' " +
		    			       "AND dac.typeConteneur NOT LIKE '%20%' " +
		    			       "AND dac.typeConteneur NOT LIKE '40%' " +
		    			       "AND dac.typeConteneur NOT LIKE '%40%'")
		    			Long countConteneursAutresTypesSortis();

		    		 @Query("SELECT ca FROM ConteneurAffectation ca WHERE ca.declaration.uuid = :declarationUuid")
		    		    List<ConteneurAffectation> findByDeclarationUuid(@Param("declarationUuid") String declarationUuid);

		    		    @Query("SELECT COUNT(ca) FROM ConteneurAffectation ca WHERE ca.declaration.uuid = :declarationUuid AND ca.dateSortie IS NOT NULL")
		    		    int countSortedContainersByDeclaration(@Param("declarationUuid") String declarationUuid);
						


						//----------------------------------------------------------------------------------------
		    		    @Query("SELECT ca FROM ConteneurAffectation ca WHERE ca.dateCreated between :dateDebut and :dateFin AND (lower(ca.numero) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.reference) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.commune) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.destination) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.nomcompletDriver) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.declaration.declarant.codeDeclarant) LIKE CONCAT('%', lower(:key), '%')) AND ca.status = :status")
		    		    Page<ConteneurAffectation> findByPeriodeAndKeyAndStatus(@Param("dateDebut") Date dateDebut, @Param("dateFin") Date dateFin, @Param("key") String key, @Param("status") boolean status, Pageable pageable);

		    		    @Query("SELECT ca FROM ConteneurAffectation ca WHERE (lower(ca.numero) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.reference) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.commune) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.destination) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.nomcompletDriver) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.declaration.declarant.codeDeclarant) LIKE CONCAT('%', lower(:key), '%')) AND ca.status = :status")
		    		    Page<ConteneurAffectation> findByKeyAndStatus(@Param("key") String key, @Param("status") boolean status, Pageable pageable);
						@Query("SELECT ca FROM ConteneurAffectation ca WHERE ca.dateCreated between :dateDebut and :dateFin and ca.status = :status")
						Page<ConteneurAffectation> findByPeriodeAndStatus(@Param("dateDebut") Date dateDebut, @Param("dateFin") Date dateFin, @Param("status") boolean status, Pageable pageable);
						

						@Query("SELECT ca FROM ConteneurAffectation ca WHERE ca.declaration.declarant.uuid = :declarationUuid")
						Page<ConteneurAffectation> findByDeclarationUuid(@Param("declarationUuid") String declarationUuid, Pageable pageable);

						@Query("SELECT ca FROM ConteneurAffectation ca WHERE ca.declaration.declarant.uuid = :declarationUuid AND ca.dateCreated between :dateDebut and :dateFin AND (lower(ca.numero) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.reference) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.commune) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.destination) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.nomcompletDriver) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.declaration.declarant.codeDeclarant) LIKE CONCAT('%', lower(:key), '%')) AND ca.status = :status")
						Page<ConteneurAffectation> findByDeclarationUuidAndDateCreatedBetweenAndStatusAndKey(@Param("declarationUuid") String declarationUuid, @Param("dateDebut") Date dateDebut, @Param("dateFin") Date dateFin, @Param("status") boolean status, @Param("key") String key, Pageable pageable);

						@Query("SELECT ca FROM ConteneurAffectation ca WHERE ca.declaration.declarant.uuid = :declarationUuid AND ca.dateCreated between :dateDebut and :dateFin AND ca.status = :status")
						Page<ConteneurAffectation> findByDeclarationUuidAndDateCreatedBetweenAndStatus(@Param("declarationUuid") String declarationUuid, @Param("dateDebut") Date dateDebut, @Param("dateFin") Date dateFin, @Param("status") boolean status, Pageable pageable);

						@Query("SELECT ca FROM ConteneurAffectation ca WHERE ca.declaration.declarant.uuid = :declarationUuid AND (lower(ca.numero) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.reference) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.commune) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.destination) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.nomcompletDriver) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.declaration.declarant.codeDeclarant) LIKE CONCAT('%', lower(:key), '%')) AND ca.status = :status")
						Page<ConteneurAffectation> findByDeclarationUuidAndKeyAndStatus(@Param("declarationUuid") String declarationUuid, @Param("key") String key, @Param("status") boolean status, Pageable pageable);

						@Query("SELECT ca FROM ConteneurAffectation ca WHERE ca.declaration.declarant.uuid = :declarationUuid AND ca.status = :status")
						Page<ConteneurAffectation> findByDeclarationUuidAndStatus(@Param("declarationUuid") String declarationUuid, @Param("status") boolean status, Pageable pageable);

						// Méthodes pour LIVREUR (sans status)
						@Query("SELECT ca FROM ConteneurAffectation ca WHERE ca.declaration.declarant.uuid = :declarationUuid AND ca.dateCreated between :dateDebut and :dateFin AND (lower(ca.numero) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.reference) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.commune) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.destination) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.nomcompletDriver) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.declaration.declarant.codeDeclarant) LIKE CONCAT('%', lower(:key), '%'))")
						Page<ConteneurAffectation> findByDeclarationUuidAndDateCreatedBetweenAndKey(@Param("declarationUuid") String declarationUuid, @Param("dateDebut") Date dateDebut, @Param("dateFin") Date dateFin, @Param("key") String key, Pageable pageable);

						@Query("SELECT ca FROM ConteneurAffectation ca WHERE ca.declaration.declarant.uuid = :declarationUuid AND ca.dateCreated between :dateDebut and :dateFin")
						Page<ConteneurAffectation> findByDeclarationUuidAndDateCreatedBetween(@Param("declarationUuid") String declarationUuid, @Param("dateDebut") Date dateDebut, @Param("dateFin") Date dateFin, Pageable pageable);

						@Query("SELECT ca FROM ConteneurAffectation ca WHERE ca.declaration.declarant.uuid = :declarationUuid AND (lower(ca.numero) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.reference) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.commune) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.destination) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.nomcompletDriver) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.declaration.declarant.codeDeclarant) LIKE CONCAT('%', lower(:key), '%'))")
						Page<ConteneurAffectation> findByDeclarationUuidAndKey(@Param("declarationUuid") String declarationUuid, @Param("key") String key, Pageable pageable);

						// Méthodes globales (sans status)
						@Query("SELECT ca FROM ConteneurAffectation ca WHERE ca.dateCreated between :dateDebut and :dateFin AND (lower(ca.numero) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.reference) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.commune) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.destination) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.nomcompletDriver) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.declaration.declarant.codeDeclarant) LIKE CONCAT('%', lower(:key), '%'))")
						Page<ConteneurAffectation> findByPeriodeAndKey(@Param("dateDebut") Date dateDebut, @Param("dateFin") Date dateFin, @Param("key") String key, Pageable pageable);

						@Query("SELECT ca FROM ConteneurAffectation ca WHERE ca.dateCreated between :dateDebut and :dateFin")
						Page<ConteneurAffectation> findByPeriode(@Param("dateDebut") Date dateDebut, @Param("dateFin") Date dateFin, Pageable pageable);

						@Query("SELECT ca FROM ConteneurAffectation ca WHERE (lower(ca.numero) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.reference) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.commune) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.destination) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.nomcompletDriver) LIKE CONCAT('%', lower(:key), '%') OR lower(ca.declaration.declarant.codeDeclarant) LIKE CONCAT('%', lower(:key), '%'))")
						Page<ConteneurAffectation> findByKey(@Param("key") String key, Pageable pageable);
						
						
}