package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import java.io.Serializable;

import lombok.Data;

@Data
public class PlanManejoCensoForestalDto implements Serializable {
    private Integer idUsuario;
    private String tipoProceso;
    private String tipoCenso;
}
