package schedule_parc.dto;
import schedule_parc.dto.*;
import java.util.List;

public class ListesApurementResponseDto {
    private UserInfoDto user;                    
    private List<ListesApurementDto> groupes; 
private PageDto page;    	
    
    // Constructeurs
    public ListesApurementResponseDto() {}
    
    public ListesApurementResponseDto(UserInfoDto user, List<ListesApurementDto> groupes,PageDto page) {
        this.user = user;
        this.groupes = groupes;
		 this.page = page;
    }
    
    // Getters et Setters
    public UserInfoDto getUser() { return user; }
    public void setUser(UserInfoDto user) { this.user = user; }
    
    public List<ListesApurementDto> getGroupes() { return groupes; }
    public void setGroupes(List<ListesApurementDto> groupes) { this.groupes = groupes; }
	 public PageDto getPage() { return page; }
    public void setPage(PageDto page) { this.page = page; }
}
