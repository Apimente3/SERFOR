package pe.gob.serfor.mcsniffs.entity;
import java.io.Serializable;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class ActividadSilviculturalDetalleEntity extends AuditoriaEntity implements Serializable {
    private Integer idActividadSilviculturalDet;
    private String idTipo;
    private String idTipoTratamiento;
    private String tipoTratamiento;
    private Boolean accion;
    private String descripcionDetalle;
    private String tratamiento;
    private String justificacion;

    private String actividad;
    private String equipo;
    private String insumo;
    private String personal;
    private String observacionDetalle;
    private String detalle;

    private Integer idActSilvicultural;
    private Boolean accionSilvicultural;

}
