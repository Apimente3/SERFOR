package pe.gob.serfor.mcsniffs.dto.planmanejoaprobado;

import java.io.Serializable;
import java.util.List;


import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;
import pe.gob.serfor.mcsniffs.entity.PlanManejoContratoEntity;

@Data
public class PlanManejoAprobadoRequest extends AuditoriaEntity implements Serializable{
    private Integer idPlanManejo;
    private Integer idPlanManejoPadre;
    private String descripcion;
    private Integer idTipoProceso;
    private Integer idTipoPlan;
    private List<PlanManejoContratoEntity> listaPlanManejoContrato;
    private String tipoClasePlan;
    private String codigoEstado;

}
