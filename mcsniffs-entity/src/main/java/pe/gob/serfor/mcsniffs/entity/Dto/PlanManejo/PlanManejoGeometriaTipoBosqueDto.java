package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanManejoGeometriaTipoBosqueDto {
    private Integer idPlanManejo;
    private String codigoSeccion;
    private String codigoSubSeccion;
    private String codigoTipoGeometria;
}
