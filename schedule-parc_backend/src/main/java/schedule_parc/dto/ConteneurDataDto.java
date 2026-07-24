package schedule_parc.dto;

public class ConteneurDataDto {
    private String numeroConteneur;
    private String destination;
    private String chauffeur;
	private boolean status;
    private String imatriculation;
    private String referenceRdv;
    
    // Constructeurs
    public ConteneurDataDto() {}
    public ConteneurDataDto(String numeroConteneur, String destination, String chauffeur, 
    		boolean status, String imatriculation, String referenceRdv) {
this.numeroConteneur = numeroConteneur;
this.destination = destination;
this.chauffeur = chauffeur;
this.status = status;
this.imatriculation = imatriculation;
this.referenceRdv = referenceRdv;
}
 // Getters et setters
    public String getNumeroConteneur() { return numeroConteneur; }
    public void setNumeroConteneur(String numeroConteneur) { this.numeroConteneur = numeroConteneur; }
    
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    
    public String getChauffeur() { return chauffeur; }
    public void setChauffeur(String chauffeur) { this.chauffeur = chauffeur; }
    
    public boolean isStatus() {
		return status;
	}
	public void setStatus(boolean status) {
		this.status = status;
	}
    
    public String getImatriculation() { return imatriculation; }
    public void setImatriculation(String imatriculation) { this.imatriculation = imatriculation; }
    
    public String getReferenceRdv() { return referenceRdv; }
    public void setReferenceRdv(String referenceRdv) { this.referenceRdv = referenceRdv; }
}
