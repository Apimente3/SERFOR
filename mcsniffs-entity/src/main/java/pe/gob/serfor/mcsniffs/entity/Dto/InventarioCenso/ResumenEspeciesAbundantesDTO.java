package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ResumenEspeciesAbundantesDTO {
    private BigDecimal totalArbolesHa;
    private BigDecimal totalPorcentaje;
    private List<InventarioEspeciesAbundantesDTO> inventarioEspeciesAbundantesList = new ArrayList<>();
}
