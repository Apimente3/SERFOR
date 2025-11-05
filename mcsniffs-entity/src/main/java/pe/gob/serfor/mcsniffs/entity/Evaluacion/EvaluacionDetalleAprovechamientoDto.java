package pe.gob.serfor.mcsniffs.entity.Evaluacion;

import java.io.Serializable;

import lombok.Data;

@Data
public class EvaluacionDetalleAprovechamientoDto implements Serializable {
    private Integer idEvaluacionDetalle;
    private Integer idEvaluacion;
    private String codigoEvaluacion;
    private String nombreRequisito;
    private String conforme;
    private String descripcionConforme;
    private String observacion;
    private Integer idUsuarioRegistro;
}
