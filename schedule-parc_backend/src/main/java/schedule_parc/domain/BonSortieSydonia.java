package schedule_parc.domain;

import org.springframework.format.annotation.DateTimeFormat;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.*;

@Entity
public class BonSortieSydonia extends  AbstractDomainClass{
	private String refbonsortie;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern = "yyy-MM-dd")
	private Date dateEmission;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern = "yyy-MM-dd")
	private Date dateSortie;
	@OneToOne(cascade = CascadeType.ALL)
    private Declaration declaration;
	@OneToMany(mappedBy = "bonsortieSydonia",fetch = FetchType.LAZY,cascade = CascadeType.ALL,orphanRemoval = true)
	private List<DetailSBonSortiSydonia> detailSBonSortiSydonias = new ArrayList<>();
	
	public Declaration getDeclaration() {
		return declaration;
	}
	public void setDeclaration(Declaration declaration) {
		this.declaration = declaration;
	}
	public Date getDateSortie() {
		return dateSortie;
	}
	public void setDateSortie(Date dateSortie) {
		this.dateSortie = dateSortie;
	}
	public String getRefbonsortie() {
		return refbonsortie;
	}
	public void setRefbonsortie(String refbonsortie) {
		this.refbonsortie = refbonsortie;
	}
	public Date getDateEmission() {
		return dateEmission;
	}
	public void setDateEmission(Date dateEmission) {
		this.dateEmission = dateEmission;
	}

	public List<DetailSBonSortiSydonia> getDetailSBonSortiSydonias() {
		return detailSBonSortiSydonias;
	}

	public void setDetailSBonSortiSydonias(List<DetailSBonSortiSydonia> detailSBonSortiSydonias) {
		this.detailSBonSortiSydonias = detailSBonSortiSydonias;
	}
}
