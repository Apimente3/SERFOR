package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.util.Arrays;
// import org.springframework.web.multipart.MultipartFile;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class ArchivoEntity extends AuditoriaEntity implements Serializable {
    private Integer idArchivo;
    private String ruta;
    private String nombre;
    private String nombreGenerado;
    private String descripcionArchivo;
    private String extension;
    private String tipoDocumento;
    private byte[] file;
    private String contenType;

    private Integer idPlanManejo;

    public Integer getIdPlanManejo() {
        return idPlanManejo;
    }

    public void setIdPlanManejo(Integer idPlanManejo) {
        this.idPlanManejo = idPlanManejo;
    }

    public Integer getIdArchivo() {
        return idArchivo;
    }

    public void setIdArchivo(Integer idArchivo) {
        this.idArchivo = idArchivo;
    }

    public String getRuta() {
        return ruta;
    }

    public void setRuta(String ruta) {
        this.ruta = ruta;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNombreGenerado() {
        return nombreGenerado;
    }

    public void setNombreGenerado(String nombreGenerado) {
        this.nombreGenerado = nombreGenerado;
    }

    public String getDescripcionArchivo() {
        return descripcionArchivo;
    }

    public void setDescripcionArchivo(String descripcionArchivo) {
        this.descripcionArchivo = descripcionArchivo;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public byte[] getFile() {
        return file;
    }

    public void setFile(byte[] file) {
        this.file = file;
    }

    public String getContenType() {
        return contenType;
    }

    public void setContenType(String contenType) {
        this.contenType = contenType;
    }

    @Override
    public String toString() {
        return "ArchivoEntity{" +
                "idArchivo=" + idArchivo +
                ", ruta='" + ruta + '\'' +
                ", nombre='" + nombre + '\'' +
                ", nombreGenerado='" + nombreGenerado + '\'' +
                ", descripcionArchivo='" + descripcionArchivo + '\'' +
                ", extension='" + extension + '\'' +
                ", tipoDocumento='" + tipoDocumento + '\'' +
                ", file=" + Arrays.toString(file) +
                ", contenType='" + contenType + '\'' +
                ", idPlanManejo=" + idPlanManejo +
                '}';
    }
}
