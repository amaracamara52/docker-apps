package schedule_parc.dto;
import java.util.ArrayList;
import java.util.List;
import schedule_parc.enume.EnumRole;
public class UserInfoDto1 {
    private String nom;
    private String prenom;
    private String username;
    private String email;
    private List<EnumRole> roles=new ArrayList<EnumRole>();;
 // Constructeurs
    public UserInfoDto1() {}
    
    public UserInfoDto1(String nom, String prenom, String username, String email,  List<EnumRole> roles) {
        this.nom = nom;
        this.prenom = prenom;
        this.username = username;
        this.email = email;
        this.roles = roles;
    }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public List<EnumRole> getRoles() {
		return roles;
	}
	public void setRoles(List<EnumRole> roles) {
		this.roles = roles;
	}
}