package schedule_parc.dto.sydonia;

import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;

public class BonDeSortieDto {

    private String codeOffice;
    private String office;
    private String numeroBonSortie;
    private String refLiquidation;
    private String numeroEnregistrement;
    private String numeroQuittance;
    private String credit;
    private String codeDeclarant;
    private String codeEntreprise;
    @Temporal(TemporalType.DATE)
    @DateTimeFormat(pattern = "yyy-MM-dd")
    private String dateSortie;

    public String getCodeOffice() {
        return codeOffice;
    }

    public void setCodeOffice(String codeOffice) {
        this.codeOffice = codeOffice;
    }

    public String getOffice() {
        return office;
    }

    public void setOffice(String office) {
        this.office = office;
    }

    public String getNumeroBonSortie() {
        return numeroBonSortie;
    }

    public void setNumeroBonSortie(String numeroBonSortie) {
        this.numeroBonSortie = numeroBonSortie;
    }

    public String getRefLiquidation() {
        return refLiquidation;
    }

    public void setRefLiquidation(String refLiquidation) {
        this.refLiquidation = refLiquidation;
    }

    public String getNumeroEnregistrement() {
        return numeroEnregistrement;
    }

    public void setNumeroEnregistrement(String numeroEnregistrement) {
        this.numeroEnregistrement = numeroEnregistrement;
    }

    public String getNumeroQuittance() {
        return numeroQuittance;
    }

    public void setNumeroQuittance(String numeroQuittance) {
        this.numeroQuittance = numeroQuittance;
    }

    public String getCredit() {
        return credit;
    }

    public void setCredit(String credit) {
        this.credit = credit;
    }

    public String getCodeDeclarant() {
        return codeDeclarant;
    }

    public void setCodeDeclarant(String codeDeclarant) {
        this.codeDeclarant = codeDeclarant;
    }

    public String getCodeEntreprise() {
        return codeEntreprise;
    }

    public void setCodeEntreprise(String codeEntreprise) {
        this.codeEntreprise = codeEntreprise;
    }

    public String getDateSortie() {
        return dateSortie;
    }

    public void setDateSortie(String dateSortie) {
        this.dateSortie = dateSortie;
    }
}
