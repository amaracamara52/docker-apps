package schedule_parc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import schedule_parc.dto.DetailAffectationConteneurDto;
import schedule_parc.service.DetailAffectationConteneurService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/detail-affectation-conteneur")
@CrossOrigin(origins = "*")
class DetailAffectationController {

    @Autowired
    private DetailAffectationConteneurService detailAffectationConteneurService;

    @GetMapping("{conteneurAffectationUuid}")
    public List<DetailAffectationConteneurDto> getDetailAffectationConteneur(@PathVariable String conteneurAffectationUuid) {
        return detailAffectationConteneurService.findByConteneurAffectationUuid(conteneurAffectationUuid);
    }
}