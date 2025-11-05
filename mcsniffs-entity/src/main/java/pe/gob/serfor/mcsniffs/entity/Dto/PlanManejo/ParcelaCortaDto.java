package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParcelaCortaDto {
    private Integer idPlanManejoGeometria;
    private Integer idPlanManejo;
    private Integer idUsuarioRegistro;
    private Boolean esNuevo;
    private Boolean esEliminado;
}
