package schedule_parc.dto;

import schedule_parc.domain.ConteneurAffectation;

public class DetailAffectationConteneurDto {
	private String uuid;
	private String numeroConteneur;
	 private String numero;
	 private String typeConteneur;
	 private String refBonsortie;
	 private int poidNet;
	 private String typecolis;
	 private String naturecolis;
	 private String refmanifeste;
	 private Boolean status;
	 private String conteneuraffictationUuid;
	private String mark_1;
	private String mark_2;
	private String titreTransport;
	private boolean old_selected;
	private boolean selected;
	public String getUuid() {
		return uuid;
	}
	public void setUuid(String uuid) {
		this.uuid = uuid;
	}
	public String getNumeroConteneur() {
		return numeroConteneur;
	}
	public void setNumeroConteneur(String numeroConteneur) {
		this.numeroConteneur = numeroConteneur;
	}
	public String getNumero() {
		return numero;
	}
	public void setNumero(String numero) {
		this.numero = numero;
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
	public int getPoidNet() {
		return poidNet;
	}
	public void setPoidNet(int poidNet) {
		this.poidNet = poidNet;
	}
	public String getTypecolis() {
		return typecolis;
	}
	public void setTypecolis(String typecolis) {
		this.typecolis = typecolis;
	}
	public String getNaturecolis() {
		return naturecolis;
	}
	public void setNaturecolis(String naturecolis) {
		this.naturecolis = naturecolis;
	}
	public String getRefmanifeste() {
		return refmanifeste;
	}
	public void setRefmanifeste(String refmanifeste) {
		this.refmanifeste = refmanifeste;
	}
	public Boolean getStatus() {
		return status;
	}
	public void setStatus(Boolean status) {
		this.status = status;
	}
	public String getConteneuraffictationUuid() {
		return conteneuraffictationUuid;
	}
	public void setConteneuraffictationUuid(String conteneuraffictationUuid) {
		this.conteneuraffictationUuid = conteneuraffictationUuid;
	}

	public String getMark_1() {
		return mark_1;
	}

	public void setMark_1(String mark_1) {
		this.mark_1 = mark_1;
	}

	public String getMark_2() {
		return mark_2;
	}

	public void setMark_2(String mark_2) {
		this.mark_2 = mark_2;
	}

	public String getTitreTransport() {
		return titreTransport;
	}

	public void setTitreTransport(String titreTransport) {
		this.titreTransport = titreTransport;
	}

	public boolean isOld_selected() {
		return old_selected;
	}

	public void setOld_selected(boolean old_selected) {
		this.old_selected = old_selected;
	}

	public boolean isSelected() {
		return selected;
	}

	public void setSelected(boolean selected) {
		this.selected = selected;
	}
}
