package schedule_parc.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Date;

public class EvolutionJournaliereDto {
    private Date date;
    private String dateFormatee; // YYYY-MM-DD
    private String nomJour; // Lundi, Mardi, etc.
    private Integer conteneursSortis;
    private Integer colisTotal;
    private Integer declarationsTraitees;
    
    // Constructeurs
    public EvolutionJournaliereDto() {}
    
    public EvolutionJournaliereDto(Date date, Integer conteneursSortis, Integer colisTotal) {
        this.date = date;
        this.conteneursSortis = conteneursSortis;
        this.colisTotal = colisTotal;
    }
    
    // Getters et Setters complets
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
    
    public String getDateFormatee() { return dateFormatee; }
    public void setDateFormatee(String dateFormatee) { this.dateFormatee = dateFormatee; }
    
    public String getNomJour() { return nomJour; }
    public void setNomJour(String nomJour) { this.nomJour = nomJour; }
    
    public Integer getConteneursSortis() { return conteneursSortis != null ? conteneursSortis : 0; }
    public void setConteneursSortis(Integer conteneursSortis) { this.conteneursSortis = conteneursSortis; }
    
    public Integer getColisTotal() { return colisTotal != null ? colisTotal : 0; }
    public void setColisTotal(Integer colisTotal) { this.colisTotal = colisTotal; }
    
    public Integer getDeclarationsTraitees() { return declarationsTraitees != null ? declarationsTraitees : 0; }
    public void setDeclarationsTraitees(Integer declarationsTraitees) { this.declarationsTraitees = declarationsTraitees; }
    
    @Override
    public String toString() {
        return String.format("EvolutionJournaliereDto{date=%s, conteneurs=%d, colis=%d}", 
                           dateFormatee, conteneursSortis, colisTotal);
    }
}