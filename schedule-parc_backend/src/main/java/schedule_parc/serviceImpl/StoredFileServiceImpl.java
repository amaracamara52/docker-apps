package schedule_parc.serviceImpl;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.StringUtils;
import java.util.Date;
import java.util.List;

import schedule_parc.domain.StoredFile;
import schedule_parc.dto.StoredFileDto;
import schedule_parc.mapper.Mapper;
import schedule_parc.repository.StoredFilesRepository;
import schedule_parc.service.StoredFileService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.nio.file.Paths;
@Service
public class StoredFileServiceImpl implements StoredFileService {
	private static final Logger logger = LoggerFactory.getLogger(StoredFileServiceImpl.class);

private final Path root = Paths.get("uploads");
	
	@Autowired
	private StoredFilesRepository storedFilesRepository;

	@Override
	public StoredFile uploadStoredFile(MultipartFile file) throws IOException {
		// TODO Auto-generated method stub
		 String fileName = StringUtils.cleanPath(file.getOriginalFilename()); 
	        StoredFile storedFile = new StoredFile(fileName, file.getContentType(), file.getBytes());
	        return storedFilesRepository.save(storedFile);
	}

	@Override
	public StoredFile getStoredFile(String uuid) {
		// TODO Auto-generated method stub
		return storedFilesRepository.getById(uuid);
	}

	@Override
	public StoredFile getStoredFileById(String uuid) {
		// TODO Auto-generated method stub
		return storedFilesRepository.getById(uuid);
	}

	@Override
	public List<StoredFile> loadAll() {
		// TODO Auto-generated method stub
		return storedFilesRepository.findAll();
	}

	@Override
	public void delete(String uuid) {
		// TODO Auto-generated method stub
		storedFilesRepository.deleteById(uuid);
	}

	
}
