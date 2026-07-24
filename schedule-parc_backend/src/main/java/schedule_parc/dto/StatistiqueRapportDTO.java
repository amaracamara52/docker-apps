package schedule_parc.dto;

public class StatistiqueRapportDTO {
    // En-tête du rapport
    private String dateRapport;
    private String serviceNom;
    
    // Statistiques par bureau
    private String codeOffice;
    private String office;
    private Long tc40; // Conteneurs 40 pieds
    private Long tc20; // Conteneurs 20 pieds
    
    // Totaux globaux
    private Long totalConteneur40;
    private Long totalConteneur20;
    private Long totalConteneursSortis;

    // Constructeurs
    public StatistiqueRapportDTO() {}

    public StatistiqueRapportDTO(String codeOffice, String office, Long tc40, Long tc20) {
        this.codeOffice = codeOffice;
        this.office = office;
        this.tc40 = tc40 != null ? tc40 : 0L;
        this.tc20 = tc20 != null ? tc20 : 0L;
    }

    // Getters et Setters
    public String getDateRapport() { return dateRapport; }
    public void setDateRapport(String dateRapport) { this.dateRapport = dateRapport; }

    public String getServiceNom() { return serviceNom; }
    public void setServiceNom(String serviceNom) { this.serviceNom = serviceNom; }

    public String getCodeOffice() { return codeOffice; }
    public void setCodeOffice(String codeOffice) { this.codeOffice = codeOffice; }

    public String getOffice() { return office; }
    public void setOffice(String office) { this.office = office; }

    public Long getTc40() { return tc40; }
    public void setTc40(Long tc40) { this.tc40 = tc40; }

    public Long getTc20() { return tc20; }
    public void setTc20(Long tc20) { this.tc20 = tc20; }

    public Long getTotalConteneur40() { return totalConteneur40; }
    public void setTotalConteneur40(Long totalConteneur40) { this.totalConteneur40 = totalConteneur40; }

    public Long getTotalConteneur20() { return totalConteneur20; }
    public void setTotalConteneur20(Long totalConteneur20) { this.totalConteneur20 = totalConteneur20; }

    public Long getTotalConteneursSortis() { return totalConteneursSortis; }
    public void setTotalConteneursSortis(Long totalConteneursSortis) { this.totalConteneursSortis = totalConteneursSortis; }
}