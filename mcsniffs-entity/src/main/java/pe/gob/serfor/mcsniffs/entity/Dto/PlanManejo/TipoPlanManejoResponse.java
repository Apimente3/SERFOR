package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import lombok.Data;

@Data
public class TipoPlanManejoResponse {
    private Integer idPlanManejo;
    private String descripcion;
    private Integer idTipoPlan;
    private Integer numeroCorrelativoAprobado;;
}
