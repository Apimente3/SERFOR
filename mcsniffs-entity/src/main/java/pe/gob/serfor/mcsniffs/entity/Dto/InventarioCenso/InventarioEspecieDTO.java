package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class InventarioEspecieDTO {
    private String valor;
    private BigDecimal valor10a20;
    private BigDecimal valor10a15;
    private BigDecimal valor15a20;
    private BigDecimal valor20a30;
    private BigDecimal valor30a40;
    private BigDecimal valor40a50;
    private BigDecimal valor50a60;
    private BigDecimal valor60a70;
    private BigDecimal valor70a80;
    private BigDecimal valor80a90;
    private BigDecimal valor70amas;
    private BigDecimal valor90amas;
    private BigDecimal valorSuma;
    private BigDecimal valorTotalTipobosque;
}
