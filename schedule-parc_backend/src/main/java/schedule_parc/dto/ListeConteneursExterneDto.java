package schedule_parc.dto;

import java.util.List;
import java.util.ArrayList;


    
public class ListeConteneursExterneDto {
    private FiltreDto filtre;
    private List<ConteneurDataDto> data;
    private PageDto page;
    
    // Constructeurs
    public ListeConteneursExterneDto() {}
    
    public ListeConteneursExterneDto(FiltreDto filtre, List<ConteneurDataDto> data, PageDto page) {
        this.filtre = filtre;
        this.data = data;
        this.page = page;
    }
    
    // Getters et setters
    public FiltreDto getFiltre() { return filtre; }
    public void setFiltre(FiltreDto filtre) { this.filtre = filtre; }
    
    public List<ConteneurDataDto> getData() { return data; }
    public void setData(List<ConteneurDataDto> data) { this.data = data; }
    
    public PageDto getPage() { return page; }
    public void setPage(PageDto page) { this.page = page; }
}