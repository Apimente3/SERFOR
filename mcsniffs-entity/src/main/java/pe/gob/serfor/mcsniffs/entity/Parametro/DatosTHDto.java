package pe.gob.serfor.mcsniffs.entity.Parametro;

import java.util.Date;
import java.util.List;

import pe.gob.serfor.mcsniffs.entity.ParametroValorEntity;

public class DatosTHDto {
    private String area;
    private String areaParcela;
    private Date fechaInicio;
    private Date fechaFin;

    private Integer idTituloHabilitante;
    private List<ParametroValorEntity> listaTipoBosque;
    private List<ParametroValorEntity> listaParcelasMuestreo;
   // private EspecieNombreDto listaEspecies;
    private List<PoligonosDto> listaPoligonos;

    private List<ParametroValorEntity> listaPlanManejoQuinquenal;

    private List<ParametroValorEntity> listaPlanManejoParcelaCorta;
    private List<ParametroValorEntity> listaPlanManejoFrenteCorta;

    public String getArea() {
        return area;
    }
    public List<ParametroValorEntity> getListaTipoBosque() {
        return listaTipoBosque;
    }
    public List<ParametroValorEntity> getlistaParcelasMuestreo() {
        return listaParcelasMuestreo;
    }
    public void setListaTipoBosque(List<ParametroValorEntity> listaTipoBosque) {
        this.listaTipoBosque = listaTipoBosque;
    }
    public void setListaParcelasMuestreo(List<ParametroValorEntity> listaParcelasMuestreo) {
        this.listaParcelasMuestreo = listaParcelasMuestreo;
    }
    public Date getFechaFin() {
        return fechaFin;
    }
    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }
    public Date getFechaInicio() {
        return fechaInicio;
    }
    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }
    public String getAreaParcela() {
        return areaParcela;
    }
    public void setAreaParcela(String areaParcela) {
        this.areaParcela = areaParcela;
    }
    public void setArea(String area) {
        this.area = area;
    }
    public List<PoligonosDto> getListaPoligonos() {
        return listaPoligonos;
    }

    public void setListaPoligonos(List<PoligonosDto> listaPoligonos) {
        this.listaPoligonos = listaPoligonos;
    }

    public Integer getIdTituloHabilitante() {
        return idTituloHabilitante;
    }

    public void setIdTituloHabilitante(Integer idTituloHabilitante) {
        this.idTituloHabilitante = idTituloHabilitante;
    }

  public List<ParametroValorEntity> getListaPlanManejoQuinquenal() {
    return listaPlanManejoQuinquenal;
  }

  public void setListaPlanManejoQuinquenal(List<ParametroValorEntity> listaPlanManejoQuinquenal) {
    this.listaPlanManejoQuinquenal = listaPlanManejoQuinquenal;
  }

  public List<ParametroValorEntity> getListaPlanManejoParcelaCorta() {
    return listaPlanManejoParcelaCorta;
  }

  public void setListaPlanManejoParcelaCorta(List<ParametroValorEntity> listaPlanManejoParcelaCorta) {
    this.listaPlanManejoParcelaCorta = listaPlanManejoParcelaCorta;
  }

  public List<ParametroValorEntity> getListaPlanManejoFrenteCorta() {
    return listaPlanManejoFrenteCorta;
  }

  public void setListaPlanManejoFrenteCorta(List<ParametroValorEntity> listaPlanManejoFrenteCorta) {
    this.listaPlanManejoFrenteCorta = listaPlanManejoFrenteCorta;
  }
}
