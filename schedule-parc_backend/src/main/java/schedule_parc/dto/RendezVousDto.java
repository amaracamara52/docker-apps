package schedule_parc.dto;

import java.util.Date;

public class RendezVousDto {
    //private UserInfoDto user;
    private String numeroRdz;
    private String refDeclaration;
    private String chauffeur;
    private String immatriculation;
    private String destination;
    private Date dateSortie; // ✅ Ajout pour info supplémentaire
    
    public RendezVousDto() {}
    
    // Getters et Setters
   
    public String getNumeroRdz() {
        return numeroRdz;
    }
    
    public void setNumeroRdz(String numeroRdz) {
        this.numeroRdz = numeroRdz;
    }
    
    public String getRefDeclaration() {
        return refDeclaration;
    }
    
    public void setRefDeclaration(String refDeclaration) {
        this.refDeclaration = refDeclaration;
    }
    
    public String getChauffeur() {
        return chauffeur;
    }
    
    public void setChauffeur(String chauffeur) {
        this.chauffeur = chauffeur;
    }
    
    public String getImmatriculation() {
        return immatriculation;
    }
    
    public void setImmatriculation(String immatriculation) {
        this.immatriculation = immatriculation;
    }
    
    public String getDestination() {
        return destination;
    }
    
    public void setDestination(String destination) {
        this.destination = destination;
    }
    
    public Date getDateSortie() {
        return dateSortie;
    }
    
    public void setDateSortie(Date dateSortie) {
        this.dateSortie = dateSortie;
    }
}