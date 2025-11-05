package pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento;

import lombok.Data;

@Data
public class EvaluacionCondicionDto {
    private Integer idEvaluacion ;
    private Integer idEvaluacionCondicion;
    private Integer idPlanManejo;
    private String codigoCondicion;
    private String condicion;
    private String cumple;
    private String descripcion;
    private String observacion;
    private String conforme;
    private Integer idUsuario;
}
