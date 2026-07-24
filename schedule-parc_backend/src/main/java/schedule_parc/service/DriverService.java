package schedule_parc.service;

import java.util.List;

import schedule_parc.dto.DriverDto;

public interface DriverService {
	DriverDto save(DriverDto driverDto);
    DriverDto update(String uuid, DriverDto driverDto);
    void delete(String uuid);
    DriverDto findByUuid(String uuid);
    DriverDto findByNumberPermis(String Numberpermis);
    DriverDto findByUtilisateur(String utilisateurUuid);
    List<DriverDto> findAll();

}
