package schedule_parc.controller;

import java.io.IOException;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.List;

import schedule_parc.domain.StoredFile;
import schedule_parc.dto.StoredFileDto;
import schedule_parc.dto.StoredFileInfoDto;
import schedule_parc.mapper.Mapper;
import schedule_parc.repository.StoredFilesRepository;
import schedule_parc.service.StoredFileService;



@RestController
@CrossOrigin(origins = "*")
public class StoredFileController {

StoredFile fileDB = new StoredFile();
    
    @Autowired
    private StoredFileService storedFileService;
    @Autowired
    private StoredFilesRepository storedFileRepository; 
    
    Logger logger = LoggerFactory.getLogger(StoredFileController.class);

    @PostMapping("/upload")
    public ResponseEntity<StoredFileInfoDto> uploadStoredFile(@RequestParam("file") MultipartFile file) {
    	System.err.println("Entré");
    	System.err.println(file);
    	String message = "";
      logger.info("file: {}",file);
      try {
          StoredFile storedFile =  storedFileService.uploadStoredFile(file);

        message = "Uploaded the file successfully: " + file.getOriginalFilename();
        
        
        return ResponseEntity.status(HttpStatus.OK).body(Mapper.toStoredFileInfoDto(storedFile));
      } catch (Exception e) {
        message = "Could not upload the file: " + file.getOriginalFilename() + "!";
        System.err.println(message);
        return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(null);
      }
    }

    @GetMapping("/file/{uuid}")
    public ResponseEntity<StoredFileDto> getStoredFileById(@PathVariable String uuid) {
        StoredFile fileDB = storedFileService.getStoredFileById(uuid);

      return ResponseEntity.ok()
//          .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileDB.getName() + "\"")
          .body(Mapper.toStoredFileDto(fileDB));
    }
    
    @GetMapping("/listefile")
    public ResponseEntity<StoredFileInfoDto> getListStoredFile() {
    	System.err.println("Bien entrée dans la fonction");
    	List<StoredFile> listeStoredFile = storedFileRepository.findAll();
		List<StoredFileDto> listeStoredFileDto = new ArrayList<>();
		listeStoredFile.forEach(val->{
			listeStoredFileDto.add(Mapper.toStoredFileDto(val));
			fileDB = val;
			System.err.println(fileDB);
		});
    	
    	

        return ResponseEntity.ok()
//            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileDB.getName() + "\"")
        		.body(Mapper.toStoredFileInfoDto(fileDB));
    }
    
    @DeleteMapping("/storeFile/{uuid}")
	void deleteFile(@PathVariable String uuid) {
    	storedFileService.delete(uuid);
	}

}
