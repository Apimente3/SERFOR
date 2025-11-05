package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlanManejoGeometriaVerticeDto {
    private String bloque;
    private Integer vertice;
    private Double este;
    private Double norte;
    private String observacio;
    private Integer OBJECTID;
}
