package pe.gob.serfor.mcsniffs.entity;

public class BloqueQuinquenalMuestreoEntity {
    private Integer idBloque;
    private String desBloque;
    private Integer idUM;
    private String desUM;

    public BloqueQuinquenalMuestreoEntity() {

    }

    public BloqueQuinquenalMuestreoEntity(Integer idBloque, String desBloque, Integer idUM, String desUM) {
        this.idBloque = idBloque;
        this.desBloque = desBloque;
        this.idUM = idUM;
        this.desUM = desUM;
    }

    public Integer getIdQBloque() {
        return idBloque;
    }

    public void setIdBloque(Integer idBloque) {
        this.idBloque = idBloque;
    }

    public String getDesBloque() {
        return desBloque;
    }

    public void setDesBloque(String desBloque) {
        this.desBloque = desBloque;
    }

    public Integer getIdUM() {
        return idUM;
    }

    public void setIdUM(Integer idUM) {
        this.idUM = idUM;
    }

    public String getDesUM() {
        return desUM;
    }

    public void setDesUM(String desUM) {
        this.desUM = desUM;
    }
}
