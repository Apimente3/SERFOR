package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;

public class ProcesoOfertaRequestEntity extends AuditoriaEntity implements Serializable {
    private Integer IdProcesoOferta;
    private Integer IdTipoProceso;
    private String IdStatusProceso;
    private Boolean Agrupada;
    private Integer idUsuarioConsulta;

    private Integer  IdUsuario;
    private String Autoridad;
    private String NroProceso;
    private String perfil;

    public String getNroProceso() {
        return NroProceso;
    }

    public void setNroProceso(String nroProceso) {
        NroProceso = nroProceso;
    }

    public String getAutoridad() {
        return Autoridad;
    }

    public void setAutoridad(String autoridad) {
        Autoridad = autoridad;
    }

    public Integer getIdUsuarioConsulta() {
        return idUsuarioConsulta;
    }

    public void setIdUsuarioConsulta(Integer idUsuarioConsulta) {
        this.idUsuarioConsulta = idUsuarioConsulta;
    }

    public Integer getIdProcesoOferta() {
        return IdProcesoOferta;
    }

    public void setIdProcesoOferta(Integer idProcesoOferta) {
        IdProcesoOferta = idProcesoOferta;
    }

    public Integer getIdTipoProceso() {
        return IdTipoProceso;
    }

    public void setIdTipoProceso(Integer idTipoProceso) {
        IdTipoProceso = idTipoProceso;
    }

    public String getIdStatusProceso() {
        return IdStatusProceso;
    }

    public void setIdStatusProceso(String idStatusProceso) {
        IdStatusProceso = idStatusProceso;
    }

    public Boolean getAgrupada() {
        return Agrupada;
    }

    public void setAgrupada(Boolean agrupada) {
        Agrupada = agrupada;
    }

    public Integer getIdUsuario() {
        return IdUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        IdUsuario = idUsuario;
    }

    public String getPerfil() {
        return perfil;
    }

    public void setPerfil(String perfil) {
        this.perfil = perfil;
    }

}
