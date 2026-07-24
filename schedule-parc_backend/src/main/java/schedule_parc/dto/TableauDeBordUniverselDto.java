package schedule_parc.dto;

import java.util.Date;
import java.util.List;

import java.util.Map;



public class TableauDeBordUniverselDto  {
	// Informations de l'utilisateur et contexte
    private String roleUtilisateur;
    private String codeDeclarantUtilisateur; // Pour les déclarants
    private boolean isFiltered; // Indique si des filtres sont appliqués
    
 // Filtres appliqués
    private String codeDeclarantFiltre;
    private Date dateDebut;
    private Date dateFin;
    
 // Statistiques principales
    private Long totalConteneursSortisAujourdhui;
    private Long totalConteneursSortisSemaine;
    private Long totalConteneursSortisMois;
    private Long totalConteneursSortisTotal;
    private Long totalConteneursEnAttente;
    private Long totalDeclarationsActives;
    
    // Détails statistiques
    private List<StatistiquesJournalieresDto> statistiquesJournalieres;
    private List<StatistiquesHebdomadairesDto> statistiquesHebdomadaires;
    private List<StatistiquesMensuellesDto> statistiquesMensuelles;
    private List<Map<String, Object>> statistiquesParDestination;
    private List<Map<String, Object>> statistiquesCompletesParDestination;
    private List<Map<String, Object>> top5Destinations;
    private List<Map<String, Object>> evolutionParDestination;

    // Liste des conteneurs
    private PageDataDto<ConteneurAffectationDto> listeConteneursSortis;
    
    // Données spécifiques DG
    private List<String> codesDeclarantsDisponibles;
    
 // Messages contextuels
    private String titreTableauDeBord;
    private String messageContextuel;
    public TableauDeBordUniverselDto() {
    }

    // Getters et setters...
    public String getRoleUtilisateur() {
        return roleUtilisateur;
    }

    public void setRoleUtilisateur(String roleUtilisateur) {
        this.roleUtilisateur = roleUtilisateur;
    }
    public String getCodeDeclarantUtilisateur() {
        return codeDeclarantUtilisateur;
    }

    public void setCodeDeclarantUtilisateur(String codeDeclarantUtilisateur) {
        this.codeDeclarantUtilisateur = codeDeclarantUtilisateur;
    }

    public boolean isFiltered() {
        return isFiltered;
    }

    public void setFiltered(boolean filtered) {
        isFiltered = filtered;
    }

    public String getCodeDeclarantFiltre() {
        return codeDeclarantFiltre;
    }
    public void setCodeDeclarantFiltre(String codeDeclarantFiltre) {
        this.codeDeclarantFiltre = codeDeclarantFiltre;
    }

    public Date getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(Date dateDebut) {
        this.dateDebut = dateDebut;
    }

    public Date getDateFin() {
        return dateFin;
    }
    public void setDateFin(Date dateFin) {
        this.dateFin = dateFin;
    }

    public Long getTotalConteneursSortisAujourdhui() {
        return totalConteneursSortisAujourdhui;
    }

    public void setTotalConteneursSortisAujourdhui(Long totalConteneursSortisAujourdhui) {
        this.totalConteneursSortisAujourdhui = totalConteneursSortisAujourdhui;
    }

    public Long getTotalConteneursSortisSemaine() {
        return totalConteneursSortisSemaine;
    }
    public void setTotalConteneursSortisSemaine(Long totalConteneursSortisSemaine) {
        this.totalConteneursSortisSemaine = totalConteneursSortisSemaine;
    }

    public Long getTotalConteneursSortisMois() {
        return totalConteneursSortisMois;
    }

    public void setTotalConteneursSortisMois(Long totalConteneursSortisMois) {
        this.totalConteneursSortisMois = totalConteneursSortisMois;
    }
    public Long getTotalConteneursSortisTotal() {
        return totalConteneursSortisTotal;
    }

    public void setTotalConteneursSortisTotal(Long totalConteneursSortisTotal) {
        this.totalConteneursSortisTotal = totalConteneursSortisTotal;
    }

    public Long getTotalConteneursEnAttente() {
        return totalConteneursEnAttente;
    }

    public void setTotalConteneursEnAttente(Long totalConteneursEnAttente) {
        this.totalConteneursEnAttente = totalConteneursEnAttente;
    }

    public Long getTotalDeclarationsActives() {
        return totalDeclarationsActives;
    }

    public void setTotalDeclarationsActives(Long totalDeclarationsActives) {
        this.totalDeclarationsActives = totalDeclarationsActives;
    }

    public List<StatistiquesJournalieresDto> getStatistiquesJournalieres() {
        return statistiquesJournalieres;
    }

    public void setStatistiquesJournalieres(List<StatistiquesJournalieresDto> statistiquesJournalieres) {
        this.statistiquesJournalieres = statistiquesJournalieres;
    }

    public List<StatistiquesHebdomadairesDto> getStatistiquesHebdomadaires() {
        return statistiquesHebdomadaires;
    }

    public void setStatistiquesHebdomadaires(List<StatistiquesHebdomadairesDto> statistiquesHebdomadaires) {
        this.statistiquesHebdomadaires = statistiquesHebdomadaires;
    }
    public List<StatistiquesMensuellesDto> getStatistiquesMensuelles() {
        return statistiquesMensuelles;
    }

    public void setStatistiquesMensuelles(List<StatistiquesMensuellesDto> statistiquesMensuelles) {
        this.statistiquesMensuelles = statistiquesMensuelles;
    }

    public PageDataDto<ConteneurAffectationDto> getListeConteneursSortis() {
        return listeConteneursSortis;
    }

    public void setListeConteneursSortis(PageDataDto<ConteneurAffectationDto> listeConteneursSortis) {
        this.listeConteneursSortis = listeConteneursSortis;
    }
    public List<String> getCodesDeclarantsDisponibles() {
        return codesDeclarantsDisponibles;
    }

    public void setCodesDeclarantsDisponibles(List<String> codesDeclarantsDisponibles) {
        this.codesDeclarantsDisponibles = codesDeclarantsDisponibles;
    }
    public String getTitreTableauDeBord() {
        return titreTableauDeBord;
    }

    public void setTitreTableauDeBord(String titreTableauDeBord) {
        this.titreTableauDeBord = titreTableauDeBord;
    }

    public String getMessageContextuel() {
        return messageContextuel;
    }
    public void setMessageContextuel(String messageContextuel) {
        this.messageContextuel = messageContextuel;
    }
 // Getters et Setters
    public List<Map<String, Object>> getStatistiquesParDestination() {
        return statistiquesParDestination;
    }
    
    public void setStatistiquesParDestination(List<Map<String, Object>> statistiquesParDestination) {
        this.statistiquesParDestination = statistiquesParDestination;
    }
    
    public List<Map<String, Object>> getStatistiquesCompletesParDestination() {
        return statistiquesCompletesParDestination;
    }
    
    public void setStatistiquesCompletesParDestination(List<Map<String, Object>> statistiquesCompletesParDestination) {
        this.statistiquesCompletesParDestination = statistiquesCompletesParDestination;
    }
    
    public List<Map<String, Object>> getTop5Destinations() {
        return top5Destinations;
    }
    
    public void setTop5Destinations(List<Map<String, Object>> top5Destinations) {
        this.top5Destinations = top5Destinations;
    }
    
    public List<Map<String, Object>> getEvolutionParDestination() {
        return evolutionParDestination;
    }
    
    public void setEvolutionParDestination(List<Map<String, Object>> evolutionParDestination) {
        this.evolutionParDestination = evolutionParDestination;
    }
	    
}
