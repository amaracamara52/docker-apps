package schedule_parc.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import schedule_parc.dto.StatistiqueConteneurDTO;
import schedule_parc.dto.StatistiqueRapportDTO;
import schedule_parc.domain.Utilisateur;
import schedule_parc.enume.EnumRole;
import schedule_parc.mapper.StatistiqueMapper;
import schedule_parc.repository.StatistiqueRepository;
import schedule_parc.service.StatistiqueConteneurDouneService;
import schedule_parc.service.UtilisateurService;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class StatistiqueConteneurDouneServiceImpl implements StatistiqueConteneurDouneService {

    private static final Logger log = LoggerFactory.getLogger(StatistiqueConteneurDouneServiceImpl.class);

    @Autowired
    private StatistiqueRepository statistiqueRepository;

    @Autowired
    private UtilisateurServiceImpl utilisateurService;

    @Override
    public List<StatistiqueConteneurDTO> getStatistiquesJournalieres(Date date) {
        try {
            log.info("=== RÉCUPÉRATION STATISTIQUES JOURNALIÈRES ===");
            log.info("Date recherchée: {}", date);

            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);

            List<Object[]> results;

            if (roleUtilisateur == EnumRole.DOUANE || roleUtilisateur == EnumRole.DG  || roleUtilisateur == EnumRole.DGA || roleUtilisateur == EnumRole.DIS || roleUtilisateur == EnumRole.CHEF_BUREAU_PARC) {
                results = statistiqueRepository.findStatistiquesParBureauEtDate(date);
            } else {
                throw new RuntimeException("Accès non autorisé aux statistiques");
            }

            log.info("Résultats trouvés: {}", results.size());
            return StatistiqueMapper.mapToStatistiqueDTO(results);

        } catch (Exception e) {
            log.error("Erreur lors de la récupération des statistiques journalières", e);
            throw new RuntimeException("Erreur lors de la récupération: " + e.getMessage(), e);
        }
    }

    @Override
    public List<StatistiqueConteneurDTO> getStatistiquesPeriode(Date dateDebut, Date dateFin) {
        try {
            log.info("=== RÉCUPÉRATION STATISTIQUES PAR PÉRIODE ===");
            log.info("Période: {} - {}", dateDebut, dateFin);

            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);

            List<Object[]> results;

            if (roleUtilisateur == EnumRole.DOUANE || roleUtilisateur == EnumRole.DG  || roleUtilisateur == EnumRole.DGA || roleUtilisateur == EnumRole.DIS || roleUtilisateur == EnumRole.CHEF_BUREAU_PARC) {
                results = statistiqueRepository.findStatistiquesParBureauEntreDates(dateDebut, dateFin);
            } else {
                throw new RuntimeException("Accès non autorisé aux statistiques");
            }

            log.info("Résultats trouvés: {}", results.size());
            return StatistiqueMapper.mapToStatistiqueDTO(results);

        } catch (Exception e) {
            log.error("Erreur lors de la récupération des statistiques par période", e);
            throw new RuntimeException("Erreur lors de la récupération: " + e.getMessage(), e);
        }
    }

    @Override
    public List<StatistiqueConteneurDTO> getResumeBureaux(Date dateDebut, Date dateFin) {
        try {
            log.info("=== RÉCUPÉRATION RÉSUMÉ PAR BUREAU ===");
            log.info("Période: {} - {}", dateDebut, dateFin);

            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);

            List<Object[]> results;

            if (roleUtilisateur == EnumRole.DOUANE || roleUtilisateur == EnumRole.DG  || roleUtilisateur == EnumRole.DGA || roleUtilisateur == EnumRole.DIS || roleUtilisateur == EnumRole.CHEF_BUREAU_PARC) {
                results = statistiqueRepository.findResumeStatistiquesParBureau(dateDebut, dateFin);
            } else {
                throw new RuntimeException("Accès non autorisé aux statistiques");
            }

            log.info("Bureaux trouvés: {}", results.size());
            return StatistiqueMapper.mapToStatistiqueDTO(results);

        } catch (Exception e) {
            log.error("Erreur lors de la récupération du résumé par bureau", e);
            throw new RuntimeException("Erreur lors de la récupération: " + e.getMessage(), e);
        }
    }

    @Override
    public List<StatistiqueConteneurDTO> getStatistiquesGlobales(Date dateDebut, Date dateFin) {
        try {
            log.info("=== RÉCUPÉRATION STATISTIQUES GLOBALES ===");
            log.info("Période: {} - {}", dateDebut, dateFin);

            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);

            List<Object[]> results;

            if (roleUtilisateur == EnumRole.DOUANE || roleUtilisateur == EnumRole.DG  || roleUtilisateur == EnumRole.DGA || roleUtilisateur == EnumRole.DIS || roleUtilisateur == EnumRole.CHEF_BUREAU_PARC) {
                results = statistiqueRepository.findStatistiquesGlobalesEntreDates(dateDebut, dateFin);
            } else {
                throw new RuntimeException("Accès non autorisé aux statistiques globales");
            }

            log.info("Statistiques globales trouvées: {}", results.size());
            return StatistiqueMapper.mapToStatistiqueDTO(results);

        } catch (Exception e) {
            log.error("Erreur lors de la récupération des statistiques globales", e);
            throw new RuntimeException("Erreur lors de la récupération: " + e.getMessage(), e);
        }
    }

    @Override
    public List<StatistiqueRapportDTO> getRapportJournalier(Date date) {
        try {
            log.info("=== GÉNÉRATION RAPPORT JOURNALIER ===");
            log.info("Date du rapport: {}", date);

            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);

            List<Object[]> results;

            if (roleUtilisateur == EnumRole.DOUANE || roleUtilisateur == EnumRole.DG  || roleUtilisateur == EnumRole.DGA || roleUtilisateur == EnumRole.DIS || roleUtilisateur == EnumRole.CHEF_BUREAU_PARC) {
                results = statistiqueRepository.findStatistiquesParBureauEtDate(date);
            } else {
                throw new RuntimeException("Accès non autorisé aux rapports");
            }

            log.info("Données trouvées pour {} bureau(x)", results.size());
            return StatistiqueMapper.mapToRapportDTO(results, date);

        } catch (Exception e) {
            log.error("Erreur lors de la génération du rapport journalier", e);
            throw new RuntimeException("Erreur lors de la génération du rapport: " + e.getMessage(), e);
        }
    }

    @Override
    public List<StatistiqueRapportDTO> getRapportPeriode(Date dateDebut, Date dateFin) {
        try {
            log.info("=== GÉNÉRATION RAPPORT PÉRIODE ===");
            log.info("Période du rapport: {} - {}", dateDebut, dateFin);

            Utilisateur utilisateurCourant = utilisateurService.getCurentUtilisateur();
            EnumRole roleUtilisateur = utilisateurCourant.getRoles().get(0);

            List<Object[]> results;

            if (roleUtilisateur == EnumRole.DOUANE || roleUtilisateur == EnumRole.DG  || roleUtilisateur == EnumRole.DGA || roleUtilisateur == EnumRole.DIS || roleUtilisateur == EnumRole.CHEF_BUREAU_PARC) {
                results = statistiqueRepository.findResumeStatistiquesParBureau(dateDebut, dateFin);
            } else {
                throw new RuntimeException("Accès non autorisé aux rapports");
            }

            log.info("Données trouvées pour {} bureau(x)", results.size());
            return StatistiqueMapper.mapToRapportPeriodeDTO(results, dateDebut, dateFin);

        } catch (Exception e) {
            log.error("Erreur lors de la génération du rapport période", e);
            throw new RuntimeException("Erreur lors de la génération du rapport: " + e.getMessage(), e);
        }
    }

    @Override
    public List<StatistiqueConteneurDTO> getStatistiquesAujourdhui() {
        return getStatistiquesJournalieres(new Date());
    }

    @Override
    public List<StatistiqueConteneurDTO> getStatistiquesSemaine() {
        Calendar cal = Calendar.getInstance();
        Date dateFin = cal.getTime();
        
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        Date dateDebut = cal.getTime();
        
        return getStatistiquesPeriode(dateDebut, dateFin);
    }

    @Override
    public List<StatistiqueConteneurDTO> getStatistiquesMois() {
        Calendar cal = Calendar.getInstance();
        Date dateFin = cal.getTime();
        
        cal.set(Calendar.DAY_OF_MONTH, 1);
        Date dateDebut = cal.getTime();
        
        return getStatistiquesPeriode(dateDebut, dateFin);
    }
}