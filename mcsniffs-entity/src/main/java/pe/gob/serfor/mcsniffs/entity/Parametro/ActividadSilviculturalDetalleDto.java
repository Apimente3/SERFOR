package pe.gob.serfor.mcsniffs.entity.Parametro;

import java.io.Serializable;

import lombok.Data;
import lombok.Getter;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;
import lombok.Setter;

@Data
@Getter
@Setter
public class ActividadSilviculturalDetalleDto extends AuditoriaEntity implements Serializable {
    private Integer idPlanManejo;
    private Integer idActividadSilvicultural;
    private Integer idActSilvicultural;
    private String codActividad;
    private String actividad;
    private String monitoreo;
    private String anexo;
    private String descripcion;
    private String observacion;
    private Integer idActividadSilviculturalDet;
    private String idTipo;
    private String idTipoTratamiento;
    private String tipoTratamiento;
    private Boolean accion;
    private String descripcionDetalle;
    private String tratamiento;
    private String justificacion;
    private Boolean accionSilvicultural;
    private String insumo;
    private String personal;
    private String detalle;
    private String equipo;
    private String observacionDetalle;
     
}
