package schedule_parc.dto;


import java.time.LocalDateTime;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import javax.validation.constraints.Email;
import javax.validation.constraints.Pattern;
import lombok.Data;

@Data
public class DriverRegistrationDto {
	 @NotBlank(message = "Le nom d'utilisateur est obligatoire")
	    @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit contenir entre 3 et 50 caractères")
	    private String username;

	    @NotBlank(message = "Le mot de passe est obligatoire")
	    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
	    private String password;

	    @NotBlank(message = "L'email est obligatoire")
	    @Email(message = "Format d'email invalide")
	    private String email;
	    @NotBlank(message = "Le nom est obligatoire")
	    private String nom;

	    @NotBlank(message = "Le prénom est obligatoire")
	    private String prenom;

	    @NotBlank(message = "Le numéro de téléphone est obligatoire")
	    @Pattern(regexp = "^[0-9]{10}$", message = "Format de téléphone invalide")
	    private String telephone;

	    @NotBlank(message = "Le code déclarant est obligatoire")
	    private String codeDeclarant;

	    @NotBlank(message = "Le code entreprise est obligatoire")
	    private String codeEntreprise;
	    @NotBlank(message = "Le numéro de permis est obligatoire")
	    @Pattern(regexp = "^[A-Z0-9]{6,}$", message = "Format de numéro de permis invalide")
	    private String numeroPermis;

	    @NotBlank(message = "Le nom de l'entreprise est obligatoire")
	    private String entreprise;

	    @NotBlank(message = "La langue préférée est obligatoire")
	    private String preferredLanguage;

	    private LocalDateTime createdAt;
	    private LocalDateTime updatedAt;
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
		public String getEmail() {
			return email;
		}
		public void setEmail(String email) {
			this.email = email;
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
		public String getTelephone() {
			return telephone;
		}
		public void setTelephone(String telephone) {
			this.telephone = telephone;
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
		public String getNumeroPermis() {
			return numeroPermis;
		}
		public void setNumeroPermis(String numeroPermis) {
			this.numeroPermis = numeroPermis;
		}
		public String getEntreprise() {
			return entreprise;
		}
		public void setEntreprise(String entreprise) {
			this.entreprise = entreprise;
		}
		public String getPreferredLanguage() {
			return preferredLanguage;
		}
		public void setPreferredLanguage(String preferredLanguage) {
			this.preferredLanguage = preferredLanguage;
		}
		public LocalDateTime getCreatedAt() {
			return createdAt;
		}
		public void setCreatedAt(LocalDateTime createdAt) {
			this.createdAt = createdAt;
		}
		public LocalDateTime getUpdatedAt() {
			return updatedAt;
		}
		public void setUpdatedAt(LocalDateTime updatedAt) {
			this.updatedAt = updatedAt;
		}
	    


}
