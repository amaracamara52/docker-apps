package schedule_parc.dto.sydonia;

public class DetailBonDeSortieDto {

    private int article;
    private String mark_1;
    private String mark_2;
    private double nbreColis;
    private String typeColis;
    private String natureColis;
    private double poids;
    private String numeroConteneur;
    private String refManifest;
    private String titre;

    public int getArticle() {
        return article;
    }

    public void setArticle(int article) {
        this.article = article;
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

    public double getNbreColis() {
        return nbreColis;
    }

    public void setNbreColis(double nbreColis) {
        this.nbreColis = nbreColis;
    }

    public String getTypeColis() {
        return typeColis;
    }

    public void setTypeColis(String typeColis) {
        this.typeColis = typeColis;
    }

    public String getNatureColis() {
        return natureColis;
    }

    public void setNatureColis(String natureColis) {
        this.natureColis = natureColis;
    }

    public double getPoids() {
        return poids;
    }

    public void setPoids(double poids) {
        this.poids = poids;
    }

    public String getNumeroConteneur() {
        return numeroConteneur;
    }

    public void setNumeroConteneur(String numeroConteneur) {
        this.numeroConteneur = numeroConteneur;
    }

    public String getRefManifest() {
        return refManifest;
    }

    public void setRefManifest(String refManifest) {
        this.refManifest = refManifest;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }
}
