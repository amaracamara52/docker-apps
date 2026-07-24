package schedule_parc.service;

import java.io.IOException;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import schedule_parc.domain.StoredFile;
import schedule_parc.dto.StoredFileDto;

public interface StoredFileService {
	StoredFile uploadStoredFile(MultipartFile file) throws IOException;

    StoredFile getStoredFile(String uuid);

    StoredFile getStoredFileById(String uuid);
    
    List<StoredFile>  loadAll();
    void delete(String uuid);
}
