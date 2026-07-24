package schedule_parc.dto;

import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


public class BonSortieSydoniaDto {
	private String uuid;
	private String refbonsortie;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern = "yyy-MM-dd")
	private Date dateEmission;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern = "yyy-MM-dd")
	private Date dateSortie;
	private String refdeclaration;
	private String declarationUuid;
	private List<DetailBonSortieSidonyaDto> detailBonSortieSidonyaDtos = new ArrayList<>();
	public String getDeclarationUuid() {
		return declarationUuid;
	}
	public void setDeclarationUuid(String declarationUuid) {
		this.declarationUuid = declarationUuid;
	}
	public String getUuid() {
		return uuid;
	}
	public void setUuid(String uuid) {
		this.uuid = uuid;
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
	public String getRefdeclaration() {
		return refdeclaration;
	}
	public void setRefdeclaration(String refdeclaration) {
		this.refdeclaration = refdeclaration;
	}

	public List<DetailBonSortieSidonyaDto> getDetailBonSortieSidonyaDtos() {
		return detailBonSortieSidonyaDtos;
	}

	public void setDetailBonSortieSidonyaDtos(List<DetailBonSortieSidonyaDto> detailBonSortieSidonyaDtos) {
		this.detailBonSortieSidonyaDtos = detailBonSortieSidonyaDtos;
	}
}
