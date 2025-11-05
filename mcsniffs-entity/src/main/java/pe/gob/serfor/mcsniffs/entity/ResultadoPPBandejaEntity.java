package pe.gob.serfor.mcsniffs.entity;
import java.math.BigDecimal;
import java.io.Serializable;
import java.util.Date;

public class ResultadoPPBandejaEntity implements Serializable {
    private Integer idProcesoOferta;
    private Integer idProcesoPostulacion;
    private Integer idUsuarioPostulacion;
    private String nombreUsuarioPostulacion;
    private Integer idStatusProcesoPostulacion;
    private String nombreStatusProcesoPostulacion;
    private Date fechaPostulacion;
    private BigDecimal notaTotal;
    private Boolean ganador;
    private Integer idResultadoPP;
    private String representanteLegal;
    private Integer idResolucion;

    public String getRepresentanteLegal() {
        return representanteLegal;
    }

    public void setRepresentanteLegal(String representanteLegal) {
        this.representanteLegal = representanteLegal;
    }

    public Integer getIdResultadoPP() {
        return idResultadoPP;
    }

    public void setIdResultadoPP(Integer idResultadoPP) {
        this.idResultadoPP = idResultadoPP;
    }

    public Integer getIdProcesoOferta() {
        return idProcesoOferta;
    }

    public void setIdProcesoOferta(Integer idProcesoOferta) {
        this.idProcesoOferta = idProcesoOferta;
    }

    public Integer getIdProcesoPostulacion() {
        return idProcesoPostulacion;
    }

    public void setIdProcesoPostulacion(Integer idProcesoPostulacion) {
        this.idProcesoPostulacion = idProcesoPostulacion;
    }

    public Integer getIdUsuarioPostulacion() {
        return idUsuarioPostulacion;
    }

    public void setIdUsuarioPostulacion(Integer idUsuarioPostulacion) {
        this.idUsuarioPostulacion = idUsuarioPostulacion;
    }

    public String getNombreUsuarioPostulacion() {
        return nombreUsuarioPostulacion;
    }

    public void setNombreUsuarioPostulacion(String nombreUsuarioPostulacion) {
        this.nombreUsuarioPostulacion = nombreUsuarioPostulacion;
    }

    public Integer getIdStatusProcesoPostulacion() {
        return idStatusProcesoPostulacion;
    }

    public void setIdStatusProcesoPostulacion(Integer idStatusProcesoPostulacion) {
        this.idStatusProcesoPostulacion = idStatusProcesoPostulacion;
    }

    public String getNombreStatusProcesoPostulacion() {
        return nombreStatusProcesoPostulacion;
    }

    public void setNombreStatusProcesoPostulacion(String nombreStatusProcesoPostulacion) {
        this.nombreStatusProcesoPostulacion = nombreStatusProcesoPostulacion;
    }

    public Date getFechaPostulacion() {
        return fechaPostulacion;
    }

    public void setFechaPostulacion(Date fechaPostulacion) {
        this.fechaPostulacion = fechaPostulacion;
    }

 

    public Boolean getGanador() {
        return ganador;
    }

    public void setGanador(Boolean ganador) {
        this.ganador = ganador;
    }

    public BigDecimal getNotaTotal() {
        return notaTotal;
    }

    public void setNotaTotal(BigDecimal notaTotal) {
        this.notaTotal = notaTotal;
    }
    

    /**
     * @return Boolean return the ganador
     */
    public Boolean isGanador() {
        return ganador;
    }

    /**
     * @return Integer return the idResolucion
     */
    public Integer getIdResolucion() {
        return idResolucion;
    }

    /**
     * @param idResolucion the idResolucion to set
     */
    public void setIdResolucion(Integer idResolucion) {
        this.idResolucion = idResolucion;
    }

}
