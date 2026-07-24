package schedule_parc.domain;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Driver extends AbstractDomainClass {

	@Column(unique = true, nullable = false)
    private String numberPermis;
	@Column(unique = true, nullable = false)
	private String entreprise;
	@Column(nullable = false)
	private String driver;
	@ManyToOne
    private Declarant declarant;
    @OneToOne
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;
    @OneToMany(mappedBy = "driver", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<DriverLangue> driverLangues = new ArrayList<>();
	public Utilisateur getUtilisateur() {
		return utilisateur;
	}
	public void setUtilisateur(Utilisateur utilisateur) {
		this.utilisateur = utilisateur;
	}

	public List<DriverLangue> getDriverLangues() {
		return driverLangues;
	}

	public void setDriverLangues(List<DriverLangue> driverLangues) {
		this.driverLangues = driverLangues;
	}

	public String getNumberPermis() {
		return numberPermis;
	}

	public void setNumberPermis(String numberPermis) {
		this.numberPermis = numberPermis;
	}

	public Declarant getDeclarant() {
		return declarant;
	}

	public void setDeclarant(Declarant declarant) {
		this.declarant = declarant;
	}
	public String getEntreprise() {
		return entreprise;
	}
	public void setEntreprise(String entreprise) {
		this.entreprise = entreprise;
	}
	public String getDriver() {
		return driver;
	}
	public void setDriver(String driver) {
		this.driver = driver;
	}
	
}
