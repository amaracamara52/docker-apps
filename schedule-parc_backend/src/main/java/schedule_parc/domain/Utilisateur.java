package schedule_parc.domain;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.*;

import schedule_parc.enume.EnumRole;


@Entity
public class Utilisateur extends AbstractDomainClass{
	
	
	private String nom;
	private String prenom;
	@Column(unique=true)
	private String email;
	@Column(unique=true)
	private String telephone;
	@Column(unique=true)
	private String username;
	private boolean online;
    @Column(name = "HASHED_PASSWORD", nullable = true)
    private String password;
	//@Column(unique=true)
	private String codeDeclarant;
	//@Column(unique=true)
	private String codeEntreprise;
	@ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "UTILISATEUR_ROLES", joinColumns = @JoinColumn(name = "USER_ID"))
    @Enumerated(EnumType.STRING)
    @Column(name = "ROLE")
    private List<EnumRole> roles = new ArrayList<EnumRole>();
	 boolean nonExpired = true;
	 boolean nonLocked = true;
	 boolean Enabled = false;
	 @Column(unique = true)
	 private String keycloakId;
	 @ManyToOne
	 private Declarant declarant;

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
	public boolean isOnline() {
		return online;
	}
	public void setOnline(boolean online) {
		this.online = online;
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
		return Enabled;
	}
	public void setEnabled(boolean enabled) {
		Enabled = enabled;
	}

	public Declarant getDeclarant() {
		return declarant;
	}

	public void setDeclarant(Declarant declarant) {
		this.declarant = declarant;
	}

	public String getKeycloakId() {
		return keycloakId;
	}

	public void setKeycloakId(String keycloakId) {
		this.keycloakId = keycloakId;
	}
}
