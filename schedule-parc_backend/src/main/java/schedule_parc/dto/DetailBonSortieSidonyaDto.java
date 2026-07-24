package schedule_parc.dto;

import schedule_parc.domain.BonSortieSydonia;
import schedule_parc.enume.EnumStatut;

import java.util.ArrayList;
import java.util.List;

public class DetailBonSortieSidonyaDto {
	private String uuid;
    private EnumStatut status;
    private String numConteneur;
	private String typeConteneur;
    private String refBonsortie;
	private String titreTransport;
	private String bonsortieSydoniaUuid;
	private boolean out;
    private List<DetailBonSortieSidonyaDto> detailBonSortieSidonyaDtos = new ArrayList<>();
	public String getBonsortieSydoniaUuid() {
		return bonsortieSydoniaUuid;
	}
	public void setBonsortieSydoniaUuid(String bonsortieSydoniaUuid) {
		this.bonsortieSydoniaUuid = bonsortieSydoniaUuid;
	}
	public String getUuid() {
		return uuid;
	}
	public void setUuid(String uuid) {
		this.uuid = uuid;
	}
	public String getNumConteneur() {
		return numConteneur;
	}
	public void setNumConteneur(String numConteneur) {
		this.numConteneur = numConteneur;
	}
	public String getTypeConteneur() {
		return typeConteneur;
	}
	public void setTypeConteneur(String typeConteneur) {
		this.typeConteneur = typeConteneur;
	}
	public String getRefBonsortie() {
		return refBonsortie;
	}
	public void setRefBonsortie(String refBonsortie) {
		this.refBonsortie = refBonsortie;
	}


	public List<DetailBonSortieSidonyaDto> getDetailBonSortieSidonyaDtos() {
		return detailBonSortieSidonyaDtos;
	}

	public void setDetailBonSortieSidonyaDtos(List<DetailBonSortieSidonyaDto> detailBonSortieSidonyaDtos) {
		this.detailBonSortieSidonyaDtos = detailBonSortieSidonyaDtos;
	}



	public String getTitreTransport() {
		return titreTransport;
	}

	public void setTitreTransport(String titreTransport) {
		this.titreTransport = titreTransport;
	}

	public boolean isOut() {
		return out;
	}

	public void setOut(boolean out) {
		this.out = out;
	}
}
