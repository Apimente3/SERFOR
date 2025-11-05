package pe.gob.serfor.mcsniffs.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoArchivo.PlanManejoArchivoDto;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class RegenteEntity extends AuditoriaEntity implements Serializable {
    private Integer idSolicitudPermiso;
    private Integer idPlanManejoRegente;
    private String codigoProceso;
    private String codigoTipoRegente;
    private String nombres;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String apellidos;
    private String numeroDocumento;
    private String domicilioLegal;
    private String estadoRegente;
    private String numeroLicencia;
    private String periodo;
    private String contratoSuscrito;
    private String certificadoHabilitacion;
    private String numeroInscripcion;
    private String adjuntoContrato;
    private String adjuntoCertificado;
    private Integer idPlanManejo;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaIniContrato;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaFinContrato;
    private String descripcion;
    private String detalle;
    private String observacion;

    private List<PlanManejoArchivoDto> archivos;
    
    private Integer idRegente;

    public List<PlanManejoArchivoDto> getArchivos() {
        return archivos;
    }

    public void setArchivos(List<PlanManejoArchivoDto> archivos) {
        this.archivos = archivos;
    }
    
    public Integer getIdPlanManejoRegente() {
        return idPlanManejoRegente;
    }
    public void setIdPlanManejoRegente(Integer idPlanManejoRegente) {
        this.idPlanManejoRegente = idPlanManejoRegente;
    }
    public String getCodigoProceso() {
        return codigoProceso;
    }
    public void setCodigoProceso(String codigoProceso) {
        this.codigoProceso = codigoProceso;
    }
    public String getCodigoTipoRegente() {
        return codigoTipoRegente;
    }
    public void setCodigoTipoRegente(String codigoTipoRegente) {
        this.codigoTipoRegente = codigoTipoRegente;
    }
    public String getNombres() {
        return nombres;
    }
    public void setNombres(String nombres) {
        this.nombres = nombres;
    }
    public String getApellidos() {
        return apellidos;
    }
    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }
    public String getNumeroDocumento() {
        return numeroDocumento;
    }
    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }
    public String getDomicilioLegal() {
        return domicilioLegal;
    }
    public void setDomicilioLegal(String domicilioLegal) {
        this.domicilioLegal = domicilioLegal;
    }
    public String getEstadoRegente() {
        return estadoRegente;
    }
    public void setEstadoRegente(String estadoRegente) {
        this.estadoRegente = estadoRegente;
    }
    public String getNumeroLicencia() {
        return numeroLicencia;
    }
    public void setNumeroLicencia(String numeroLicencia) {
        this.numeroLicencia = numeroLicencia;
    }
    public String getPeriodo() {
        return periodo;
    }
    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }
    public String getContratoSuscrito() {
        return contratoSuscrito;
    }
    public void setContratoSuscrito(String contratoSuscrito) {
        this.contratoSuscrito = contratoSuscrito;
    }
    public String getCertificadoHabilitacion() {
        return certificadoHabilitacion;
    }
    public void setCertificadoHabilitacion(String certificadoHabilitacion) {
        this.certificadoHabilitacion = certificadoHabilitacion;
    }
    public String getNumeroInscripcion() {
        return numeroInscripcion;
    }
    public void setNumeroInscripcion(String numeroInscripcion) {
        this.numeroInscripcion = numeroInscripcion;
    }
    public String getAdjuntoContrato() {
        return adjuntoContrato;
    }
    public void setAdjuntoContrato(String adjuntoContrato) {
        this.adjuntoContrato = adjuntoContrato;
    }
    public String getAdjuntoCertificado() {
        return adjuntoCertificado;
    }
    public void setAdjuntoCertificado(String adjuntoCertificado) {
        this.adjuntoCertificado = adjuntoCertificado;
    }
    public Integer getIdPlanManejo() {
        return idPlanManejo;
    }
    public void setIdPlanManejo(Integer idPlanManejo) {
        this.idPlanManejo = idPlanManejo;
    }

    public Date getFechaIniContrato() { return fechaIniContrato; }
    public void setFechaIniContrato(Date fechaIniContrato) { this.fechaIniContrato = fechaIniContrato; }
    public Date getFechaFinContrato() { return fechaFinContrato; }
    public void setFechaFinContrato(Date fechaFinContrato) { this.fechaFinContrato = fechaFinContrato; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
    
    public Integer getIdRegente() {
    	return this.idRegente;
    }
    public void setIdRegente(Integer valor) {
    	this.idRegente = valor;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }

    public Integer getIdSolicitudPermiso() {
        return idSolicitudPermiso;
    }

    public void setIdSolicitudPermiso(Integer idSolicitudPermiso) {
        this.idSolicitudPermiso = idSolicitudPermiso;
    }

    
}
