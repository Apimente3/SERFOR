package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;

import java.io.Serializable;

@Data
public class PlanManejoCompletarInformacionDto  extends AuditoriaEntity implements Serializable {
    private Integer idPlanManejoEstado;
    private String codigoProceso;
    private String codigo;
    private String descripcion;
    private String observacion;
    private String codigoEstado;
    private Integer idPlanManejo;
    private String descripcionCodigoEstado;
    private String descripcionCodigo;


}