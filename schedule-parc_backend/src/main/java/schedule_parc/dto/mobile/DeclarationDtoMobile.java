package schedule_parc.dto.mobile;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DeclarationDtoMobile {

    private UserMobileDto user;
    private String refDeclaration;
    private String refBonSortie;
    private String quittance;
    private double montant;
    private Date dateQuittance;
    private String office;
    private String numeroBl;
    private int annee;
    private List<BonSortieDtoMobile> bonSortieDtoMobiles = new ArrayList<>();

    public UserMobileDto getUser() {
        return user;
    }

    public void setUser(UserMobileDto user) {
        this.user = user;
    }

    public String getRefDeclaration() {
        return refDeclaration;
    }

    public void setRefDeclaration(String refDeclaration) {
        this.refDeclaration = refDeclaration;
    }

    public String getRefBonSortie() {
        return refBonSortie;
    }

    public void setRefBonSortie(String refBonSortie) {
        this.refBonSortie = refBonSortie;
    }

    public String getQuittance() {
        return quittance;
    }

    public void setQuittance(String quittance) {
        this.quittance = quittance;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public Date getDateQuittance() {
        return dateQuittance;
    }

    public void setDateQuittance(Date dateQuittance) {
        this.dateQuittance = dateQuittance;
    }

    public String getOffice() {
        return office;
    }

    public void setOffice(String office) {
        this.office = office;
    }

    public String getNumeroBl() {
        return numeroBl;
    }

    public void setNumeroBl(String numeroBl) {
        this.numeroBl = numeroBl;
    }

    public int getAnnee() {
        return annee;
    }

    public void setAnnee(int annee) {
        this.annee = annee;
    }

    public List<BonSortieDtoMobile> getBonSortieDtoMobiles() {
        return bonSortieDtoMobiles;
    }

    public void setBonSortieDtoMobiles(List<BonSortieDtoMobile> bonSortieDtoMobiles) {
        this.bonSortieDtoMobiles = bonSortieDtoMobiles;
    }
}
