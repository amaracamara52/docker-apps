package schedule_parc.dto;

import schedule_parc.domain.Declaration;
import schedule_parc.domain.Utilisateur;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;

public class ConteneurAffectationDto {
	private String uuid;
	private String reference;
	private String nomcompletDriver;
	private String phoneDriver;
	private String permitDriver;
	private String destination;
	private String commune;
	private String immarticulation;
	private boolean status;
	private String numero; 
	private String utilisateurUuid;
	private String declarationUuid;
	private String referenceBolorer;
	private String referenceCompagnie;
	private String quittance;
	private String referenceDeclaration;
	private String compagnie;
	private String typeConteneur;
	private Date dateSortie;
	private List<DetailAffectationConteneurDto> detailAffectationConteneurDtos = new ArrayList<>();
	public String getUuid() {
		return uuid;
	}
	public void setUuid(String uuid) {
		this.uuid = uuid;
	}
	public String getReference() {
		return reference;
	}
	public void setTypeConteneur(String typeConteneur) {
		this.typeConteneur = typeConteneur;
	}
	public String getTypeConteneur() {
		return typeConteneur;
	}
	public void setReference(String reference) {
		this.reference = reference;
	}
	public String getNomcompletDriver() {
		return nomcompletDriver;
	}
	public Date getDateSortie() {
        return dateSortie;
    }
    
    public void setDateSortie(Date dateSortie) {
        this.dateSortie = dateSortie;
    }
	public void setNomcompletDriver(String nomcompletDriver) {
		this.nomcompletDriver = nomcompletDriver;
	}
	public String getPhoneDriver() {
		return phoneDriver;
	}
	public void setPhoneDriver(String phoneDriver) {
		this.phoneDriver = phoneDriver;
	}
	public String getPermitDriver() {
		return permitDriver;
	}
	public void setPermitDriver(String permitDriver) {
		this.permitDriver = permitDriver;
	}
	public String getDestination() {
		return destination;
	}
	public void setDestination(String destination) {
		this.destination = destination;
	}
	public String getCommune() {
		return commune;
	}
	public void setCommune(String commune) {
		this.commune = commune;
	}
	public String getImmarticulation() {
		return immarticulation;
	}
	public void setImmarticulation(String immarticulation) {
		this.immarticulation = immarticulation;
	}
	public boolean isStatus() {
		return status;
	}
	public void setStatus(boolean status) {
		this.status = status;
	}
	public String getNumero() {
		return numero;
	}
	public void setNumero(String numero) {
		this.numero = numero;
	}
	public String getUtilisateurUuid() {
		return utilisateurUuid;
	}
	public void setUtilisateurUuid(String utilisateurUuid) {
		this.utilisateurUuid = utilisateurUuid;
	}
	public String getDeclarationUuid() {
		return declarationUuid;
	}
	public void setDeclarationUuid(String declarationUuid) {
		this.declarationUuid = declarationUuid;
	}

	public List<DetailAffectationConteneurDto> getDetailAffectationConteneurDtos() {
		return detailAffectationConteneurDtos;
	}

	public void setDetailAffectationConteneurDtos(List<DetailAffectationConteneurDto> detailAffectationConteneurDtos) {
		this.detailAffectationConteneurDtos = detailAffectationConteneurDtos;
	}

	public String getReferenceBolorer() {
		return referenceBolorer;
	}

	public void setReferenceBolorer(String referenceBolorer) {
		this.referenceBolorer = referenceBolorer;
	}

	public String getReferenceCompagnie() {
		return referenceCompagnie;
	}

	public void setReferenceCompagnie(String referenceCompagnie) {
		this.referenceCompagnie = referenceCompagnie;
	}

	public String getQuittance() {
		return quittance;
	}

	public void setQuittance(String quittance) {
		this.quittance = quittance;
	}

	public String getReferenceDeclaration() {
		return referenceDeclaration;
	}

	public void setReferenceDeclaration(String referenceDeclaration) {
		this.referenceDeclaration = referenceDeclaration;
	}

	public String getCompagnie() {
		return compagnie;
	}

	public void setCompagnie(String compagnie) {
		this.compagnie = compagnie;
	}
}
