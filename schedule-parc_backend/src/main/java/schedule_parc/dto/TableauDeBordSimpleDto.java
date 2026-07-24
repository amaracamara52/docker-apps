package schedule_parc.dto;
import java.util.List;
import schedule_parc.dto.UserInfoDto;
import schedule_parc.dto.ConteneurAffectationDto;

public class TableauDeBordSimpleDto {
    private UserInfoDto user;
    private Long nombreConteneur;
    private Long nombreConteneurEnAttente;
    private Long nombreConteneurSortie;
    private List<ConteneurAffectationDto> listeDeConteneurSortie;
    
    // Constructeurs
    public TableauDeBordSimpleDto() {}
    
    public TableauDeBordSimpleDto(UserInfoDto user, Long nombreConteneur, 
                                 Long nombreConteneurEnAttente, Long nombreConteneurSortie, 
                                 List<ConteneurAffectationDto> listeDeConteneurSortie) {
        this.user = user;
        this.nombreConteneur = nombreConteneur;
        this.nombreConteneurEnAttente = nombreConteneurEnAttente;
        this.nombreConteneurSortie = nombreConteneurSortie;
        this.listeDeConteneurSortie = listeDeConteneurSortie;
    }
    
    // Getters et Setters
    public UserInfoDto getUser() { return user; }
    public void setUser(UserInfoDto user) { this.user = user; }
    
    public Long getNombreConteneur() { return nombreConteneur; }
    public void setNombreConteneur(Long nombreConteneur) { this.nombreConteneur = nombreConteneur; }
    
    public Long getNombreConteneurEnAttente() { return nombreConteneurEnAttente; }
    public void setNombreConteneurEnAttente(Long nombreConteneurEnAttente) { 
        this.nombreConteneurEnAttente = nombreConteneurEnAttente; 
    }
    
    public Long getNombreConteneurSortie() { return nombreConteneurSortie; }
    public void setNombreConteneurSortie(Long nombreConteneurSortie) { 
        this.nombreConteneurSortie = nombreConteneurSortie; 
    }
    
    public List<ConteneurAffectationDto> getListeDeConteneurSortie() { return listeDeConteneurSortie; }
    public void setListeDeConteneurSortie(List<ConteneurAffectationDto> listeDeConteneurSortie) { 
        this.listeDeConteneurSortie = listeDeConteneurSortie; 
    }
}