package schedule_parc.dto;

public class DeclarationDataDto {
    private String uuid;
    private String refDeclarant;
    private String quitance;
    private String dateQuitance;
    private String codeDeclarant;
    private Double montant;
    private String numeroBonSortie;
    
    public DeclarationDataDto() {}
    
    public DeclarationDataDto(String uuid, String refDeclarant, String quitance, String dateQuitance, 
                             String codeDeclarant, Double montant, String numeroBonSortie) {
        this.uuid = uuid;
        this.refDeclarant = refDeclarant;
        this.quitance = quitance;
        this.dateQuitance = dateQuitance;
        this.codeDeclarant = codeDeclarant;
        this.montant = montant;
        this.numeroBonSortie = numeroBonSortie;
    }
    
    // Getters et setters
    public String getUuid() { return uuid; }
    public void setUuid(String uuid) { this.uuid = uuid; }
    
    public String getRefDeclarant() { return refDeclarant; }
    public void setRefDeclarant(String refDeclarant) { this.refDeclarant = refDeclarant; }
    
    public String getQuitance() { return quitance; }
    public void setQuitance(String quitance) { this.quitance = quitance; }
    
    public String getDateQuitance() { return dateQuitance; }
    public void setDateQuitance(String dateQuitance) { this.dateQuitance = dateQuitance; }
    
    public String getCodeDeclarant() { return codeDeclarant; }
    public void setCodeDeclarant(String codeDeclarant) { this.codeDeclarant = codeDeclarant; }
    
    public Double getMontant() { return montant; }
    public void setMontant(Double montant) { this.montant = montant; }
    
    public String getNumeroBonSortie() { return numeroBonSortie; }
    public void setNumeroBonSortie(String numeroBonSortie) { this.numeroBonSortie = numeroBonSortie; }
}
