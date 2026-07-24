package schedule_parc.dto;

import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

public class BonSortieBolorerDto {
	private String uuid;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern = "yyy-MM-dd")
	private Date dateValidite;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern = "yyy-MM-dd")
	private Date dateEmission;
	private String refbonsortie;
	private String refDeclarantion;
	private String declarationUuid;
	private String fileUuid;
	private String file;

	 
	
	public String getDeclarationUuid() {
		return declarationUuid;
	}
	public void setDeclarationUuid(String declarationUuid) {
		this.declarationUuid = declarationUuid;
	}
	public String getFileUuid() {
		return fileUuid;
	}
	public void setFileUuid(String fileUuid) {
		this.fileUuid = fileUuid;
	}
	public String getUuid() {
		return uuid;
	}
	public void setUuid(String uuid) {
		this.uuid = uuid;
	}
	

	public Date getDateEmission() {
		return dateEmission;
	}

	public void setDateEmission(Date dateEmission) {
		this.dateEmission = dateEmission;
	}

	public Date getDateValidite() {
		return dateValidite;
	}
	public void setDateValidite(Date dateValidite) {
		this.dateValidite = dateValidite;
	}

	public String getRefbonsortie() {
		return refbonsortie;
	}

	public void setRefbonsortie(String refbonsortie) {
		this.refbonsortie = refbonsortie;
	}

	public String getRefDeclarantion() {
		return refDeclarantion;
	}

	public void setRefDeclarantion(String refDeclarantion) {
		this.refDeclarantion = refDeclarantion;
	}

	public String getFile() {
		return file;
	}

	public void setFile(String file) {
		this.file = file;
	}
}
