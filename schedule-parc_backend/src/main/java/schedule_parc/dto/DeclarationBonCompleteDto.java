package schedule_parc.dto;

//import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;

public class DeclarationBonCompleteDto {

    private UserInfoDto1 user;
    private String uuid;
    private String refDeclarant;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date annee;
    private String numeroQuittance;
    //private String numbl;
    private String refLiquidation;
    private Double montant;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date dateLiquidation;
    private String numeroBonSortie;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date dateQuittance;
    private String codeDeclarant;
    private String nif;

    private List<BonSortieSydoniaInfoDto> bonsortieSydonia;

    // Constructeurs
    public DeclarationBonCompleteDto() {}

    public String getNumeroBonSortie() {
        return numeroBonSortie;
    }

    public void setNumeroBonSortie(String numeroBonSortie) {
        this.numeroBonSortie = numeroBonSortie;
    }
    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getRefDeclarant() {
        return refDeclarant;
    }

    public void setRefDeclarant(String refDeclarant) {
        this.refDeclarant = refDeclarant;
    }

    public Date getAnnee() {
        return annee;
    }
    public void setAnnee(Date annee) {
        this.annee = annee;
    }

    public String getNumeroQuittance() {
        return numeroQuittance;
    }

    public void setNumeroQuittance(String numeroQuittance) {
        this.numeroQuittance = numeroQuittance;
    }


    public String getRefLiquidation() {
        return refLiquidation;
    }
    public void setRefLiquidation(String refLiquidation) {
        this.refLiquidation = refLiquidation;
    }
    public Double getMontant() {
        return montant;
    }

    public void setMontant(Double montant) {
        this.montant = montant;
    }

    public Date getDateLiquidation() {
        return dateLiquidation;
    }

    public void setDateLiquidation(Date dateLiquidation) {
        this.dateLiquidation = dateLiquidation;
    }

    public Date getDateQuittance() {
        return dateQuittance;
    }

    public void setDateQuittance(Date dateQuittance) {
        this.dateQuittance = dateQuittance;
    }
    // Getters et Setters pour les relations
    public UserInfoDto1 getUser() {
        return user;
    }

    public void setUser(UserInfoDto1 user) {
        this.user = user;
    }

    public List<BonSortieSydoniaInfoDto> getBonsortieSydonia() {
        return bonsortieSydonia;
    }

    public void setBonsortieSydonia(List<BonSortieSydoniaInfoDto> bonsortieSydonia) {
        this.bonsortieSydonia = bonsortieSydonia;
    }

    public String getCodeDeclarant() {
        return codeDeclarant;
    }

    public void setCodeDeclarant(String codeDeclarant) {
        this.codeDeclarant = codeDeclarant;
    }

    public String getNif() {
        return nif;
    }

    public void setNif(String nif) {
        this.nif = nif;
    }
}