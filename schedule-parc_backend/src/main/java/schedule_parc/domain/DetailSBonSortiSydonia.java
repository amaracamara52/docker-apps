package schedule_parc.domain;

import javax.persistence.*;

import schedule_parc.enume.EnumStatut;

@Entity
public class DetailSBonSortiSydonia extends AbstractDomainClass {
	private String numConteneur;
	private String typeConteneur;
    private String refBonsortie;
	private String titreTransport;
    @Enumerated(EnumType.STRING)
    private EnumStatut status;
    @OneToOne
    private BonSortieSydonia bonsortieSydonia;
	@OneToOne(mappedBy = "detailSBonSortiSydonia",fetch = FetchType.LAZY)
	private DetailAffectationConteneur detailAffectationConteneur;
   
	public BonSortieSydonia getBonsortieSydonia() {
		return bonsortieSydonia;
	}
	public void setBonsortieSydonia(BonSortieSydonia bonsortieSydonia) {
		this.bonsortieSydonia = bonsortieSydonia;
	}
	public String getNumConteneur() {
		return numConteneur;
	}
	public void setNumConteneur(String numConteneur) {
		this.numConteneur = numConteneur;
	}
	public String getTypeConteneur() {
		return typeConteneur;
	}
	public void setTypeConteneur(String typeConteneur) {
		this.typeConteneur = typeConteneur;
	}
	public String getRefBonsortie() {
		return refBonsortie;
	}
	public void setRefBonsortie(String refBonsortie) {
		this.refBonsortie = refBonsortie;
	}

	public String getTitreTransport() {
		return titreTransport;
	}

	public void setTitreTransport(String titreTransport) {
		this.titreTransport = titreTransport;
	}

	public DetailAffectationConteneur getDetailAffectationConteneur() {
		return detailAffectationConteneur;
	}

	public void setDetailAffectationConteneur(DetailAffectationConteneur detailAffectationConteneur) {
		this.detailAffectationConteneur = detailAffectationConteneur;
	}

	public EnumStatut getStatus() {
		return status;
	}

	public void setStatus(EnumStatut status) {
		this.status = status;
	}
}
