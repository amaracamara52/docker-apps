package schedule_parc.service;

import schedule_parc.dto.ConteneurAffectationDto;
import schedule_parc.dto.PageDataDto;
import schedule_parc.dto.StatistiquesDestinationDto;
import java.util.Date;
import java.util.List;
import schedule_parc.dto.TableauDeBordUniverselDto;
import java.util.Map;
import schedule_parc.dto.EvolutionJournaliereDto;

public interface ConteneurAffectationService {
    ConteneurAffectationDto addConteneurAffectation(ConteneurAffectationDto conteneurAffectationDto);
    ConteneurAffectationDto updateConteneurAffectation(ConteneurAffectationDto conteneurAffectationDto,String uuid);
    List<ConteneurAffectationDto> listeAppurement();
    ConteneurAffectationDto validationSortieConteneurAffecte(String reference);
    ConteneurAffectationDto getConteneur(String reference);
    ConteneurAffectationDto getConteneurByDeclaration(String uuid);
    ConteneurAffectationDto getConteneurScan(String reference);
    void delete(String uuid);
    PageDataDto<ConteneurAffectationDto> rechercheConteneurs(String key,Date dateDebutSortie, 
            Date dateFinSortie, 
            int page, 
            int size);
    public PageDataDto<ConteneurAffectationDto> getListeAppurementSortiePagines(int page, int size);
    PageDataDto<ConteneurAffectationDto> getListeAppurementEnAttentePagines(int page, int size);
    
    TableauDeBordUniverselDto getTableauDeBordUniversel(String codeDeclarantFiltre, Date dateDebut, Date dateFin, int page, int size);
   public PageDataDto<ConteneurAffectationDto> rechercherConteneursSortis(
		    String searchKey,
            String codeDeclarant, 
            Date dateDebut, 
            Date dateFin, 
            int page, 
            int size);
   PageDataDto<ConteneurAffectationDto> rechercherConteneursSortisAvecDetails(
	        String codeDeclarant,
	        Date dateDebut,
	        Date dateFin,
	        String searchTerm,
	        int page,
	        int size);
   Map<String, Object> getStatistiquesConteneursExactes();
   PageDataDto<ConteneurAffectationDto> rechercherConteneursstatussurlisteappurement(
	        String searchKey,
	        String codeDeclarant, 
	        int page,
	        int size);
   ConteneurAffectationDto modifierChauffeur(ConteneurAffectationDto conteneurDto);
   ConteneurAffectationDto getConteneurByNumero(String numero);
   List<EvolutionJournaliereDto> getEvolutionJournaliereData(String codeDeclarantFiltre, int nombreJours);

List<EvolutionJournaliereDto> getEvolutionPeriodeData(Date dateDebut, Date dateFin, String codeDeclarantFiltre);
List<Map<String, Object>> getStatistiquesParDestination();
List<Map<String, Object>> getStatistiquesParDestinationPeriode(Date dateDebut, Date dateFin);
List<Map<String, Object>> getStatistiquesParDestinationDeclarant(String codeDeclarant);
List<Map<String, Object>> getStatistiquesCompletesParDestination();
List<Map<String, Object>> getEvolutionParDestination(Date dateDebut, Date dateFin);
PageDataDto<StatistiquesDestinationDto> getStatistiquesDestinations(String codeDeclarantFiltre, Date dateDebut, Date dateFin, int page, int size);
}
