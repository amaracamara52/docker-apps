package schedule_parc.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;


import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import schedule_parc.domain.Declarant;

public interface DeclarantRepository extends JpaRepository<Declarant,String> {
	Optional<Declarant> findByUuid(String uuid);
	@Query("select d from Declarant d where d.codeDeclarant=:x")
	Optional<Declarant> findByCodeDeclarant(@Param("x") String codeDeclarant);
}
