package schedule_parc.service;

import java.util.List;

import schedule_parc.dto.PageDataDto;
import schedule_parc.dto.SearchCritariaDto;
import schedule_parc.dto.UtilisateurDto;
import schedule_parc.enume.EnumRole;

public interface UtilisateurService {
	    UtilisateurDto save(UtilisateurDto utilisateurDto);
	    UtilisateurDto update(String uuid, UtilisateurDto utilisateurDto);
	    void delete(String uuid);
	    UtilisateurDto findByUuid(String uuid);
	    UtilisateurDto findByUsername(String username);
	    UtilisateurDto findByEmail(String email);
	    UtilisateurDto findByEmailOrPhone(String email);
	    List<UtilisateurDto> findAll();
		PageDataDto<UtilisateurDto> listeUtilisateur(SearchCritariaDto searchCritariaDto,int page,int size);
	    void updatePassword(String uuid, String oldPassword, String newPassword);
	    UtilisateurDto toggleEnabled(String uuid);
	    void addRole(String uuid, EnumRole role);
	    void removeRole(String uuid, EnumRole role);
	    UtilisateurDto getUtilisateurByEmail(String email);
		UtilisateurDto getCurrentUser();

}
