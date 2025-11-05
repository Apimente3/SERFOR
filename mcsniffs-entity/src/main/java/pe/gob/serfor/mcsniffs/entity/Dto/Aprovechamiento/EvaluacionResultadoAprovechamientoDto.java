package pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento;

import java.io.Serializable;
import java.util.List;

import lombok.Data;


@Data
public class EvaluacionResultadoAprovechamientoDto implements Serializable {
    private Integer idEvaluacionResultado;
    private Integer idPlanManejo;
    private String codigoEvaluacion;
    private Integer idUsuario;

    private List<EvaluacionResultadoDetalleAprovechamientoDto> detalle;
}
