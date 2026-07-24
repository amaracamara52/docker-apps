package schedule_parc.dto;

import java.util.ArrayList;
import java.util.List;

public class ApiResponseDto {
	 private UserInfoDto user;
	    private StatistiqueDto statistique;
	    private List<ConteneurDataDto> conteneurDataDtos = new ArrayList<>();
	    
	    // Constructeurs
	 public ApiResponseDto() {}

	public ApiResponseDto(UserInfoDto user, StatistiqueDto statistique, List<ConteneurDataDto> conteneurDataDtos) {
		this.user = user;
		this.statistique = statistique;
		this.conteneurDataDtos = conteneurDataDtos;
	}

	public UserInfoDto getUser() {
		return user;
	}

	public void setUser(UserInfoDto user) {
		this.user = user;
	}

	public StatistiqueDto getStatistique() {
		return statistique;
	}

	public void setStatistique(StatistiqueDto statistique) {
		this.statistique = statistique;
	}

	public List<ConteneurDataDto> getConteneurDataDtos() {
		return conteneurDataDtos;
	}

	public void setConteneurDataDtos(List<ConteneurDataDto> conteneurDataDtos) {
		this.conteneurDataDtos = conteneurDataDtos;
	}
}