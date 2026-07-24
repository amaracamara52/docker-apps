package schedule_parc.dto;

import java.util.ArrayList;
import java.util.List;

public class DeclarantDto {

    private String uuid;
    private String codeDeclarant;
    private String entrepriseDeclarant;
    private String libelleDeclarant;
    private String phoneDeclarant;
    private String adresseDeclarant;

    private List<DriverDto> driverDtos = new ArrayList<>();

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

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

    public List<DriverDto> getDriverDtos() {
        return driverDtos;
    }

    public void setDriverDtos(List<DriverDto> driverDtos) {
        this.driverDtos = driverDtos;
    }
}
