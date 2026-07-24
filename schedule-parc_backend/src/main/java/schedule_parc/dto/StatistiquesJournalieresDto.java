package schedule_parc.dto;


import java.util.Date;

public class StatistiquesJournalieresDto {
    private Date date;
    private Long nombreConteneurs;
    
    public StatistiquesJournalieresDto() {
    }
    
    public StatistiquesJournalieresDto(Date date, Long nombreConteneurs) {
        this.date = date;
        this.nombreConteneurs = nombreConteneurs;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public Long getNombreConteneurs() {
        return nombreConteneurs;
    }

    public void setNombreConteneurs(Long nombreConteneurs) {
        this.nombreConteneurs = nombreConteneurs;
    }
}





