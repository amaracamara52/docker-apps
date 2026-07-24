package schedule_parc.dto;



import java.util.ArrayList;
import java.util.List;
import schedule_parc.enume.EnumRole;

public class UtilisateurDto {
	 private String uuid;
	   private String nom;
	   private String prenom; 
	   private String email;
	   private String telephone;
	   private String username;
	   private String password;
	   private String codeDeclarant;
	   private String codeEntreprise;
	   private List<EnumRole> roles=new ArrayList<EnumRole>();
	   private boolean nonExpired;
	   private boolean nonLocked;
	   private boolean enabled;
	   private String photoUrl;
	   private DriverDto driverDto;
	   private DeclarantDto declarantDto;


	   
	public String getUuid() {
		return uuid;
	}
	public void setUuid(String uuid) {
		this.uuid = uuid;
	}
	public String getNom() {
		return nom;
	}
	public void setNom(String nom) {
		this.nom = nom;
	}
	public String getPrenom() {
		return prenom;
	}
	public void setPrenom(String prenom) {
		this.prenom = prenom;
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
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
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
	
	public List<EnumRole> getRoles() {
		return roles;
	}
	public void setRoles(List<EnumRole> roles) {
		this.roles = roles;
	}
	public boolean isNonExpired() {
		return nonExpired;
	}
	public void setNonExpired(boolean nonExpired) {
		this.nonExpired = nonExpired;
	}
	public boolean isNonLocked() {
		return nonLocked;
	}
	public void setNonLocked(boolean nonLocked) {
		this.nonLocked = nonLocked;
	}
	public boolean isEnabled() {
		return enabled;
	}
	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public DriverDto getDriverDto() {
		return driverDto;
	}

	public void setDriverDto(DriverDto driverDto) {
		this.driverDto = driverDto;
	}

	public DeclarantDto getDeclarantDto() {
		return declarantDto;
	}

	public void setDeclarantDto(DeclarantDto declarantDto) {
		this.declarantDto = declarantDto;
	}

	public String getPhotoUrl() {
		return photoUrl;
	}

	public void setPhotoUrl(String photoUrl) {
		this.photoUrl = photoUrl;
	}
}
