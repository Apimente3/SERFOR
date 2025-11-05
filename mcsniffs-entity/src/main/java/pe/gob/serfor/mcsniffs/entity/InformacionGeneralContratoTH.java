package pe.gob.serfor.mcsniffs.entity;

import lombok.Data;

@Data
public class InformacionGeneralContratoTH {
    private Integer idContrato;
    private String tipoPlanManejo;
    private String tipoCensoForestal;

    public Integer getIdContrato() {
        return idContrato;
    }

    public InformacionGeneralContratoTH setIdContrato(Integer idContrato) {
        this.idContrato = idContrato;
        return this;
    }

    public String getTipoPlanManejo() {
        return tipoPlanManejo;
    }

    public InformacionGeneralContratoTH setTipoPlanManejo(String tipoPlanManejo) {
        this.tipoPlanManejo = tipoPlanManejo;
        return this;
    }

    public String getTipoCensoForestal() {
        return tipoCensoForestal;
    }

    public InformacionGeneralContratoTH setTipoCensoForestal(String tipoCensoForestal) {
        this.tipoCensoForestal = tipoCensoForestal;
        return this;
    }
}
