package schedule_parc.dto.mobile;

import schedule_parc.dto.ConteneurDto;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class BonSortieDtoMobile {

    private String numeroBon;
    private Date dateSortie;
    private List<ConteneurDtoMobile> conteneurDtos = new ArrayList<>();

    public String getNumeroBon() {
        return numeroBon;
    }

    public void setNumeroBon(String numeroBon) {
        this.numeroBon = numeroBon;
    }

    public Date getDateSortie() {
        return dateSortie;
    }

    public void setDateSortie(Date dateSortie) {
        this.dateSortie = dateSortie;
    }

    public List<ConteneurDtoMobile> getConteneurDtos() {
        return conteneurDtos;
    }

    public void setConteneurDtos(List<ConteneurDtoMobile> conteneurDtos) {
        this.conteneurDtos = conteneurDtos;
    }
}
