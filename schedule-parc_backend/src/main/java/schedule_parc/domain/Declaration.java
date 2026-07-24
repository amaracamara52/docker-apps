package schedule_parc.domain;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;


import javax.persistence.*;

@Entity
public class Declaration extends  AbstractDomainClass{
	private String refDeclarant;
	private Date annee;
	private String quitance;
	private int numbl;
	private String numLiquidation;
	@ManyToOne
	private Declarant declarant;
	@OneToOne(mappedBy = "declaration",fetch = FetchType.LAZY,cascade = CascadeType.ALL,orphanRemoval = true)
	private BonSortieSydonia bonSortieSydonia;

	@OneToOne(mappedBy = "declation",fetch = FetchType.LAZY,cascade = CascadeType.ALL,orphanRemoval = true)
	private BonCompagnie bonCompagnie;
	@OneToOne(mappedBy = "declation",fetch = FetchType.LAZY,cascade = CascadeType.ALL,orphanRemoval = true)
	private BonSortieBolorer bonSortieBolorer;

	private String codeOffice;
	private String office;
	private double montant;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern = "yyy-MM-dd")
	private Date dateLiquidation;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern = "yyy-MM-dd")
	private Date dateQuittance;
	
	@OneToMany(mappedBy = "declaration",fetch = FetchType.LAZY,cascade = CascadeType.ALL,orphanRemoval = true)
    private List<ConteneurAffectation> conteneurAffectations = new ArrayList<>();


	public Declarant getDeclarant() {
		return declarant;
	}
	public void setDeclarant(Declarant declarant) {
		this.declarant = declarant;
	}
	public int getNumbl() {
		return numbl;
	}
	public void setNumbl(int numbl) {
		this.numbl = numbl;
	}
	public String getRefDeclarant() {
		return refDeclarant;
	}
	public void setRefDeclarant(String refDeclarant) {
		this.refDeclarant = refDeclarant;
	}
	public Date getAnnee() {
		return annee;
	}
	public void setAnnee(Date annee) {
		this.annee = annee;
	}
	public String getQuitance() {
		return quitance;
	}
	public void setQuitance(String quitance) {
		this.quitance = quitance;
	}
	
	public String getNumLiquidation() {
		return numLiquidation;
	}
	public void setNumLiquidation(String numLiquidation) {
		this.numLiquidation = numLiquidation;
	}


	public BonSortieSydonia getBonSortieSydonia() {
		return bonSortieSydonia;
	}

	public void setBonSortieSydonia(BonSortieSydonia bonSortieSydonia) {
		this.bonSortieSydonia = bonSortieSydonia;
	}

	public String getCodeOffice() {
		return codeOffice;
	}

	public void setCodeOffice(String codeOffice) {
		this.codeOffice = codeOffice;
	}

	public String getOffice() {
		return office;
	}

	public void setOffice(String office) {
		this.office = office;
	}

	public double getMontant() {
		return montant;
	}

	public void setMontant(double montant) {
		this.montant = montant;
	}

	public BonCompagnie getBonCompagnie() {
		return bonCompagnie;
	}

	public void setBonCompagnie(BonCompagnie bonCompagnie) {
		this.bonCompagnie = bonCompagnie;
	}

	public BonSortieBolorer getBonSortieBolorer() {
		return bonSortieBolorer;
	}

	public void setBonSortieBolorer(BonSortieBolorer bonSortieBolorer) {
		this.bonSortieBolorer = bonSortieBolorer;
	}

	public Date getDateLiquidation() {
		return dateLiquidation;
	}

	public void setDateLiquidation(Date dateLiquidation) {
		this.dateLiquidation = dateLiquidation;
	}

	public Date getDateQuittance() {
		return dateQuittance;
	}

	public void setDateQuittance(Date dateQuittance) {
		this.dateQuittance = dateQuittance;
	}

	public List<ConteneurAffectation> getConteneurAffectations() {
		return conteneurAffectations;
	}

	public void setConteneurAffectations(List<ConteneurAffectation> conteneurAffectations) {
		this.conteneurAffectations = conteneurAffectations;
	}
}
