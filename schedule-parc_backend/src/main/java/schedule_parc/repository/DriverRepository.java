package schedule_parc.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import schedule_parc.domain.Driver;
import schedule_parc.domain.Utilisateur;

@Repository
public interface DriverRepository extends JpaRepository<Driver, String> {
	@Query("SELECT d FROM Driver d WHERE d.numberPermis = :numberPermis")
   Optional<Driver> findByNumberpermis(String numberPermis);
   Optional<Driver> findByUtilisateur(Utilisateur utilisateur);
   Optional<Driver> findByUuid(String uuid);
}
