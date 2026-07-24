package schedule_parc.dto;

import java.util.List;

public class DeclarationApiResponseDto{
    private UserInfoDto user;

    private List<DeclarationDataDto> data;
    
    public DeclarationApiResponseDto() {}
    
    public DeclarationApiResponseDto(UserInfoDto user, List<DeclarationDataDto> data) {
        this.user = user;
        this.data = data;
    }
    
    // Getters et setters
    public UserInfoDto getUser() { return user; }
    public void setUser(UserInfoDto user) { this.user = user; }

    
    public List<DeclarationDataDto> getData() { return data; }
    public void setData(List<DeclarationDataDto> data) { this.data = data; }
}