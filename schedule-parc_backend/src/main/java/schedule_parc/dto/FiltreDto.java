package schedule_parc.dto;


public class FiltreDto{
    private String codeDeclarant;
    private String startDate;
    private String endDate;
    private String destination;
    
    // Constructeurs
    public FiltreDto() {}
    
    public FiltreDto(String codeDeclarant, String startDate, String endDate, String destination) {
        this.codeDeclarant = codeDeclarant;
        this.startDate = startDate;
        this.endDate = endDate;
        this.destination = destination;
    }
    
    // Getters et setters
    public String getCodeDeclarant() { return codeDeclarant; }
    public void setCodeDeclarant(String codeDeclarant) { this.codeDeclarant = codeDeclarant; }
    
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
}