package schedule_parc.dto;

public class StatistiqueDto {
    private Long totalDesConteneurs = 0L;
    private Long totalDesConteneurEnAttente = 0L;
    private Long totalDesConteneurSortie = 0L;
    
    // Constructeurs
    public StatistiqueDto() {}
    
    public StatistiqueDto(Long totalDesConteneurs, Long totalDesConteneurEnAttente, Long totalDesConteneurSortie) {
        this.totalDesConteneurs = totalDesConteneurs;
        this.totalDesConteneurEnAttente = totalDesConteneurEnAttente;
        this.totalDesConteneurSortie = totalDesConteneurSortie;
    }
 // Getters et setters
    public Long getTotalDesConteneurs() { return totalDesConteneurs; }
    public void setTotalDesConteneurs(Long totalDesConteneurs) { this.totalDesConteneurs = totalDesConteneurs; }
    
    public Long getTotalDesConteneurEnAttente() { return totalDesConteneurEnAttente; }
    public void setTotalDesConteneurEnAttente(Long totalDesConteneurEnAttente) { this.totalDesConteneurEnAttente = totalDesConteneurEnAttente; }
    
    public Long getTotalDesConteneurSortie() { return totalDesConteneurSortie; }
    public void setTotalDesConteneurSortie(Long totalDesConteneurSortie) { this.totalDesConteneurSortie = totalDesConteneurSortie; }
}