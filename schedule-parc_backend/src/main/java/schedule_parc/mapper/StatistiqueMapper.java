package schedule_parc.mapper;

import org.springframework.stereotype.Component;
import schedule_parc.dto.StatistiqueConteneurDTO;
import schedule_parc.dto.StatistiqueRapportDTO;

import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class StatistiqueMapper {

    // Mapping pour les statistiques simples
    public static List<StatistiqueConteneurDTO> mapToStatistiqueDTO(List<Object[]> results) {
        List<StatistiqueConteneurDTO> dtos = new ArrayList<>();
        
        if (results != null) {
            results.forEach(result -> {
                if (result != null) {
                    StatistiqueConteneurDTO dto = new StatistiqueConteneurDTO();
                    
                    if (result.length >= 5) {
                        dto.setCodeOffice((String) result[0]);
                        dto.setOffice((String) result[1]);
                        dto.setDateStr((String) result[2]);
                        
                        if (result[3] != null) {
                            dto.setConteneurs20Pieds(toLong(result[3]));
                        }
                        
                        if (result[4] != null) {
                            dto.setConteneurs40Pieds(toLong(result[4]));
                        }
                    }
                    
                    dtos.add(dto);
                }
            });
        }
        
        return dtos;
    }

    // Mapping pour rapport journalier
    public static List<StatistiqueRapportDTO> mapToRapportDTO(List<Object[]> results, Date dateRapport) {
        List<StatistiqueRapportDTO> dtos = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        
        Long totalTC40 = 0L;
        Long totalTC20 = 0L;
        
        if (results != null) {
            results.forEach(result -> {
                if (result != null) {
                    StatistiqueRapportDTO dto = new StatistiqueRapportDTO();
                    
                    if (result.length >= 5) {
                        dto.setCodeOffice((String) result[0]);
                        dto.setOffice((String) result[1]);
                        dto.setDateRapport(sdf.format(dateRapport));
                        dto.setServiceNom("PARC CONTENEUR");
                        
                        Long tc20 = toLong(result[3]);
                        Long tc40 = toLong(result[4]);
                        
                        dto.setTc20(tc20);
                        dto.setTc40(tc40);
                    }
                    
                    dtos.add(dto);
                }
            });
            
            // Calculer les totaux
            totalTC20 = dtos.stream().mapToLong(dto -> dto.getTc20() != null ? dto.getTc20() : 0L).sum();
            totalTC40 = dtos.stream().mapToLong(dto -> dto.getTc40() != null ? dto.getTc40() : 0L).sum();
            
            // Ajouter une ligne de totaux
            StatistiqueRapportDTO totalDto = new StatistiqueRapportDTO();
            totalDto.setCodeOffice("TOTAL");
            totalDto.setOffice("TOTAUX");
           totalDto.setTc20(totalTC20);
            totalDto.setTc40(totalTC40);
            totalDto.setTotalConteneur20(totalTC20);
            totalDto.setTotalConteneur40(totalTC40);
            totalDto.setTotalConteneursSortis(totalTC20 + totalTC40);
            totalDto.setDateRapport(sdf.format(dateRapport));
            
            dtos.add(totalDto);
        }
        
        return dtos;
    }

    // Mapping pour rapport période
    public static List<StatistiqueRapportDTO> mapToRapportPeriodeDTO(List<Object[]> results, Date dateDebut, Date dateFin) {
        List<StatistiqueRapportDTO> dtos = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        
        Long totalTC40 = 0L;
        Long totalTC20 = 0L;
        
        if (results != null) {
            results.forEach(result -> {
                if (result != null) {
                    StatistiqueRapportDTO dto = new StatistiqueRapportDTO();
                    
                    if (result.length >= 5) {
                        dto.setCodeOffice((String) result[0]);
                        dto.setOffice((String) result[1]);
                        dto.setDateRapport(sdf.format(dateDebut) + " au " + sdf.format(dateFin));
                        dto.setServiceNom("PARC CONTENEUR - RAPPORT PÉRIODE");
                        
                        Long tc20 = toLong(result[3]);
                        Long tc40 = toLong(result[4]);
                        
                        dto.setTc20(tc20);
                        dto.setTc40(tc40);
                    }
                    
                    dtos.add(dto);
                }
            });
            
            // Calculer les totaux
            totalTC20 = dtos.stream().mapToLong(dto -> dto.getTc20() != null ? dto.getTc20() : 0L).sum();
            totalTC40 = dtos.stream().mapToLong(dto -> dto.getTc40() != null ? dto.getTc40() : 0L).sum();
            
            // Ajouter une ligne de totaux
            StatistiqueRapportDTO totalDto = new StatistiqueRapportDTO();
            totalDto.setCodeOffice("TOTAL");
            totalDto.setOffice("TOTAUX PÉRIODE");
            totalDto.setTc20(totalTC20);
            totalDto.setTc40(totalTC40);
            totalDto.setTotalConteneur20(totalTC20);
            totalDto.setTotalConteneur40(totalTC40);
            totalDto.setTotalConteneursSortis(totalTC20 + totalTC40);
            totalDto.setDateRapport(sdf.format(dateDebut) + " au " + sdf.format(dateFin));
            
            dtos.add(totalDto);
        }
        
        return dtos;
    }

    private static Long toLong(Object value) {
        if (value == null) {
            return 0L;
        }
        if (value instanceof BigInteger) {
            return ((BigInteger) value).longValue();
        }
        if (value instanceof Integer) {
            return ((Integer) value).longValue();
        }
        if (value instanceof Long) {
            return (Long) value;
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}