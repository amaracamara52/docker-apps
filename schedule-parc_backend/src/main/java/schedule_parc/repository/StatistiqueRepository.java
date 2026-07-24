package schedule_parc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import schedule_parc.domain.Declaration;

import java.util.Date;
import java.util.List;

@Repository
public interface StatistiqueRepository extends JpaRepository<Declaration, String> {

    // Statistiques par bureau pour une date spécifique
    @Query(value = """
        SELECT 
            d.code_office as codeOffice,
            d.office as office,
            TO_CHAR(ca.date_sortie, 'YYYY-MM-DD') as dateStr,
            COUNT(CASE WHEN LOWER(dac.type_conteneur) LIKE '%20%' AND dac.status = true THEN 1 END) as conteneurs20Pieds,
            COUNT(CASE WHEN LOWER(dac.type_conteneur) LIKE '%40%' AND dac.status = true THEN 1 END) as conteneurs40Pieds
        FROM declaration d 
        INNER JOIN conteneur_affectation ca ON d.uuid = ca.declaration_uuid
        INNER JOIN detail_affectation_conteneur dac ON ca.uuid = dac.conteneuraffictation_uuid
        WHERE DATE(ca.date_sortie) = DATE(:date)
        AND ca.date_sortie IS NOT NULL
        AND dac.status = true
        GROUP BY d.code_office, d.office, TO_CHAR(ca.date_sortie, 'YYYY-MM-DD')
        ORDER BY d.office
        """, nativeQuery = true)
    List<Object[]> findStatistiquesParBureauEtDate(@Param("date") Date date);

    // Statistiques par bureau entre deux dates
    @Query(value = """
        SELECT 
            d.code_office as codeOffice,
            d.office as office,
            TO_CHAR(ca.date_sortie, 'YYYY-MM-DD') as dateStr,
            COUNT(CASE WHEN LOWER(dac.type_conteneur) LIKE '%20%' AND dac.status = true THEN 1 END) as conteneurs20Pieds,
            COUNT(CASE WHEN LOWER(dac.type_conteneur) LIKE '%40%' AND dac.status = true THEN 1 END) as conteneurs40Pieds
        FROM declaration d 
        INNER JOIN conteneur_affectation ca ON d.uuid = ca.declaration_uuid
        INNER JOIN detail_affectation_conteneur dac ON ca.uuid = dac.conteneuraffictation_uuid
        WHERE DATE(ca.date_sortie) BETWEEN DATE(:dateDebut) AND DATE(:dateFin)
        AND ca.date_sortie IS NOT NULL
        AND dac.status = true
        GROUP BY d.code_office, d.office, TO_CHAR(ca.date_sortie, 'YYYY-MM-DD')
        ORDER BY d.office, TO_CHAR(ca.date_sortie, 'YYYY-MM-DD')
        """, nativeQuery = true)
    List<Object[]> findStatistiquesParBureauEntreDates(@Param("dateDebut") Date dateDebut, @Param("dateFin") Date dateFin);

    // Résumé par bureau sur une période (pour rapport entre deux dates)
    @Query(value = """
        SELECT 
            d.code_office as codeOffice,
            d.office as office,
            'RESUME' as dateStr,
            COUNT(CASE WHEN LOWER(dac.type_conteneur) LIKE '%20%' AND dac.status = true THEN 1 END) as conteneurs20Pieds,
            COUNT(CASE WHEN LOWER(dac.type_conteneur) LIKE '%40%' AND dac.status = true THEN 1 END) as conteneurs40Pieds
        FROM declaration d 
        INNER JOIN conteneur_affectation ca ON d.uuid = ca.declaration_uuid
        INNER JOIN detail_affectation_conteneur dac ON ca.uuid = dac.conteneuraffictation_uuid
        WHERE DATE(ca.date_sortie) BETWEEN DATE(:dateDebut) AND DATE(:dateFin)
        AND ca.date_sortie IS NOT NULL
        AND dac.status = true
        GROUP BY d.code_office, d.office
        ORDER BY d.office
        """, nativeQuery = true)
    List<Object[]> findResumeStatistiquesParBureau(@Param("dateDebut") Date dateDebut, @Param("dateFin") Date dateFin);

    // Statistiques globales journalières
    @Query(value = """
        SELECT 
            'GLOBAL' as codeOffice,
            'Tous bureaux' as office,
            TO_CHAR(ca.date_sortie, 'YYYY-MM-DD') as dateStr,
            COUNT(CASE WHEN LOWER(dac.type_conteneur) LIKE '%20%' AND dac.status = true THEN 1 END) as conteneurs20Pieds,
            COUNT(CASE WHEN LOWER(dac.type_conteneur) LIKE '%40%' AND dac.status = true THEN 1 END) as conteneurs40Pieds
        FROM declaration d 
        INNER JOIN conteneur_affectation ca ON d.uuid = ca.declaration_uuid
        INNER JOIN detail_affectation_conteneur dac ON ca.uuid = dac.conteneuraffictation_uuid
        WHERE DATE(ca.date_sortie) BETWEEN DATE(:dateDebut) AND DATE(:dateFin)
        AND ca.date_sortie IS NOT NULL
        AND dac.status = true
        GROUP BY TO_CHAR(ca.date_sortie, 'YYYY-MM-DD')
        ORDER BY TO_CHAR(ca.date_sortie, 'YYYY-MM-DD')
        """, nativeQuery = true)
    List<Object[]> findStatistiquesGlobalesEntreDates(@Param("dateDebut") Date dateDebut, @Param("dateFin") Date dateFin);
}