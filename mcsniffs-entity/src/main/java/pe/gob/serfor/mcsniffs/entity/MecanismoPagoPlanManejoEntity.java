package pe.gob.serfor.mcsniffs.entity;

import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;

@Getter
@Setter
public class MecanismoPagoPlanManejoEntity extends AuditoriaEntity implements Serializable {
    private Integer idMecanismoPagoPlanManejo;
    private Integer idMecanismoPago;
    private Integer idPlanManejo;
    private String perfil;
    private String observacion;
    private String detalle;
    private String descripcion;

}
