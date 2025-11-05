package pe.gob.serfor.mcsniffs.entity.Parametro;

public class TransportistaDto {
    Integer transportistaId;
    String conductor;
    String licenciaNumero;
    String tipoDocumentoId;
    String rucNumero;
    String activo;
    String fecha;
    String empresaId;
    String mtcIsValid;
    String mtcValidated;
    String licenciaEstado;
    String licenciaExpedicion;
    String licenciaRevalidacion;
    String licenciaRestricciones;
    String createdDate;
    String createdBy;
    String modifyDate;
    String modifyBy;
    public Integer getTransportistaId() {
        return transportistaId;
    }

    public void setTransportistaId(Integer transportistaId) {
        this.transportistaId = transportistaId;
    }

    public String getConductor() {
        return conductor;
    }

    public void setConductor(String conductor) {
        this.conductor = conductor;
    }

    public String getLicenciaNumero() {
        return licenciaNumero;
    }

    public void setLicenciaNumero(String licenciaNumero) {
        this.licenciaNumero = licenciaNumero;
    }

    public String getTipoDocumentoId() {
        return tipoDocumentoId;
    }

    public void setTipoDocumentoId(String tipoDocumentoId) {
        this.tipoDocumentoId = tipoDocumentoId;
    }

    public String getRucNumero() {
        return rucNumero;
    }

    public void setRucNumero(String rucNumero) {
        this.rucNumero = rucNumero;
    }

    public String getActivo() {
        return activo;
    }

    public void setActivo(String activo) {
        this.activo = activo;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getEmpresaId() {
        return empresaId;
    }

    public void setEmpresaId(String empresaId) {
        this.empresaId = empresaId;
    }

    public String getMtcIsValid() {
        return mtcIsValid;
    }

    public void setMtcIsValid(String mtcIsValid) {
        this.mtcIsValid = mtcIsValid;
    }

    public String getMtcValidated() {
        return mtcValidated;
    }

    public void setMtcValidated(String mtcValidated) {
        this.mtcValidated = mtcValidated;
    }

    public String getLicenciaEstado() {
        return licenciaEstado;
    }

    public void setLicenciaEstado(String licenciaEstado) {
        this.licenciaEstado = licenciaEstado;
    }

    public String getLicenciaExpedicion() {
        return licenciaExpedicion;
    }

    public void setLicenciaExpedicion(String licenciaExpedicion) {
        this.licenciaExpedicion = licenciaExpedicion;
    }

    public String getLicenciaRevalidacion() {
        return licenciaRevalidacion;
    }

    public void setLicenciaRevalidacion(String licenciaRevalidacion) {
        this.licenciaRevalidacion = licenciaRevalidacion;
    }

    public String getLicenciaRestricciones() {
        return licenciaRestricciones;
    }

    public void setLicenciaRestricciones(String licenciaRestricciones) {
        this.licenciaRestricciones = licenciaRestricciones;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getModifyDate() {
        return modifyDate;
    }

    public void setModifyDate(String modifyDate) {
        this.modifyDate = modifyDate;
    }

    public String getModifyBy() {
        return modifyBy;
    }

    public void setModifyBy(String modifyBy) {
        this.modifyBy = modifyBy;
    }

    @Override
    public String toString() {
        return "TransportistaDto{" +
                "transportistaId=" + transportistaId +
                ", conductor='" + conductor + '\'' +
                ", licenciaNumero='" + licenciaNumero + '\'' +
                ", tipoDocumentoId='" + tipoDocumentoId + '\'' +
                ", rucNumero='" + rucNumero + '\'' +
                ", activo='" + activo + '\'' +
                ", fecha='" + fecha + '\'' +
                ", empresaId='" + empresaId + '\'' +
                ", mtcIsValid='" + mtcIsValid + '\'' +
                ", mtcValidated='" + mtcValidated + '\'' +
                ", licenciaEstado='" + licenciaEstado + '\'' +
                ", licenciaExpedicion='" + licenciaExpedicion + '\'' +
                ", licenciaRevalidacion='" + licenciaRevalidacion + '\'' +
                ", licenciaRestricciones='" + licenciaRestricciones + '\'' +
                ", createdDate='" + createdDate + '\'' +
                ", createdBy='" + createdBy + '\'' +
                ", modifyDate='" + modifyDate + '\'' +
                ", modifyBy='" + modifyBy + '\'' +
                '}';
    }
}
