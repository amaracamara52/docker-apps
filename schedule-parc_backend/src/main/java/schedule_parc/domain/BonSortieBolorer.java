package schedule_parc.domain;

import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

import javax.persistence.*;

@Entity
public class BonSortieBolorer extends AbstractDomainClass {
 
 private String refbonsortie;
@Temporal(TemporalType.DATE)
@DateTimeFormat(pattern = "yyy-MM-dd")
 private Date dateValidite;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern = "yyy-MM-dd")
private Date dateEmission;
 @OneToOne(cascade = CascadeType.ALL)
 private StoredFile file;
 @OneToOne(cascade = CascadeType.ALL)
 private Declaration declation;

public StoredFile getFile() {
	return file;
}
public void setFile(StoredFile file) {
	this.file = file;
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
public Date getDateEmission() {
	return dateEmission;
}
public void setDateEmission(Date dateEmission) {
	this.dateEmission = dateEmission;
}
public Declaration getDeclation() {
	return declation;
}
public void setDeclation(Declaration declation) {
	this.declation = declation;
}

 
}
