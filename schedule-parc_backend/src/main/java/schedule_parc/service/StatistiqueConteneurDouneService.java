package schedule_parc.service;

import schedule_parc.dto.StatistiqueConteneurDTO;
import java.util.Date;
import java.util.List;
import schedule_parc.dto.StatistiqueRapportDTO;
public interface StatistiqueConteneurDouneService {
	List<StatistiqueConteneurDTO> getStatistiquesJournalieres(Date date);
    List<StatistiqueConteneurDTO> getStatistiquesPeriode(Date dateDebut, Date dateFin);
    List<StatistiqueConteneurDTO> getResumeBureaux(Date dateDebut, Date dateFin);
    List<StatistiqueConteneurDTO> getStatistiquesGlobales(Date dateDebut, Date dateFin);
    List<StatistiqueConteneurDTO> getStatistiquesAujourdhui();
    List<StatistiqueConteneurDTO> getStatistiquesSemaine();
    List<StatistiqueConteneurDTO> getStatistiquesMois();

 // Nouveaux rapports
    List<StatistiqueRapportDTO> getRapportJournalier(Date date);
    List<StatistiqueRapportDTO> getRapportPeriode(Date dateDebut, Date dateFin);

}
