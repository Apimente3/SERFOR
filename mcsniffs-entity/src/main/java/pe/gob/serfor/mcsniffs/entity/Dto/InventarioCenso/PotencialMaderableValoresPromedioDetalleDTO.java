package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PotencialMaderableValoresPromedioDetalleDTO {
    private String nombreEspecie;
    private BigDecimal n10a15;
    private BigDecimal n15a20;
    private BigDecimal ab10a15;
    private BigDecimal ab15a20;
    private BigDecimal arbolesHa;
    private BigDecimal areabasalHa;
    private BigDecimal volumenHa;
    private BigDecimal arbolesTipobosque;
    private BigDecimal areabasalTipobosque;
    private BigDecimal volumenTipobosque;
}
