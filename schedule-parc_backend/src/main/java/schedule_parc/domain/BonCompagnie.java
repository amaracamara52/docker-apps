package schedule_parc.domain;

import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

import javax.persistence.*;

@Entity
public class BonCompagnie extends AbstractDomainClass{
	private String refCompagnie;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern = "yyy-MM-dd")
	private Date dateEmission;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern = "yyy-MM-dd")
	private Date dateValidite;
	private String typeLivraison;
	private String compagnie;
	private String connaissement;
	
	@OneToOne(cascade = CascadeType.ALL)
	private Declaration declation;
	@OneToOne(cascade = CascadeType.ALL)
	 private StoredFile file;
	
	public Date getDateEmission() {
		return dateEmission;
	}
	public void setDateEmission(Date dateEmission) {
		this.dateEmission = dateEmission;
	}
	public String getConnaissement() {
		return connaissement;
	}
	public void setConnaissement(String connaissement) {
		this.connaissement = connaissement;
	}
	public StoredFile getFile() {
		return file;
	}
	public void setFile(StoredFile file) {
		this.file = file;
	}
	public String getRefCompagnie() {
		return refCompagnie;
	}
	public void setRefCompagnie(String refCompagnie) {
		this.refCompagnie = refCompagnie;
	}
	
	public Date getDateValidite() {
		return dateValidite;
	}
	public void setDateValidite(Date dateValidite) {
		this.dateValidite = dateValidite;
	}
	public String getTypeLivraison() {
		return typeLivraison;
	}
	public void setTypeLivraison(String typeLivraison) {
		this.typeLivraison = typeLivraison;
	}
	public String getCompagnie() {
		return compagnie;
	}
	public void setCompagnie(String compagnie) {
		this.compagnie = compagnie;
	}
	public Declaration getDeclation() {
		return declation;
	}
	public void setDeclation(Declaration declation) {
		this.declation = declation;
	}
	
	
	

}
