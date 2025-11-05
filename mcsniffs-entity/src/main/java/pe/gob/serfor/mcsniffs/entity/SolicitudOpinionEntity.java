package pe.gob.serfor.mcsniffs.entity;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SolicitudOpinionEntity extends AuditoriaEntity implements Serializable {
    private Integer idSolOpinion;
    private Integer idPlanManejo;
    private String codSolicitud;
    private String subCodSolicitud;
    private String tipoDocumento;
    private String numDocumento;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Timestamp fechaDocumento;
    private String asunto;
    private String entidad;
    private String nombreEntidad;
    private String descripcion;

    private Integer idArchivo;
    private Integer idArchivoShape;
    private String descripcionTipoDocumento;

    private String estadoSolicitud;
    private String descripcionEstadoSolicitud;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")

    private Date fechaEmision;
    private String nombreDocumentoOficio;
    private Integer documentoOficio;
    private String nombreDocumentoRespuesta;
    private Integer documentoRespuesta;
    private String tipoDocGestion;
    private String tipoDocGestionTexto;
    private Integer nroDocGestion;

    private String tipoDocumentoGestion;
    private String numDocumentoGestion;
    

 
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")

    private Date fechaDocGestion;

    private boolean esFavorable;

    public String getNombreEntidad() {
        return nombreEntidad;
    }

    public void setNombreEntidad(String nombreEntidad) {
        this.nombreEntidad = nombreEntidad;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getEntidad() {
        return entidad;
    }

    public void setEntidad(String entidad) {
        this.entidad = entidad;
    }

    public Integer getIdSolOpinion() {
        return idSolOpinion;
    }

    public void setIdSolOpinion(Integer idSolOpinion) {
        this.idSolOpinion = idSolOpinion;
    }

    public Integer getIdPlanManejo() {
        return idPlanManejo;
    }

    public void setIdPlanManejo(Integer idPlanManejo) {
        this.idPlanManejo = idPlanManejo;
    }

    public String getCodSolicitud() {
        return codSolicitud;
    }

    public void setCodSolicitud(String codSolicitud) {
        this.codSolicitud = codSolicitud;
    }

    public String getSubCodSolicitud() {
        return subCodSolicitud;
    }

    public void setSubCodSolicitud(String subCodSolicitud) {
        this.subCodSolicitud = subCodSolicitud;
    }

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNumDocumento() {
        return numDocumento;
    }

    public void setNumDocumento(String numDocumento) {
        this.numDocumento = numDocumento;
    }

    public Timestamp getFechaDocumento() {
        return fechaDocumento;
    }

    public void setFechaDocumento(Timestamp fechaDocumento) {
        this.fechaDocumento = fechaDocumento;
    }

    public String getDescripcion() { return descripcion; }

    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Integer getIdArchivo() {
        return idArchivo;
    }

    public void setIdArchivo(Integer idArchivo) {
        this.idArchivo = idArchivo;
    }
 
    public Integer getIdArchivoShape() {
        return idArchivoShape;
    }

    public void setIdArchivoShape(Integer idArchivoShape) {
        this.idArchivoShape = idArchivoShape;
    }       

    public String getDescripcionTipoDocumento() {
        return descripcionTipoDocumento;
    }

    public void setDescripcionTipoDocumento(String descripcionTipoDocumento) {
        this.descripcionTipoDocumento = descripcionTipoDocumento;
    }

    public String getEstadoSolicitud(){ return estadoSolicitud; }

    public void setEstadoSolicitud(String estadoSolicitud){ this.estadoSolicitud = estadoSolicitud; }


    public String getDescripcionEstadoSolicitud() {
        return descripcionEstadoSolicitud;
    }

    public void setDescripcionEstadoSolicitud(String descripcionEstadoSolicitud) {
        this.descripcionEstadoSolicitud = descripcionEstadoSolicitud;
    }

    public Date getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(Date fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public String getNombreDocumentoOficio() {
        return nombreDocumentoOficio;
    }

    public void setNombreDocumentoOficio(String nombreDocumentoOficio) {
        this.nombreDocumentoOficio = nombreDocumentoOficio;
    }

    public Integer getDocumentoOficio() {
        return documentoOficio;
    }

    public void setDocumentoOficio(Integer documentoOficio) {
        this.documentoOficio = documentoOficio;
    }

    public String getNombreDocumentoRespuesta() {
        return nombreDocumentoRespuesta;
    }

    public void setNombreDocumentoRespuesta(String nombreDocumentoRespuesta) {
        this.nombreDocumentoRespuesta = nombreDocumentoRespuesta;
    }

    public Integer getDocumentoRespuesta() {
        return documentoRespuesta;
    }

    public void setDocumentoRespuesta(Integer documentoRespuesta) {
        this.documentoRespuesta = documentoRespuesta;
    }

    public String getTipoDocGestion() {
        return tipoDocGestion;
    }

    public void setTipoDocGestion(String tipoDocGestion) {
        this.tipoDocGestion = tipoDocGestion;
    }

    public String getTipoDocumentoGestion() {
        return tipoDocumentoGestion;
    }

    public void setTipoDocumentoGestion(String tipoDocumentoGestion) {
        this.tipoDocumentoGestion = tipoDocumentoGestion;
    }    

    public String getNumDocumentoGestion() {
        return numDocumentoGestion;
    }

    public void setNumDocumentoGestion(String numDocumentoGestion) {
        this.numDocumentoGestion = numDocumentoGestion;
    }       

    


    public String getTipoDocGestionTexto() {
        return tipoDocGestionTexto;
    }

    public void setTipoDocGestionTexto(String tipoDocGestionTexto) {
        this.tipoDocGestionTexto = tipoDocGestionTexto;
    }

    public Integer getNroDocGestion() {
        return nroDocGestion;
    }

    public void setNroDocGestion(Integer nroDocGestion) {
        this.nroDocGestion = nroDocGestion;
    }

    public Date getFechaDocGestion() {
        return fechaDocGestion;
    }

    public void setFechaDocGestion(Date fechaDocGestion) {
        this.fechaDocGestion = fechaDocGestion;
    }

    public boolean isEsFavorable() {
        return esFavorable;
    }

    public void setEsFavorable(boolean esFavorable) {
        this.esFavorable = esFavorable;
    }

    
}
