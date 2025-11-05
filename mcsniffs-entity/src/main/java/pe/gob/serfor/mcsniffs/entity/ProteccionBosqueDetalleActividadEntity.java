package pe.gob.serfor.mcsniffs.entity;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class ProteccionBosqueDetalleActividadEntity  {

    private Integer idProBosqueActividad;
    private Integer idProBosqueDet;
    private String codigo;
    private String descripcion;
    private boolean accion;

}
