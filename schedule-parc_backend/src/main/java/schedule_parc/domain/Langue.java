package schedule_parc.domain;

import javax.persistence.Entity;

@Entity
public class Langue extends  AbstractDomainClass{

    private String libelle;
    private String description;

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
