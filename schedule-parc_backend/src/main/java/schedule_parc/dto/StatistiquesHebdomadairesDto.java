package schedule_parc.dto;

public class StatistiquesHebdomadairesDto {
    private int annee;
    private int semaine;
    private Long nombreConteneurs;
    
    public StatistiquesHebdomadairesDto() {
    }
    
    public StatistiquesHebdomadairesDto(int annee, int semaine, Long nombreConteneurs) {
        this.annee = annee;
        this.semaine = semaine;
        this.nombreConteneurs = nombreConteneurs;
    }

    public int getAnnee() {
        return annee;
    }

    public void setAnnee(int annee) {
        this.annee = annee;
    }

    public int getSemaine() {
        return semaine;
    }

    public void setSemaine(int semaine) {
        this.semaine = semaine;
    }

    public Long getNombreConteneurs() {
        return nombreConteneurs;
    }

    public void setNombreConteneurs(Long nombreConteneurs) {
        this.nombreConteneurs = nombreConteneurs;
    }
}