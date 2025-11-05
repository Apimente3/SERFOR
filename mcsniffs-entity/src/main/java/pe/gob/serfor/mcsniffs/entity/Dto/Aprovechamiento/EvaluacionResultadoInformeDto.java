package pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento;

import java.util.Date;

import lombok.Data;

@Data
public class EvaluacionResultadoInformeDto {

    private Integer idPlanManejo;
    private String codigoProceso;
    private String numeroInforme;
    private String fechaInforme;
    private String asunto;
    private String detalle;
    private String descripcion;
    private Date fechaInicio;
    private Date fechaFin;
    private String nombreElaborador;
    private String lugar;
}
