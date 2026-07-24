package schedule_parc.dto;

import schedule_parc.dto.UserInfoDto;
import schedule_parc.dto.DeclarationSimpleDto;
import java.util.List;

public class ListeDeclarationsSimpleDto {
    private UserInfoDto user;
    private List<DeclarationSimpleDto> declarations;
    
    public ListeDeclarationsSimpleDto() {}
    
    public UserInfoDto getUser() { return user; }
    public void setUser(UserInfoDto user) { this.user = user; }
    
    public List<DeclarationSimpleDto> getDeclarations() { return declarations; }
    public void setDeclarations(List<DeclarationSimpleDto> declarations) { this.declarations = declarations; }
}
