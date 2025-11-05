package pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class EvaluacionResultadoDetalleAprovechamientoDto implements Serializable {
    private Integer idEvaluacionResultadoDetalle;
    private Integer idEvaluacionResultado;
    private String detalle;
    private String tipoDocumento;
    private String numeroDocumento;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaResolucion;
    
    private String asunto;
    private Integer idArchivo;
    private Integer idArchivoEvidencia;
    private String descripcion;
    private String observacion;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaInicio;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaFin;

    private Integer idUsuario;

}   
