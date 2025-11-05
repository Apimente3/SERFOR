package pe.gob.serfor.mcsniffs.dto.planmanejo;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class InventarioCensoForestalRptResponse  {
    public String PARCELA;
    public Integer TOTAL_A;
    public Integer TOTAL_S;
    public String PRODUCTO;
    public String UNIDAD_MEDIDA;
    public BigDecimal TOTAL;
    public BigDecimal CANT_APROV;
    public String ESPECIE;
    public BigDecimal TOTAL_GENERAL;
    public BigDecimal CANTIDAD;

}
