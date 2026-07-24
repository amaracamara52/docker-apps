package schedule_parc.dto;

import java.util.ArrayList;
import java.util.List;

public class StatistiquesDestinationDetailDto {
    
    private String destination;
    private Long nombreConteneurs;
    private Double pourcentage;
    
    public StatistiquesDestinationDetailDto() {}
    
    public StatistiquesDestinationDetailDto(String destination, Long nombreConteneurs) {
        this.destination = destination;
        this.nombreConteneurs = nombreConteneurs;
    }
    
    public StatistiquesDestinationDetailDto(String destination, Long nombreConteneurs, Double pourcentage) {
        this.destination = destination;
        this.nombreConteneurs = nombreConteneurs;
        this.pourcentage = pourcentage;
    }
    
    // Getters et Setters
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    
    public Long getNombreConteneurs() { return nombreConteneurs; }
    public void setNombreConteneurs(Long nombreConteneurs) { this.nombreConteneurs = nombreConteneurs; }
    
    public Double getPourcentage() { return pourcentage; }
    public void setPourcentage(Double pourcentage) { this.pourcentage = pourcentage; }
}