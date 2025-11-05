package pe.gob.serfor.mcsniffs.dto.planmanejo;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class DetalleEspecieResponse {
    private String parcela;
    private Integer totalA;
    private Integer totalS;
    private String producto;
    private String unidadMedida;
    private BigDecimal total;
    private BigDecimal cantidadAprov;
    private BigDecimal totalGeneral;
    private BigDecimal cantidad;
}
