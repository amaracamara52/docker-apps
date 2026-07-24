package schedule_parc.dto.sydonia;

public class DeclarantDto {

    private String codeDeclarant;
    private String libelle;
    private int status;
    private String phone;
    private String adresse;

    public String getCodeDeclarant() {
        return codeDeclarant;
    }

    public void setCodeDeclarant(String codeDeclarant) {
        this.codeDeclarant = codeDeclarant;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }
}
