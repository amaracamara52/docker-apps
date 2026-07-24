package schedule_parc.apiConsumer;

import org.springframework.stereotype.Service;

import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import schedule_parc.dto.ConteneurInfoDto;
import schedule_parc.dto.sydonia.BonDeSortieDto;
import schedule_parc.dto.sydonia.DetailBonDeSortieDto;
import schedule_parc.dto.sydonia.DeclarantDto;
import schedule_parc.dto.sydonia.DeclarationDto;

@Service
public class ApiConsumerSydonia {

    private final WebClient webClient;

    public ApiConsumerSydonia(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("http://41.77.184.36:9008/sydenpoint-03-backend").build();
    }


    public Mono<DeclarantDto> getDeclarant(String code) {
        return webClient.get()
                .uri("/getDec/{code}", code)
                .retrieve()
                .bodyToMono(DeclarantDto.class);
    }

    public Mono<DeclarationDto> getDeclaration(String reference) {
        return webClient.get()
                .uri("/declaration/{reference}", reference)
                .retrieve()
                .bodyToMono(DeclarationDto.class);
    }

    public Flux<BonDeSortieDto> getBonDeSortie(String reference) {
        return webClient.get()
                .uri("/bonSortie/{reference}", reference)
                .retrieve()
                .bodyToFlux(BonDeSortieDto.class);
    }

    public Flux<DetailBonDeSortieDto> getDetailBonDeSortie(String reference,String refBon) {
        return webClient.get()
                .uri("/detailBonSortie/{reference}/{refBon}",reference,refBon)
                .retrieve()
                .bodyToFlux(DetailBonDeSortieDto.class);
    }

    public Flux<ConteneurInfoDto> getConteneurByBonSortie(String reference, String refBon) {
        return webClient.get()
                .uri("/detailBonSortie/{reference}/{refBon}",reference,refBon)
                .retrieve()
                .bodyToFlux(ConteneurInfoDto.class);
    }
}
