package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class InventarioEspeciesAbundantesDTO {
    private String nombreEspecie;
    private BigDecimal totalArbolesHa;
    private BigDecimal porcentajeArboles;
}
