package schedule_parc.dto;
import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;

 public class BonSortieSydoniaInfoDto {
        private String numeroBonsortie;
        
        @JsonFormat(pattern = "yyyy-MM-dd")
        private Date dateBonSortie;
        private List<DetailBonSortieSidonyaDto> detailBonSorties;

        public BonSortieSydoniaInfoDto() {}

        public String getNumeroBonsortie() {
            return numeroBonsortie;
        }
        public void setNumeroBonsortie(String numeroBonsortie) {
            this.numeroBonsortie = numeroBonsortie;
        }
        public Date getDateBonSortie() {
            return dateBonSortie;
        }
        public void setDateBonSortie(Date dateBonSortie) {
            this.dateBonSortie = dateBonSortie;
        }
         public List<DetailBonSortieSidonyaDto> getDetailBonSorties() {
            return detailBonSorties;
        }
        public void setDetailBonSorties(List<DetailBonSortieSidonyaDto> detailBonSorties) {
            this.detailBonSorties = detailBonSorties;
        }
    }