package schedule_parc.domain;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
public class ConteneurAffectation  extends AbstractDomainClass{
private String reference;
private String nomcompletDriver;
private String phoneDriver;
private String permitDriver;
@Column(name = "destination")
private String destination;
private String commune;
private String immarticulation;
private boolean status;
private String numero;
@OneToOne(cascade = CascadeType.ALL)
private Utilisateur utilisateur;
@ManyToOne
private Declaration declaration;
private Date dateSortie;


@OneToMany(mappedBy = "conteneuraffictation",fetch = FetchType.LAZY,cascade = CascadeType.ALL,orphanRemoval = true)
private List<DetailAffectationConteneur> detailAffectationConteneurs = new ArrayList<>();

public String getNumero() {
	return numero;
}
public void setNumero(String numero) {
	this.numero = numero;
}
public String getReference() {
	return reference;
}
public void setReference(String reference) {
	this.reference = reference;
}
public String getNomcompletDriver() {
	return nomcompletDriver;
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
public Declaration getDeclaration() {
	return declaration;
}
public void setDeclaration(Declaration declaration) {
	this.declaration = declaration;
}
public Utilisateur getUtilisateur() {
	return utilisateur;
}
public void setUtilisateur(Utilisateur utilisateur) {
	this.utilisateur = utilisateur;
}

	public List<DetailAffectationConteneur> getDetailAffectationConteneurs() {
		return detailAffectationConteneurs;
	}

	public void setDetailAffectationConteneurs(List<DetailAffectationConteneur> detailAffectationConteneurs) {
		this.detailAffectationConteneurs = detailAffectationConteneurs;
	}


	public Date getDateSortie() {
		return dateSortie;
	}

	public void setDateSortie(Date dateSortie) {
		this.dateSortie = dateSortie;
	}


}
