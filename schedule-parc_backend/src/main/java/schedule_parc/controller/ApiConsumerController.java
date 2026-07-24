package schedule_parc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import schedule_parc.apiConsumer.ApiConsumerSydonia;
import schedule_parc.dto.ConteneurInfoDto;
import schedule_parc.dto.sydonia.BonDeSortieDto;
import schedule_parc.dto.sydonia.DetailBonDeSortieDto;
import schedule_parc.dto.sydonia.DeclarantDto;
import schedule_parc.dto.sydonia.DeclarationDto;

@RestController
@RequestMapping("sydonia")
@CrossOrigin("*")
public class ApiConsumerController {

    @Autowired
    private ApiConsumerSydonia apiConsumerSydonia;

    @GetMapping("/declarant/{code}")
    public Mono<DeclarantDto> getDeclarant(@PathVariable String code){
        return apiConsumerSydonia.getDeclarant(code);
    }

    @GetMapping("/declaration/{reference}")
    public Mono<DeclarationDto> getDeclaration(@PathVariable String reference){
        return apiConsumerSydonia.getDeclaration(reference);
    }

    @GetMapping("/bonSortie/{reference}")
    public Flux<BonDeSortieDto> getBonsortie(@PathVariable String reference){
        return apiConsumerSydonia.getBonDeSortie(reference);
    }


    @GetMapping("/detailBonSortie/{reference}/{refBon}")
    public Flux<DetailBonDeSortieDto> getDetailBonSortie(@PathVariable String reference,@PathVariable String refBon){
        return apiConsumerSydonia.getDetailBonDeSortie(reference,refBon);
    }

    @GetMapping("/conteneurByBonSortie/{reference}/{refBon}")
    public Flux<ConteneurInfoDto> getConteneurByBonSortie(@PathVariable String reference, @PathVariable String refBon){
        return apiConsumerSydonia.getConteneurByBonSortie(reference,refBon);
    }
}
