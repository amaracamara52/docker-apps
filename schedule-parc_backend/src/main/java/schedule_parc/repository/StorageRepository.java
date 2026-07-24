package schedule_parc.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import schedule_parc.domain.StoredFile;

@Repository
public interface StorageRepository extends JpaRepository<StoredFile, String> {
    Optional<StoredFile> findByName(String fileName);
}

