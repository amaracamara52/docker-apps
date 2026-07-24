package schedule_parc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import schedule_parc.dto.StatistiqueConteneurDTO;
import schedule_parc.dto.StatistiqueRapportDTO;
import schedule_parc.service.StatistiqueConteneurDouneService;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/statistiquesDouane")
@CrossOrigin(origins = "*")
public class StatistiqueDouaneController {
	 @Autowired
	    private StatistiqueConteneurDouneService statistiqueService;
	@GetMapping("/rapport-journalier")
	public ResponseEntity<List<StatistiqueRapportDTO>> getRapportJournalier(
	        @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
	    
	    List<StatistiqueRapportDTO> rapport = statistiqueService.getRapportJournalier(date);
	    return ResponseEntity.ok(rapport);
	}

	@GetMapping("/rapport-periode")
	public ResponseEntity<List<StatistiqueRapportDTO>> getRapportPeriode(
	        @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
	        @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin) {
	    
	    List<StatistiqueRapportDTO> rapport = statistiqueService.getRapportPeriode(dateDebut, dateFin);
	    return ResponseEntity.ok(rapport);
	}
	@GetMapping("/aujourd-hui")
    public ResponseEntity<List<StatistiqueConteneurDTO>> getStatistiquesAujourdhui() {
        List<StatistiqueConteneurDTO> stats = statistiqueService.getStatistiquesAujourdhui();
        return ResponseEntity.ok(stats);
    }

}
