package schedule_parc.dto;

import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

public class BonCompagnieDto {
	private String uuid;
	private String refCompagnie;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern = "yyy-MM-dd")
	private Date dateValidite;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern = "yyy-MM-dd")
	private Date dateEmission;
	private String typeLivraison;
	private String compagnie;
	private String connaissement;
	private String refDeclaration;
	private String declarationUuid;
	private String fileUuid;
	private String file;
//	private DeclarationDto declarationDto;
	
	
	
	


	public String getFileUuid() {
		return fileUuid;
	}

	public void setFileUuid(String fileUuid) {
		this.fileUuid = fileUuid;
	}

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

	public String getRefDeclaration() {
		return refDeclaration;
	}

	public void setRefDeclaration(String refDeclaration) {
		this.refDeclaration = refDeclaration;
	}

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

	public String getFile() {
		return file;
	}

	public void setFile(String file) {
		this.file = file;
	}
}
