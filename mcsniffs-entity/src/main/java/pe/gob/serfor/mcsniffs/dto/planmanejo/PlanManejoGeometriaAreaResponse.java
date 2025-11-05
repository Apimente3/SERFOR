package pe.gob.serfor.mcsniffs.dto.planmanejo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PlanManejoGeometriaAreaResponse {

    String descripcion;
    BigDecimal area;
    BigDecimal areaPorcentaje;
    BigDecimal areaTotal;
}
