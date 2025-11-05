package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class RecursosForestalesMaderablesParcelaDetalleDTO {
    private Integer idNombreComun;
    private String nombreComun;
    private Integer idParcela;
    private String parcela;
    private Integer n30a40;
    private Integer n40a50;
    private Integer n50a60;
    private Integer n60a70;
    private Integer n70a80;
    private Integer n80a90;
    private Integer n90amas;
    private Integer totalArboles;
    private BigDecimal totalArbolesHa;

    private BigDecimal v30a40;
    private BigDecimal v40a50;
    private BigDecimal v50a60;
    private BigDecimal v60a70;
    private BigDecimal v70a80;
    private BigDecimal v80a90;
    private BigDecimal v90amas;
    private BigDecimal totalVolumen;
    private BigDecimal totalVolumenHa;

    //private List<RecursosForestalesMaderablesEspecieDTO> recursosForestalesMaderablesEspecies;

}
