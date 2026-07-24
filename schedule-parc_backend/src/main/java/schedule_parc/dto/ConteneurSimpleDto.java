package schedule_parc.dto;
import java.util.List;

public class ConteneurSimpleDto {
    private String numeroConteneur;
    private String typeConteneur;
    private String statusConteneur; // ✅ CORRIGÉ : String, pas boolean
    
    public ConteneurSimpleDto() {}
    
    public ConteneurSimpleDto(String numeroConteneur, String typeConteneur, String statusConteneur) {
        this.numeroConteneur = numeroConteneur;
        this.typeConteneur = typeConteneur;
        this.statusConteneur = statusConteneur;
    }
    
    // Getters et Setters
    public String getNumeroConteneur() { return numeroConteneur; }
    public void setNumeroConteneur(String numeroConteneur) { this.numeroConteneur = numeroConteneur; }
    
    public String getTypeConteneur() { return typeConteneur; }
    public void setTypeConteneur(String typeConteneur) { this.typeConteneur = typeConteneur; }
    
    public String getStatusConteneur() { return statusConteneur; }
    public void setStatusConteneur(String statusConteneur) { this.statusConteneur = statusConteneur; }
}
