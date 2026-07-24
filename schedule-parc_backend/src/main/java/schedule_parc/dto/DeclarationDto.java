package schedule_parc.dto;

import org.springframework.format.annotation.DateTimeFormat;
import schedule_parc.domain.Declarant;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;



public class DeclarationDto {
	    private String uuid;
	    private String refDeclarant;
	    private Date annee;
		private String quitance;
		private String numbl;
		private String numLiquidation;
		private DeclarantDto declarant;
		private String codeOffice;
		private String office;
		private double montant;
		@Temporal(TemporalType.DATE)
		@DateTimeFormat(pattern = "yyy-MM-dd")
		private Date dateLiquidation;
		@Temporal(TemporalType.DATE)
		@DateTimeFormat(pattern = "yyy-MM-dd")
		private Date dateQuittance;

		private BonSortieSydoniaDto bonSortieSydoniaDto;
		private BonSortieBolorerDto bonSortieBolorerDto;
		private BonCompagnieDto bonCompagnieDto;
		public String getRefDeclarant() {
			return refDeclarant;
		}
		public void setRefDeclarant(String refDeclarant) {
			this.refDeclarant = refDeclarant;
		}
		public String getUuid() {
			return uuid;
		}
		public void setUuid(String uuid) {
			this.uuid = uuid;
		}
		public Date getAnnee() {
			return annee;
		}
		public void setAnnee(Date annee) {
			this.annee = annee;
		}
		public String getQuitance() {
			return quitance;
		}
		public void setQuitance(String quitance) {
			this.quitance = quitance;
		}
		
		public String getNumbl() {
			return numbl;
		}
		public void setNumbl(String numbl) {
			this.numbl = numbl;
		}
		public String getNumLiquidation() {
			return numLiquidation;
		}
		public void setNumLiquidation(String numLiquidation) {
			this.numLiquidation = numLiquidation;
		}

		public BonSortieSydoniaDto getBonSortieSydoniaDto() {
			return bonSortieSydoniaDto;
		}

		public void setBonSortieSydoniaDto(BonSortieSydoniaDto bonSortieSydoniaDto) {
			this.bonSortieSydoniaDto = bonSortieSydoniaDto;
		}

	public DeclarantDto getDeclarant() {
		return declarant;
	}

	public void setDeclarant(DeclarantDto declarant) {
		this.declarant = declarant;
	}

	public String getCodeOffice() {
		return codeOffice;
	}

	public void setCodeOffice(String codeOffice) {
		this.codeOffice = codeOffice;
	}

	public String getOffice() {
		return office;
	}

	public void setOffice(String office) {
		this.office = office;
	}

	public double getMontant() {
		return montant;
	}

	public void setMontant(double montant) {
		this.montant = montant;
	}

	public BonSortieBolorerDto getBonSortieBolorerDto() {
		return bonSortieBolorerDto;
	}

	public void setBonSortieBolorerDto(BonSortieBolorerDto bonSortieBolorerDto) {
		this.bonSortieBolorerDto = bonSortieBolorerDto;
	}

	public BonCompagnieDto getBonCompagnieDto() {
		return bonCompagnieDto;
	}

	public void setBonCompagnieDto(BonCompagnieDto bonCompagnieDto) {
		this.bonCompagnieDto = bonCompagnieDto;
	}

	public Date getDateLiquidation() {
		return dateLiquidation;
	}

	public void setDateLiquidation(Date dateLiquidation) {
		this.dateLiquidation = dateLiquidation;
	}

	public Date getDateQuittance() {
		return dateQuittance;
	}

	public void setDateQuittance(Date dateQuittance) {
		this.dateQuittance = dateQuittance;
	}
}
