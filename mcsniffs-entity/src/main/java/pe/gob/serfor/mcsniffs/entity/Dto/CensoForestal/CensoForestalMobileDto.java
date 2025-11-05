package pe.gob.serfor.mcsniffs.entity.Dto.CensoForestal;

import pe.gob.serfor.mcsniffs.entity.BloqueQuinquenalMuestreoEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Contrato.ContratoGeometriaDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.PoligonosDto;
import pe.gob.serfor.mcsniffs.entity.ParametroValorEntity;
import pe.gob.serfor.mcsniffs.entity.PlanManejoGeometriaEntity;

import java.util.Date;
import java.util.List;

public class CensoForestalMobileDto {

    private String area;
    private String areaParcela;
    private Date fechaInicio;
    private Date fechaFin;
    private List<ParametroValorEntity> listaPoligonosPC;
    private List<ParametroValorEntity> listaPoligonosFC;

    private List<PoligonosDto> listaPoligonos;


    public List<ParametroValorEntity> getListaPoligonosPC() {
        return listaPoligonosPC;
    }

    public void setListaPoligonosPC(List<ParametroValorEntity> listaPoligonosPC) {
        this.listaPoligonosPC = listaPoligonosPC;
    }

    public List<ParametroValorEntity> getListaPoligonosFC() {
        return listaPoligonosFC;
    }

    public void setListaPoligonosFC(List<ParametroValorEntity> listaPoligonosFC) {
        this.listaPoligonosFC = listaPoligonosFC;
    }



    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getAreaParcela() {
        return areaParcela;
    }

    public void setAreaParcela(String areaParcela) {
        this.areaParcela = areaParcela;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public List<PoligonosDto> getListaPoligonos() {
        return listaPoligonos;
    }

    public void setListaPoligonos(List<PoligonosDto> listaPoligonos) {
        this.listaPoligonos = listaPoligonos;
    }
}
