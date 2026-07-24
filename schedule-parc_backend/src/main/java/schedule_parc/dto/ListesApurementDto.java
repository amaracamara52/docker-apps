package schedule_parc.dto;
import schedule_parc.dto.ConteneurInfoDto;

import java.util.List;

// ✅ DTO PRINCIPAL POUR LISTES APUREMENT
public class ListesApurementDto {
   // private UserInfoDto user;
    private String refRendezVous;
    private String refDeclaration;
    private String chauffeur;
    private String immatriculation;
    private String destination;
    private List<ConteneurInfoDto> listesConteneurs;
    
    // Constructeurs
    public ListesApurementDto() {}
    
   
    public String getRefRendezVous() { 
        return refRendezVous; 
    }
    
    public void setRefRendezVous(String refRendezVous) { 
        this.refRendezVous = refRendezVous; 
    }
    
    public String getRefDeclaration() { 
        return refDeclaration; 
    }
    
    public void setRefDeclaration(String refDeclaration) { 
        this.refDeclaration = refDeclaration; 
    }
    
    public String getChauffeur() { 
        return chauffeur; 
    }
    
    public void setChauffeur(String chauffeur) { 
        this.chauffeur = chauffeur; 
    }
    
    public String getImmatriculation() { 
        return immatriculation; 
    }
    
    public void setImmatriculation(String immatriculation) { 
        this.immatriculation = immatriculation; 
    }
    
    public String getDestination() { 
        return destination; 
    }
    
    public void setDestination(String destination) { 
        this.destination = destination; 
    }
    
    public List<ConteneurInfoDto> getListesConteneurs() { 
        return listesConteneurs; 
    }
    
    public void setListesConteneurs(List<ConteneurInfoDto> listesConteneurs) { 
        this.listesConteneurs = listesConteneurs; 
    }
}