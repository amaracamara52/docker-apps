package schedule_parc.dto;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class StatistiquesDestinationDto {
    
    private String roleUtilisateur;
    private Date dateDebut;
    private Date dateFin;
    private String codeDeclarantFiltre;
    private boolean isFiltered;
    private String titre;
    private String messageContextuel;
    
    // VOS DONNÉES EXISTANTES (même structure que dans TableauDeBordUniverselDto)
    private List<Map<String, Object>> statistiquesParDestination;
    private List<Map<String, Object>> statistiquesCompletesParDestination;
    private List<Map<String, Object>> evolutionParDestination;
    
    // Constructeur
    public StatistiquesDestinationDto() {
        this.statistiquesParDestination = new ArrayList<>();
        this.statistiquesCompletesParDestination = new ArrayList<>();
        this.evolutionParDestination = new ArrayList<>();
    }
    
    // Getters et Setters - Contexte
    public String getRoleUtilisateur() { return roleUtilisateur; }
    public void setRoleUtilisateur(String roleUtilisateur) { this.roleUtilisateur = roleUtilisateur; }
    
    public Date getDateDebut() { return dateDebut; }
    public void setDateDebut(Date dateDebut) { this.dateDebut = dateDebut; }
    
    public Date getDateFin() { return dateFin; }
    public void setDateFin(Date dateFin) { this.dateFin = dateFin; }
    
    public String getCodeDeclarantFiltre() { return codeDeclarantFiltre; }
    public void setCodeDeclarantFiltre(String codeDeclarantFiltre) { this.codeDeclarantFiltre = codeDeclarantFiltre; }
    
    public boolean isFiltered() { return isFiltered; }
    public void setFiltered(boolean filtered) { isFiltered = filtered; }
    
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    
    public String getMessageContextuel() { return messageContextuel; }
    public void setMessageContextuel(String messageContextuel) { this.messageContextuel = messageContextuel; }
    
    // Getters et Setters - Données destinations (MÊME STRUCTURE QUE VOTRE CODE)
    public List<Map<String, Object>> getStatistiquesParDestination() { return statistiquesParDestination; }
    public void setStatistiquesParDestination(List<Map<String, Object>> statistiquesParDestination) { 
        this.statistiquesParDestination = statistiquesParDestination; 
    }
    
    public List<Map<String, Object>> getStatistiquesCompletesParDestination() { return statistiquesCompletesParDestination; }
    public void setStatistiquesCompletesParDestination(List<Map<String, Object>> statistiquesCompletesParDestination) { 
        this.statistiquesCompletesParDestination = statistiquesCompletesParDestination; 
    }
    
    public List<Map<String, Object>> getEvolutionParDestination() { return evolutionParDestination; }
    public void setEvolutionParDestination(List<Map<String, Object>> evolutionParDestination) { 
        this.evolutionParDestination = evolutionParDestination; 
    }
}