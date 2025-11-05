package pe.gob.serfor.mcsniffs.entity.Parametro;

import com.fasterxml.jackson.annotation.JsonFormat;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueDetalleActividadEntity;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

public class EvaluacionResultadoDetalleDto extends AuditoriaEntity implements Serializable {
    /*CABECERA*/
    private Integer idEvalResultado;
    private Integer idPlanManejo;
    private String codResultado;
    private String subCodResultado;
    private String descripcionCab;
    private String codInforme;

    /*DETALLE*/
    private Integer idEvalResultadoDet;
    private String codResultadoDet;
    private String tipoArchivo;
    private String tipoDocumento;
    private String nuDocumento;
    private String nombreFirmante;
    private String paternoFirmante;
    private String maternoFirmante;
    private String cargoFirmante;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Timestamp fechaNotificacion;
    private String asunto;
    private String perfil;
    private String observacion;
    private String detalle;
    private String descripcion;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Timestamp fechaResolucion;
    private Integer nuDocumentoFirmante;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaConsentimiento;
    private Integer duracion;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaInicio;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaFin;
    private Integer idArchivo;
    private List<EvaluacionResultadoCauDto> listaEvaluacionResultadoCauDtos;
    private String txDocumento;
    public Date getFechaConsentimiento() {
        return fechaConsentimiento;
    }

    public void setFechaConsentimiento(Date fechaConsentimiento) {
        this.fechaConsentimiento = fechaConsentimiento;
    }

    public String getCodInforme() {
        return codInforme;
    }

    public void setCodInforme(String codInforme) {
        this.codInforme = codInforme;
    }

    public Timestamp getFechaResolucion() {
        return fechaResolucion;
    }

    public void setFechaResolucion(Timestamp fechaResolucion) {
        this.fechaResolucion = fechaResolucion;
    }

    public Integer getNuDocumentoFirmante() {
        return nuDocumentoFirmante;
    }

    public void setNuDocumentoFirmante(Integer nuDocumentoFirmante) {
        this.nuDocumentoFirmante = nuDocumentoFirmante;
    }

    public Integer getIdEvalResultado() {
        return idEvalResultado;
    }

    public void setIdEvalResultado(Integer idEvalResultado) {
        this.idEvalResultado = idEvalResultado;
    }

    public Integer getIdPlanManejo() {
        return idPlanManejo;
    }

    public void setIdPlanManejo(Integer idPlanManejo) {
        this.idPlanManejo = idPlanManejo;
    }

    public String getCodResultado() {
        return codResultado;
    }

    public void setCodResultado(String codResultado) {
        this.codResultado = codResultado;
    }

    public String getSubCodResultado() {
        return subCodResultado;
    }

    public void setSubCodResultado(String subCodResultado) {
        this.subCodResultado = subCodResultado;
    }

    public String getDescripcionCab() {
        return descripcionCab;
    }

    public void setDescripcionCab(String descripcionCab) {
        this.descripcionCab = descripcionCab;
    }

    public Integer getIdEvalResultadoDet() {
        return idEvalResultadoDet;
    }

    public void setIdEvalResultadoDet(Integer idEvalResultadoDet) {
        this.idEvalResultadoDet = idEvalResultadoDet;
    }

    public String getCodResultadoDet() {
        return codResultadoDet;
    }

    public void setCodResultadoDet(String codResultadoDet) {
        this.codResultadoDet = codResultadoDet;
    }



    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNuDocumento() {
        return nuDocumento;
    }

    public void setNuDocumento(String nuDocumento) {
        this.nuDocumento = nuDocumento;
    }

    public String getNombreFirmante() {
        return nombreFirmante;
    }

    public void setNombreFirmante(String nombreFirmante) {
        this.nombreFirmante = nombreFirmante;
    }

    public String getPaternoFirmante() {
        return paternoFirmante;
    }

    public void setPaternoFirmante(String paternoFirmante) {
        this.paternoFirmante = paternoFirmante;
    }

    public String getMaternoFirmante() {
        return maternoFirmante;
    }

    public void setMaternoFirmante(String maternoFirmante) {
        this.maternoFirmante = maternoFirmante;
    }

    public String getCargoFirmante() {
        return cargoFirmante;
    }

    public void setCargoFirmante(String cargoFirmante) {
        this.cargoFirmante = cargoFirmante;
    }

    public Timestamp getFechaNotificacion() {
        return fechaNotificacion;
    }

    public void setFechaNotificacion(Timestamp fechaNotificacion) {
        this.fechaNotificacion = fechaNotificacion;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getPerfil() {
        return perfil;
    }

    public void setPerfil(String perfil) {
        this.perfil = perfil;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTipoArchivo() {
        return tipoArchivo;
    }

    public void setTipoArchivo(String tipoArchivo) {
        this.tipoArchivo = tipoArchivo;
    }
    public Integer getDuracion() {
        return duracion;
    }

    public void setDuracion(Integer duracion) {
        this.duracion = duracion;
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
    public List<EvaluacionResultadoCauDto> getListaEvaluacionResultadoCauDtos() {
        return listaEvaluacionResultadoCauDtos;
    }

    public void setListaEvaluacionResultadoCauDtos(List<EvaluacionResultadoCauDto> listaEvaluacionResultadoCauDtos) {
        this.listaEvaluacionResultadoCauDtos = listaEvaluacionResultadoCauDtos;
    }
    public void setIdArchivo(Integer valor) {
    	this.idArchivo = valor;
    }
    public Integer getIdArchivo() {
    	return this.idArchivo;
    }
    
    public String getTxDocumento() {
        return txDocumento;
    }

    public void setTxDocumento(String txDocumento) {
        this.txDocumento = txDocumento;
    }
}
