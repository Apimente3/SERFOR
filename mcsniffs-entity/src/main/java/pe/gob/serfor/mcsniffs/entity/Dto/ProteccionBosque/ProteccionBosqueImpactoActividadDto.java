package pe.gob.serfor.mcsniffs.entity.Dto.ProteccionBosque;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class ProteccionBosqueImpactoActividadDto {
        private Integer idProBosqueActividad;
        private Integer idImpacto;
        private String codigo;
        private String descripcion;
        private boolean accion;
        private String detalle;

}
