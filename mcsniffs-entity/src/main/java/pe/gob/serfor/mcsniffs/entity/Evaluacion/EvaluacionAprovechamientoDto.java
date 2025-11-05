package pe.gob.serfor.mcsniffs.entity.Evaluacion;

import java.sql.Timestamp;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;

@Data
public class EvaluacionAprovechamientoDto extends AuditoriaEntity {

private Integer idEvaluacion;
private Integer idPlanManejo;
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
private Timestamp fechaInicio;
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
private Timestamp fechaFin;

private List<EvaluacionDetalleAprovechamientoDto> detalle;
}