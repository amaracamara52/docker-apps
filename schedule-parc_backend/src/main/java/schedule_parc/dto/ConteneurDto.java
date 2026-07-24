package schedule_parc.dto;


import schedule_parc.enume.EnumConteneurStatus;
import schedule_parc.enume.EnumTypeConteneur;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;

public class ConteneurDto {

    private String uuid;
    private String numeroConteneur;
    @Enumerated(EnumType.STRING)
    private EnumTypeConteneur typeConteneur;
    private String codeDeclarant;
    private String codeEntreprise;
    private String libelleDeclarant;
    private String phoneDeclarant;
    private String uuidDeclarant;
    private String  username;
    private String email;
    @Enumerated(EnumType.STRING)
    private EnumConteneurStatus conteneurStatus;
    private String utilisateurUuid;
    

    public String getUtilisateurUuid() {
		return utilisateurUuid;
	}

	public void setUtilisateurUuid(String utilisateurUuid) {
		this.utilisateurUuid = utilisateurUuid;
	}

	public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getNumeroConteneur() {
        return numeroConteneur;
    }

    public void setNumeroConteneur(String numeroConteneur) {
        this.numeroConteneur = numeroConteneur;
    }

    public EnumTypeConteneur getTypeConteneur() {
        return typeConteneur;
    }

    public void setTypeConteneur(EnumTypeConteneur typeConteneur) {
        this.typeConteneur = typeConteneur;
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

    public String getUuidDeclarant() {
        return uuidDeclarant;
    }

    public void setUuidDeclarant(String uuidDeclarant) {
        this.uuidDeclarant = uuidDeclarant;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public EnumConteneurStatus getConteneurStatus() {
        return conteneurStatus;
    }

    public void setConteneurStatus(EnumConteneurStatus conteneurStatus) {
        this.conteneurStatus = conteneurStatus;
    }
}
