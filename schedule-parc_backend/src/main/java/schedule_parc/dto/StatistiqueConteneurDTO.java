package schedule_parc.dto;

public class StatistiqueConteneurDTO {
    private String codeOffice;
    private String office;
    private String dateStr;
    private Long conteneurs20Pieds;
    private Long conteneurs40Pieds;
    private Long totalConteneurs;

    public StatistiqueConteneurDTO() {}

    public StatistiqueConteneurDTO(String codeOffice, String office, String dateStr, 
                                  Long conteneurs20Pieds, Long conteneurs40Pieds) {
        this.codeOffice = codeOffice;
        this.office = office;
        this.dateStr = dateStr;
        this.conteneurs20Pieds = conteneurs20Pieds != null ? conteneurs20Pieds : 0L;
        this.conteneurs40Pieds = conteneurs40Pieds != null ? conteneurs40Pieds : 0L;
        this.totalConteneurs = this.conteneurs20Pieds + this.conteneurs40Pieds;
    }

    // Getters et Setters
    public String getCodeOffice() { return codeOffice; }
    public void setCodeOffice(String codeOffice) { this.codeOffice = codeOffice; }

    public String getOffice() { return office; }
    public void setOffice(String office) { this.office = office; }

    public String getDateStr() { return dateStr; }
    public void setDateStr(String dateStr) { this.dateStr = dateStr; }

    public Long getConteneurs20Pieds() { return conteneurs20Pieds; }
    public void setConteneurs20Pieds(Long conteneurs20Pieds) { 
        this.conteneurs20Pieds = conteneurs20Pieds;
        this.calculateTotal();
    }

    public Long getConteneurs40Pieds() { return conteneurs40Pieds; }
    public void setConteneurs40Pieds(Long conteneurs40Pieds) { 
        this.conteneurs40Pieds = conteneurs40Pieds;
        this.calculateTotal();
    }

    public Long getTotalConteneurs() { return totalConteneurs; }
    public void setTotalConteneurs(Long totalConteneurs) { this.totalConteneurs = totalConteneurs; }

    private void calculateTotal() {
        this.totalConteneurs = (this.conteneurs20Pieds != null ? this.conteneurs20Pieds : 0L) + 
                              (this.conteneurs40Pieds != null ? this.conteneurs40Pieds : 0L);
    }
}
