package schedule_parc.dto;

import java.util.List;
import java.util.ArrayList;

public class BonSimpleDto {
    private String numeroBon;
    private List<ConteneurSimpleDto> conteneurs;
    
    public BonSimpleDto() {
        this.conteneurs = new ArrayList<>();
    }
    
    public BonSimpleDto(String numeroBon) {
        this.numeroBon = numeroBon;
        this.conteneurs = new ArrayList<>();
    }
    
    // Getters et Setters
    public String getNumeroBon() {
        return numeroBon;
    }
    
    public void setNumeroBon(String numeroBon) {
        this.numeroBon = numeroBon;
    }
    
    public List<ConteneurSimpleDto> getConteneurs() {
        return conteneurs;
    }
    
    public void setConteneurs(List<ConteneurSimpleDto> conteneurs) {
        this.conteneurs = conteneurs;
    }
}
