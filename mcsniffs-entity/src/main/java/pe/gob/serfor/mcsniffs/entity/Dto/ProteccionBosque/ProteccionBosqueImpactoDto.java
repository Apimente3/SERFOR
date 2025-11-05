package pe.gob.serfor.mcsniffs.entity.Dto.ProteccionBosque;

import lombok.Getter;
import lombok.Setter;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;


import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class ProteccionBosqueImpactoDto extends AuditoriaEntity implements Serializable {
    private Integer idImpacto;
    private String impacto;
    private Integer idProBosqueDet;
    private List<ProteccionBosqueImpactoActividadDto> listProteccionBosqueActividad;
}
