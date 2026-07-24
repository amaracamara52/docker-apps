package schedule_parc.dto;


import schedule_parc.enume.EnumRole;

import java.util.ArrayList;
import java.util.List;

public class DriverDto {
   private String uuid;
   private String numberPermis;
   private String entreprise;
   private String driver;
   private String email;
   private String telephone;
   private String username;
   private List<DriverLangueDto> preferredLanguage;
   private List<EnumRole> enumRoles = new ArrayList<>();
   private String utilisateurUuid;
	public String getUuid() {
		return uuid;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getTelephone() {
		return telephone;
	}
	public void setTelephone(String telephone) {
		this.telephone = telephone;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public void setUuid(String uuid) {
		this.uuid = uuid;
	}
	public String getNumberPermis() {
		return numberPermis;
	}
	public void setNumberPermis(String numberPermis) {
		this.numberPermis = numberPermis;
	}
	public String getEntreprise() {
		return entreprise;
	}
	public void setEntreprise(String entreprise) {
		this.entreprise = entreprise;
	}
	public String getUtilisateurUuid() {
		return utilisateurUuid;
	}
	public void setUtilisateurUuid(String utilisateurUuid) {
		this.utilisateurUuid = utilisateurUuid;
	}

	public void setPreferredLanguage(List<DriverLangueDto> preferredLanguage) {
		this.preferredLanguage = preferredLanguage;
	}

	public List<DriverLangueDto> getPreferredLanguage() {
		return preferredLanguage;
	}

	public String getDriver() {
		return driver;
	}

	public void setDriver(String driver) {
		this.driver = driver;
	}

	public List<EnumRole> getEnumRoles() {
		return enumRoles;
	}

	public void setEnumRoles(List<EnumRole> enumRoles) {
		this.enumRoles = enumRoles;
	}
}
