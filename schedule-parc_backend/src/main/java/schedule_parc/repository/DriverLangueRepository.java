package schedule_parc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import schedule_parc.domain.DriverLangue;

public interface DriverLangueRepository extends JpaRepository<DriverLangue,String> {
}
