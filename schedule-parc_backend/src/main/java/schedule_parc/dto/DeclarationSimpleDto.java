package schedule_parc.dto;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;

public class DeclarationSimpleDto {
    private UserInfoDto user;
    private String refDeclaration;
    private Double montantDeclaration;
    private String quittance;
    private Date dateQuittance;
    
    // ✅ CHANGEMENT : Liste de bons au lieu d'un seul numéro
    private List<BonSimpleDto> bons;
    
    public DeclarationSimpleDto() {
        this.bons = new ArrayList<>();
    }
    
    // ===== GETTERS ET SETTERS =====
    public UserInfoDto getUser() {
        return user;
    }
    
    public void setUser(UserInfoDto user) {
        this.user = user;
    }
    
    public String getRefDeclaration() {
        return refDeclaration;
    }
    
    public void setRefDeclaration(String refDeclaration) {
        this.refDeclaration = refDeclaration;
    }
    
    public Double getMontantDeclaration() {
        return montantDeclaration;
    }
    
    public void setMontantDeclaration(Double montantDeclaration) {
        this.montantDeclaration = montantDeclaration;
    }
    
    public String getQuittance() {
        return quittance;
    }
    
    public void setQuittance(String quittance) {
        this.quittance = quittance;
    }
    
    public Date getDateQuittance() {
        return dateQuittance;
    }
    
    public void setDateQuittance(Date dateQuittance) {
        this.dateQuittance = dateQuittance;
    }
    
    public List<BonSimpleDto> getBons() {
        return bons;
    }
    
    public void setBons(List<BonSimpleDto> bons) {
        this.bons = bons;
    }
}
