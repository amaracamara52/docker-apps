package schedule_parc.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import schedule_parc.domain.StoredFile;

public interface StoredFilesRepository extends JpaRepository<StoredFile, String> 
{
	Optional<StoredFile> findByUuid(String uuid);
    Optional<StoredFile> findByName(String name);
}

