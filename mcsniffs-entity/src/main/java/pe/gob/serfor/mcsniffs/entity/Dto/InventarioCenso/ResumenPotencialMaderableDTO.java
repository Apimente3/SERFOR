package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class ResumenPotencialMaderableDTO {
    private BigDecimal totalN10a15;
    private BigDecimal totalN15a20;
    private BigDecimal totalAb10a15;
    private BigDecimal totalAb15a20;
    private BigDecimal totalArbolesHa;
    private BigDecimal totalAreabasalHa;
    private BigDecimal totalVolumenHa;

    private BigDecimal totalArbolesTipobosque;
    private BigDecimal totalAreabasalTipobosque;
    private BigDecimal totalVolumenTipobosque;
    private List<PotencialMaderableValoresPromedioDTO> potencialMaderableValoresPromedioList;
}
