package schedule_parc.domain;
import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Declarant extends AbstractDomainClass{

    @Column(unique = true)
    private String codeDeclarant;
    @Column(unique = true)
    private String entrepriseDeclarant;
    private String libelleDeclarant;
    private String phoneDeclarant;
    private String adresseDeclarant;
    @OneToMany(mappedBy = "declarant",fetch = FetchType.LAZY)
    private List<Driver> drivers = new ArrayList<>();
    @OneToOne(mappedBy = "declarant")
    private Utilisateur utilisateur;

    public String getCodeDeclarant() {
        return codeDeclarant;
    }

    public void setCodeDeclarant(String codeDeclarant) {
        this.codeDeclarant = codeDeclarant;
    }

    public String getEntrepriseDeclarant() {
        return entrepriseDeclarant;
    }

    public void setEntrepriseDeclarant(String entrepriseDeclarant) {
        this.entrepriseDeclarant = entrepriseDeclarant;
    }

    public String getLibelleDeclarant() {
        return libelleDeclarant;
    }

    public void setLibelleDeclarant(String libelleDeclarant) {
        this.libelleDeclarant = libelleDeclarant;
    }

    public String getPhoneDeclarant() {
        return phoneDeclarant;
    }

    public void setPhoneDeclarant(String phoneDeclarant) {
        this.phoneDeclarant = phoneDeclarant;
    }

    public String getAdresseDeclarant() {
        return adresseDeclarant;
    }

    public void setAdresseDeclarant(String adresseDeclarant) {
        this.adresseDeclarant = adresseDeclarant;
    }

    public List<Driver> getDrivers() {
        return drivers;
    }

    public void setDrivers(List<Driver> drivers) {
        this.drivers = drivers;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }
}
