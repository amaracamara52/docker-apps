package schedule_parc.dto;

import java.util.Date;
import java.util.List;

public class StatistiquesMensuellesDto {
    private int annee;
    private int mois;
    private Long nombreConteneurs;
    
    public StatistiquesMensuellesDto() {
    }
    
    public StatistiquesMensuellesDto(int annee, int mois, Long nombreConteneurs) {
        this.annee = annee;
        this.mois = mois;
        this.nombreConteneurs = nombreConteneurs;
    }

    public int getAnnee() {
        return annee;
    }
     public void setAnnee(int annee) {
        this.annee = annee;
    }

    public int getMois() {
        return mois;
    }

    public void setMois(int mois) {
        this.mois = mois;
    }

    public Long getNombreConteneurs() {
        return nombreConteneurs;
    }

    public void setNombreConteneurs(Long nombreConteneurs) {
        this.nombreConteneurs = nombreConteneurs;
    }
    }




