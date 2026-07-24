package schedule_parc.repository;

import java.util.Date;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import schedule_parc.domain.Utilisateur;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, String> {
   Optional<Utilisateur> findByUsername(String username);
   @Query(value="select * from utilisateur u \n" +
           "where u.enabled  = true  and (u.email =:key or u.telephone =:key)",nativeQuery = true)
   Optional<Utilisateur> findByEmail(@Param("key") String email);

   @Query(value="select * from utilisateur u \n" +
           "where u.email =:key or u.telephone =:key",nativeQuery = true)
   Optional<Utilisateur> findByEmailOrPhone(@Param("key") String email);
   Optional<Utilisateur> findByKeycloakId(String keycloakId);
   Optional<Utilisateur> findByUuid(String uuid);
   boolean existsByUsername(String username);
   boolean existsByEmail(String email);

   @Query(value = "SELECT u FROM Utilisateur u \n" +
           "WHERE (:keyword IS NULL OR \n" +
           "    CAST(u.codeDeclarant AS string) LIKE CONCAT('%', CAST(:keyword AS string), '%') OR \n" +
           "    LOWER(u.codeEntreprise) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')) OR \n" +
           "    LOWER(u.username) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')) OR\n" +
           "    LOWER(u.email) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')) OR\n" +
           "    LOWER(u.telephone) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))\n" +
           ")",
           nativeQuery = false)
   Page<Utilisateur> utilisateurWithPaginationSearchReactive(@Param("keyword") String keyword, Pageable pageable);
}