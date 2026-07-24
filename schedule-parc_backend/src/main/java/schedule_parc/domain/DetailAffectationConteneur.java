package schedule_parc.domain;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;

@Entity
public class DetailAffectationConteneur extends AbstractDomainClass {
 private String numeroConteneur;
 private String typeConteneur;
 private boolean seleted;
 @ManyToOne
 private DetailSBonSortiSydonia detailSBonSortiSydonia;
 private Boolean status;
 @ManyToOne
 private ConteneurAffectation conteneuraffictation;


	public String getNumeroConteneur() {
		return numeroConteneur;
	}

	public void setNumeroConteneur(String numeroConteneur) {
		this.numeroConteneur = numeroConteneur;
	}



	public DetailSBonSortiSydonia getDetailSBonSortiSydonia() {
		return detailSBonSortiSydonia;
	}

	public void setDetailSBonSortiSydonia(DetailSBonSortiSydonia detailSBonSortiSydonia) {
		this.detailSBonSortiSydonia = detailSBonSortiSydonia;
	}

	public Boolean getStatus() {
		return status;
	}

	public void setStatus(Boolean status) {
		this.status = status;
	}

	public ConteneurAffectation getConteneuraffictation() {
		return conteneuraffictation;
	}

	public void setConteneuraffictation(ConteneurAffectation conteneuraffictation) {
		this.conteneuraffictation = conteneuraffictation;
	}

	public boolean isSeleted() {
		return seleted;
	}

	public void setSeleted(boolean seleted) {
		this.seleted = seleted;
	}


	public String getTypeConteneur() {
		return typeConteneur;
	}

	public void setTypeConteneur(String typeConteneur) {
		this.typeConteneur = typeConteneur;
	}
}
