package schedule_parc.dto;
import schedule_parc.dto.*;
import java.util.List;

public class ListesrendezvousResponseDto {
    private UserInfoDto user;                    
    private List<RendezVousDto> groupes; 
private PageDto page;    	
    
    // Constructeurs
    public ListesrendezvousResponseDto() {}
    
    public ListesrendezvousResponseDto(UserInfoDto user, List<RendezVousDto> groupes,PageDto page) {
        this.user = user;
        this.groupes = groupes;
		 this.page = page;
    }
    
    // Getters et Setters
    public UserInfoDto getUser() { return user; }
    public void setUser(UserInfoDto user) { this.user = user; }
    
    public List<RendezVousDto> getGroupes() { return groupes; }
    public void setGroupes(List<RendezVousDto> groupes) { this.groupes = groupes; }
	 public PageDto getPage() { return page; }
    public void setPage(PageDto page) { this.page = page; }
}
