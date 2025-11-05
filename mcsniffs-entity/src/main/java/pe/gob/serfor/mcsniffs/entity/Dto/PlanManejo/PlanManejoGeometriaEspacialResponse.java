package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanManejoGeometriaEspacialResponse {
    
    private String actividad;
    private Double areaHa;
    private Double areaHaPorcentaje;
    private String observaciones;
}
