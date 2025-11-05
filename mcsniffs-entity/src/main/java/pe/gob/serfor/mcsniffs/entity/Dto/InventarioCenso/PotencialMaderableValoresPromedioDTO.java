package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class PotencialMaderableValoresPromedioDTO {
    private Integer idTipoBosque;
    private String nombreTipoBosque;
    private BigDecimal area;
    private List<PotencialMaderableValoresPromedioDetalleDTO> potencialMaderableValoresPromedioDetalleList;

}
