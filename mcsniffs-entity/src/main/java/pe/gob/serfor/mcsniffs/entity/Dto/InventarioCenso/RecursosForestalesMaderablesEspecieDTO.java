package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class RecursosForestalesMaderablesEspecieDTO {
    private String valor;
    private BigDecimal valor30a40;
    private BigDecimal valor40a50;
    private BigDecimal valor50a60;
    private BigDecimal valor60a70;
    private BigDecimal valor70a80;
    private BigDecimal valor80a90;
    private BigDecimal valor90amas;
    private BigDecimal valorTotal;
    private BigDecimal valorTotalHa;

}
